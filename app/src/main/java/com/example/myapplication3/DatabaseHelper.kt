package com.example.myapplication3

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.firstOrNull

object DatabaseHelper {

    private var instance: AppDatabase? = null

    private val MIGRATION_2_3 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS weather_cache (
                    date TEXT PRIMARY KEY NOT NULL,
                    tempMax INTEGER NOT NULL,
                    tempMin INTEGER NOT NULL,
                    description TEXT NOT NULL,
                    iconUrl TEXT NOT NULL,
                    timestamp INTEGER NOT NULL
                )
            """.trimIndent())
        }
    }

    suspend fun getDatabase(context: Context): AppDatabase {
        return instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "app_database"
            )
                .addMigrations(MIGRATION_2_3)
                .fallbackToDestructiveMigration()
                .build()
                .also { instance = it }
        }
    }

    suspend fun insertMockDataIfEmpty(context: Context) {
        val db = getDatabase(context).personDao()
        if (db.getAll().firstOrNull()?.isEmpty() != false) {
            val mocks = listOf(
                Person(name = "Aisha Akhmetova", phone = "+7 (788) 789-45-67", email = "aisha@gmail.com", description = "Любит путешествия, кофе и книги!"),
                Person(name = "Baska Adam", phone = "+7 (702) 987-45-43", email = "baska@gmail.com", description = "Программист, фанат футбола"),
                Person(name = "Maria Magdalena", phone = "+7 (747) 555-11-22", email = "maria@gmail.com", description = "Учительница английского"),
                Person(name = "Shamshy Kaldayakov", phone = "+7 (705) 333-77-88", email = "shamshy@gmail.com", description = "Фотограф"),
                Person(name = "Makeba Magripa", phone = "+7 (778) 777-22-11", email = "makeba@gmail.com", description = "Увлекается йогой и готовкой")
            )
            mocks.forEach { db.insert(it) }
        }
    }
}