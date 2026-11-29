package com.example.myapplicationvkeducation.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS app_details (
                id TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                description TEXT NOT NULL,
                category TEXT NOT NULL,
                iconUrl TEXT NOT NULL,
                developer TEXT,
                ageRating INTEGER,
                sizeMb REAL,
                screenshotUrls TEXT NOT NULL,
                isInWishlist INTEGER NOT NULL
            )
            """.trimIndent()
        )
        // app_favorites сохраняется: в старой базе нет полных карточек.
        // AppDetailsDao перенесёт отметку при первом сохранении каждой карточки.
    }
}
