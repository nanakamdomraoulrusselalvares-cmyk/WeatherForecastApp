package com.yangiv.weatherforecast.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object CitySearch : Screen("city_search")
    object WeatherDashboard : Screen("weather_dashboard")
    object ForecastDetails : Screen("forecast_details")
    object Alerts : Screen("alerts")
    object Settings : Screen("settings")
}
