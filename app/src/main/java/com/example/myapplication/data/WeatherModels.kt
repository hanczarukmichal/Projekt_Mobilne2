package com.example.myapplication.data

// Model odpowiedzi z API (uproszczony)
data class WeatherResponse(
    val main: MainStats,
    val weather: List<WeatherDescription>,
    val name: String // Nazwa miasta
)

data class MainStats(
    val temp: Double,
    val humidity: Int
)

data class WeatherDescription(
    val description: String,
    val icon: String
)