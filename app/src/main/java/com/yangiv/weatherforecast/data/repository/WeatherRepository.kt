package com.yangiv.weatherforecast.data.repository

import com.yangiv.weatherforecast.data.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class WeatherRepository {

    private val mockCities = listOf(
        City(1, "New York", "US", 40.7128, -74.0060),
        City(2, "London", "GB", 51.5074, -0.1278),
        City(3, "Tokyo", "JP", 35.6762, 139.6503),
        City(4, "Paris", "FR", 48.8566, 2.3522),
        City(5, "Sydney", "AU", -33.8688, 151.2093),
        City(6, "Dubai", "AE", 25.2048, 55.2708),
        City(7, "Mumbai", "IN", 19.0760, 72.8777),
        City(8, "Singapore", "SG", 1.3521, 103.8198),
        City(9, "Toronto", "CA", 43.6532, -79.3832),
        City(10, "Berlin", "DE", 52.5200, 13.4050),
        City(11, "Rome", "IT", 41.9028, 12.4964),
        City(12, "Madrid", "ES", 40.4168, -3.7038),
        City(13, "Seoul", "KR", 37.5665, 126.9780),
        City(14, "Mexico City", "MX", 19.4326, -99.1332),
        City(15, "São Paulo", "BR", -23.5558, -46.6396)
    )

    private val mockWeatherData = mapOf(
        1 to createWeatherData(City(1, "New York", "US", 40.7128, -74.0060), 22.0, "Partly Cloudy", "⛅", listOf(
            ForecastDay("Mon, Dec 16", "Monday", 24.0, 16.0, "Sunny", "☀️", 10, 55, 12.0),
            ForecastDay("Tue, Dec 17", "Tuesday", 19.0, 13.0, "Cloudy", "☁️", 30, 68, 18.0),
            ForecastDay("Wed, Dec 18", "Wednesday", 15.0, 10.0, "Rainy", "🌧️", 80, 82, 22.0),
            ForecastDay("Thu, Dec 19", "Thursday", 17.0, 11.0, "Partly Cloudy", "⛅", 25, 65, 15.0),
            ForecastDay("Fri, Dec 20", "Friday", 21.0, 14.0, "Sunny", "☀️", 5, 50, 10.0)
        ), listOf(
            WeatherAlert(1, "Wind Advisory", AlertSeverity.MODERATE, "Strong winds expected 25-35 mph with gusts up to 50 mph. Unsecured objects may be blown around.", "6:00 AM", "6:00 PM", true)
        )),
        2 to createWeatherData(City(2, "London", "GB", 51.5074, -0.1278), 12.0, "Drizzle", "🌦️", listOf(
            ForecastDay("Mon, Dec 16", "Monday", 13.0, 8.0, "Cloudy", "☁️", 55, 78, 20.0),
            ForecastDay("Tue, Dec 17", "Tuesday", 11.0, 7.0, "Rainy", "🌧️", 85, 88, 25.0),
            ForecastDay("Wed, Dec 18", "Wednesday", 10.0, 6.0, "Heavy Rain", "🌧️", 90, 92, 28.0),
            ForecastDay("Thu, Dec 19", "Thursday", 12.0, 8.0, "Drizzle", "🌦️", 60, 80, 22.0),
            ForecastDay("Fri, Dec 20", "Friday", 14.0, 9.0, "Partly Cloudy", "⛅", 35, 70, 18.0)
        ), listOf(
            WeatherAlert(2, "Flood Watch", AlertSeverity.SEVERE, "Heavy rainfall may lead to flash flooding in low-lying areas. Residents advised to stay alert.", "12:00 AM", "11:59 PM", true),
            WeatherAlert(3, "Dense Fog Advisory", AlertSeverity.MINOR, "Areas of dense fog with visibility below 1/4 mile in some locations during early morning.", "2:00 AM", "10:00 AM", false)
        )),
        3 to createWeatherData(City(3, "Tokyo", "JP", 35.6762, 139.6503), 18.0, "Clear", "☀️", listOf(
            ForecastDay("Mon, Dec 16", "Monday", 20.0, 12.0, "Sunny", "☀️", 5, 45, 8.0),
            ForecastDay("Tue, Dec 17", "Tuesday", 22.0, 14.0, "Mostly Sunny", "🌤️", 10, 48, 10.0),
            ForecastDay("Wed, Dec 18", "Wednesday", 19.0, 13.0, "Partly Cloudy", "⛅", 20, 58, 12.0),
            ForecastDay("Thu, Dec 19", "Thursday", 16.0, 11.0, "Cloudy", "☁️", 40, 65, 15.0),
            ForecastDay("Fri, Dec 20", "Friday", 14.0, 10.0, "Rainy", "🌧️", 70, 75, 20.0)
        ), emptyList()),
        4 to createWeatherData(City(4, "Paris", "FR", 48.8566, 2.3522), 15.0, "Mostly Cloudy", "☁️", listOf(
            ForecastDay("Mon, Dec 16", "Monday", 16.0, 10.0, "Cloudy", "☁️", 40, 72, 16.0),
            ForecastDay("Tue, Dec 17", "Tuesday", 14.0, 9.0, "Drizzle", "🌦️", 65, 80, 20.0),
            ForecastDay("Wed, Dec 18", "Wednesday", 13.0, 8.0, "Rainy", "🌧️", 75, 85, 22.0),
            ForecastDay("Thu, Dec 19", "Thursday", 15.0, 10.0, "Partly Cloudy", "⛅", 30, 68, 14.0),
            ForecastDay("Fri, Dec 20", "Friday", 17.0, 11.0, "Mostly Sunny", "🌤️", 15, 60, 12.0)
        ), emptyList()),
        5 to createWeatherData(City(5, "Sydney", "AU", -33.8688, 151.2093), 28.0, "Sunny", "☀️", listOf(
            ForecastDay("Mon, Dec 16", "Monday", 30.0, 22.0, "Sunny", "☀️", 5, 42, 14.0),
            ForecastDay("Tue, Dec 17", "Tuesday", 32.0, 24.0, "Hot & Sunny", "☀️", 0, 38, 10.0),
            ForecastDay("Wed, Dec 18", "Wednesday", 29.0, 21.0, "Mostly Sunny", "🌤️", 15, 50, 18.0),
            ForecastDay("Thu, Dec 19", "Thursday", 25.0, 19.0, "Partly Cloudy", "⛅", 30, 60, 20.0),
            ForecastDay("Fri, Dec 20", "Friday", 27.0, 20.0, "Sunny", "☀️", 10, 45, 15.0)
        ), listOf(
            WeatherAlert(4, "Heat Wave Warning", AlertSeverity.SEVERE, "Extreme heat conditions expected. Temperatures may exceed 40°C. Stay hydrated and avoid prolonged sun exposure.", "10:00 AM", "8:00 PM", true)
        ))
    )

    private fun createWeatherData(
        city: City,
        temp: Double,
        condition: String,
        icon: String,
        forecast: List<ForecastDay>,
        alerts: List<WeatherAlert>
    ): WeatherData {
        return WeatherData(
            current = CurrentWeather(
                city = city,
                temperatureCelsius = temp,
                feelsLikeCelsius = temp - 2.0,
                condition = condition,
                conditionIcon = icon,
                humidity = (50..85).random(),
                windSpeedKmh = (8..30).random().toDouble(),
                windDirection = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW").random(),
                uvIndex = (1..9).random(),
                visibility = (8..16).random(),
                pressure = (1005..1025).random(),
                sunrise = "6:42 AM",
                sunset = "5:18 PM"
            ),
            forecast = forecast,
            alerts = alerts
        )
    }

    fun searchCities(query: String): List<City> {
        if (query.isBlank()) return mockCities
        return mockCities.filter {
            it.name.contains(query, ignoreCase = true) ||
                    it.country.contains(query, ignoreCase = true)
        }
    }

    fun getAllCities(): List<City> = mockCities

    suspend fun getWeatherData(cityId: Int): WeatherData {
        delay(800) // simulate network delay
        return mockWeatherData[cityId] ?: mockWeatherData[1]!!
    }

    fun getWeatherFlow(cityId: Int): Flow<WeatherData> = flow {
        delay(800)
        emit(mockWeatherData[cityId] ?: mockWeatherData[1]!!)
    }
}
