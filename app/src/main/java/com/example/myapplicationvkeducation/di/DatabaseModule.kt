package com.example.myapplicationvkeducation.di

import android.content.Context
import androidx.room.Room
import com.example.myapplicationvkeducation.data.local.AppDatabase
import com.example.myapplicationvkeducation.data.local.AppDetailsDao
import com.example.myapplicationvkeducation.data.local.MIGRATION_1_2
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "apps.db"
        ).addMigrations(MIGRATION_1_2).build()
    }

    @Provides
    fun provideAppDetailsDao(
        database: AppDatabase
    ): AppDetailsDao {
        return database.appDetailsDao()
    }
}
