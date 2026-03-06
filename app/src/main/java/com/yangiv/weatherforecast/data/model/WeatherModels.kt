package com.yangiv.weatherforecast.data.model

data class City(
    val id: Int,
    val name: String,
    val country: String,
    val lat: Double,
    val lon: Double
)

data class CurrentWeather(
    val city: City,
    val temperatureCelsius: Double,
    val feelsLikeCelsius: Double,
    val condition: String,
    val conditionIcon: String,
    val humidity: Int,
    val windSpeedKmh: Double,
    val windDirection: String,
    val uvIndex: Int,
    val visibility: Int,
    val pressure: Int,
    val sunrise: String,
    val sunset: String
)

data class ForecastDay(
    val date: String,
    val dayOfWeek: String,
    val maxTempCelsius: Double,
    val minTempCelsius: Double,
    val condition: String,
    val conditionIcon: String,
    val precipitationChance: Int,
    val humidity: Int,
    val windSpeedKmh: Double
)

data class WeatherAlert(
    val id: Int,
    val title: String,
    val severity: AlertSeverity,
    val description: String,
    val startTime: String,
    val endTime: String,
    val isActive: Boolean
)

enum class AlertSeverity {
    MINOR, MODERATE, SEVERE, EXTREME
}

data class WeatherData(
    val current: CurrentWeather,
    val forecast: List<ForecastDay>,
    val alerts: List<WeatherAlert>
)

data class AppSettings(
    val isCelsius: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val darkModeEnabled: Boolean = false,
    val language: String = "English"
)
