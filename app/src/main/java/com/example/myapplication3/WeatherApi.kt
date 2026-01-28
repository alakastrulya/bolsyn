package com.example.myapplication3

import androidx.room.Entity
import androidx.room.PrimaryKey
import retrofit2.http.GET
import retrofit2.http.Query

data class WeatherApiResponse(
    val location: Location,
    val current: CurrentWeather?,
    val forecast: Forecast
)

data class Location(val name: String)
data class CurrentWeather(
    val temp_c: Double,
    val condition: Condition
)

data class Forecast(val forecastday: List<ForecastDay>)

data class ForecastDay(
    val date: String,
    val day: DayWeather
)

data class DayWeather(
    val maxtemp_c: Double,
    val mintemp_c: Double,
    val condition: Condition
)

data class Condition(
    val text: String,
    val icon: String
)

data class WeatherDay(
    val date: String,
    val temp_max: Int,
    val temp_min: Int,
    val description: String,
    val iconUrl: String
)

interface WeatherApi {
    @GET("v1/forecast.json")
    suspend fun getForecast(
        @Query("key") key: String = "c276a396a94645e6b81172819250112",
        @Query("q") q: String = "Almaty",
        @Query("days") days: Int = 14,
        @Query("lang") lang: String = "ru"
    ): WeatherApiResponse
}



@Entity(tableName = "weather_cache")
data class WeatherEntity(
    @PrimaryKey val date: String, // "2025-04-05"
    val tempMax: Int,
    val tempMin: Int,
    val description: String,
    val iconUrl: String,
    val timestamp: Long = System.currentTimeMillis()
)