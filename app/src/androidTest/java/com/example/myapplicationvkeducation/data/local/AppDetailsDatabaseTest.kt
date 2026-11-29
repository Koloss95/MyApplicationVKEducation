package com.example.myapplicationvkeducation.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDetailsDatabaseTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private var database: AppDatabase? = null
    private val databaseName = "wishlist-room-test.db"

    @After
    fun tearDown() {
        database?.close()
        context.deleteDatabase(databaseName)
    }

    @Test
    fun roomFlowEmitsUpdatedWishlistOnlyForRequestedCard() = runBlocking {
        val dao = inMemoryDatabase().appDetailsDao()
        dao.saveDetails(CARD)
        dao.saveDetails(CARD.copy(id = "other"))
        val updates = Channel<AppDetailsEntity?>(Channel.UNLIMITED)
        val observer = launch { dao.getAppDetails(CARD.id).collect { updates.send(it) } }

        try {
            assertFalse(withTimeout(5_000) { updates.receive() }!!.isInWishlist)
            dao.toggleWishlist(CARD.id)
            assertTrue(withTimeout(5_000) {
                var value = updates.receive()
                while (value?.isInWishlist != true) value = updates.receive()
                value.isInWishlist
            })
            assertFalse(dao.findAppDetails("other")!!.isInWishlist)
        } finally {
            observer.cancel()
            updates.close()
        }
    }

    @Test
    fun refreshingRemoteFieldsKeepsLocalWishlist() = runBlocking {
        val dao = inMemoryDatabase().appDetailsDao()
        dao.saveDetails(CARD)
        dao.toggleWishlist(CARD.id)

        dao.saveDetails(CARD.copy(name = "Новое имя", isInWishlist = false))

        val actual = dao.findAppDetails(CARD.id)!!
        assertEquals("Новое имя", actual.name)
        assertEquals(CARD.screenshotUrls, actual.screenshotUrls)
        assertTrue(actual.isInWishlist)
    }

    @Test
    fun concurrentTogglesDoNotLoseAnUpdate() = runBlocking {
        val dao = inMemoryDatabase().appDetailsDao()
        dao.saveDetails(CARD)

        val first = async(Dispatchers.Default) { dao.toggleWishlist(CARD.id) }
        val second = async(Dispatchers.Default) { dao.toggleWishlist(CARD.id) }
        first.await()
        second.await()

        assertFalse(dao.findAppDetails(CARD.id)!!.isInWishlist)
    }

    @Test
    fun migrationKeepsLegacyMarksAndTransfersThemWhenCardArrives() = runBlocking {
        context.deleteDatabase(databaseName)
        context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null).use { old ->
            old.execSQL(
                "CREATE TABLE app_favorites (appId TEXT NOT NULL PRIMARY KEY, isFavorite INTEGER NOT NULL)"
            )
            old.execSQL("INSERT INTO app_favorites VALUES ('notes', 1)")
            old.execSQL("INSERT INTO app_favorites VALUES ('other', 0)")
            old.version = 1
        }
        val db = persistentDatabase()
        val dao = db.appDetailsDao()

        dao.saveDetails(CARD)
        assertTrue(dao.findAppDetails("notes")!!.isInWishlist)
        db.openHelper.readableDatabase.query(
            "SELECT COUNT(*) FROM app_favorites WHERE appId = 'notes'"
        ).use { cursor ->
            cursor.moveToFirst()
            assertEquals(0, cursor.getInt(0))
        }

        // Даже false — сохранённый выбор. Он важнее значения входящей модели.
        dao.saveDetails(CARD.copy(id = "other", isInWishlist = true))
        assertFalse(dao.findAppDetails("other")!!.isInWishlist)
    }

    @Test
    fun wishlistAndScreenshotsSurviveClosingAndReopeningDatabase() = runBlocking {
        context.deleteDatabase(databaseName)
        val first = persistentDatabase()
        first.appDetailsDao().saveDetails(CARD)
        first.appDetailsDao().toggleWishlist(CARD.id)
        first.close()

        val second = persistentDatabase()
        assertEquals(
            CARD.copy(isInWishlist = true),
            second.appDetailsDao().findAppDetails(CARD.id)
        )
    }

    private fun inMemoryDatabase(): AppDatabase =
        Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .build()
            .also { database = it }

    private fun persistentDatabase(): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, databaseName)
            .addMigrations(MIGRATION_1_2)
            .build()
            .also { database = it }

    private companion object {
        val CARD = AppDetailsEntity(
            "notes", "Заметки", "Описание", "Инструменты", "icon",
            developer = "Developer",
            ageRating = 12,
            sizeMb = 42.5,
            screenshotUrls = listOf("https://example.org/one,two", "https://example.org/скриншот")
        )
    }
}
