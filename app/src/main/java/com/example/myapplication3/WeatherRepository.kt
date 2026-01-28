package com.example.myapplication3

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.*

object WeatherRepository {

    private const val CACHE_TTL = 24 * 60 * 60 * 1000L // 24 часа

    private val api: WeatherApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.weatherapi.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApi::class.java)
    }

    suspend fun getWeatherForDate(context: Context, targetDateMillis: Long): WeatherDay? = withContext(Dispatchers.IO) {
        val db = DatabaseHelper.getDatabase(context)
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateStr = dateFormat.format(Date(targetDateMillis))

        val cached = db.weatherDao().getWeatherForDate(dateStr)
        if (cached != null && System.currentTimeMillis() - cached.timestamp < CACHE_TTL) {
            return@withContext cached.toWeatherDay()
        }

        try {
            val response = api.getForecast()
            val forecastDay = response.forecast.forecastday.find { it.date == dateStr }

            return@withContext if (forecastDay != null) {
                val weatherDay = WeatherDay(
                    date = dateStr,
                    temp_max = forecastDay.day.maxtemp_c.toInt(),
                    temp_min = forecastDay.day.mintemp_c.toInt(),
                    description = forecastDay.day.condition.text,
                    iconUrl = "https:${forecastDay.day.condition.icon.replace("64x64", "128x128")}"
                )

                db.weatherDao().insert(
                    WeatherEntity(
                        date = dateStr,
                        tempMax = weatherDay.temp_max,
                        tempMin = weatherDay.temp_min,
                        description = weatherDay.description,
                        iconUrl = weatherDay.iconUrl,
                        timestamp = System.currentTimeMillis()
                    )
                )

                weatherDay
            } else {
                cached?.toWeatherDay()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext cached?.toWeatherDay()
        }
    }
}

private fun WeatherEntity.toWeatherDay() = WeatherDay(
    date = date,
    temp_max = tempMax,
    temp_min = tempMin,
    description = description,
    iconUrl = iconUrl
)