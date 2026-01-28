package com.example.myapplication3

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(weather: WeatherEntity)

    @Query("SELECT * FROM weather_cache WHERE date = :date")
    suspend fun getWeatherForDate(date: String): WeatherEntity?

    @Query("DELETE FROM weather_cache WHERE timestamp < :cutoff")
    suspend fun deleteOldCache(cutoff: Long)
}

