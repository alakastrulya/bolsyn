package com.example.myapplication3

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.State

class WeatherViewModel : ViewModel() {
    private val _weather = mutableStateOf<WeatherDay?>(null)
    val weather: State<WeatherDay?> = _weather

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    fun loadWeather(context: Context, dateMillis: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = WeatherRepository.getWeatherForDate(context, dateMillis)
            _weather.value = result
            _isLoading.value = false
        }
    }
}