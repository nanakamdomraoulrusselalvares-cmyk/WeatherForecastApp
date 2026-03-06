package com.yangiv.weatherforecast.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.yangiv.weatherforecast.ui.alerts.AlertsScreen
import com.yangiv.weatherforecast.ui.dashboard.WeatherDashboardScreen
import com.yangiv.weatherforecast.ui.forecast.ForecastDetailsScreen
import com.yangiv.weatherforecast.ui.search.CitySearchScreen
import com.yangiv.weatherforecast.ui.settings.SettingsScreen
import com.yangiv.weatherforecast.ui.splash.SplashScreen
import com.yangiv.weatherforecast.viewmodel.WeatherViewModel

@Composable
fun WeatherNavGraph(
    navController: NavHostController,
    viewModel: WeatherViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onSplashComplete = {
                    navController.navigate(Screen.CitySearch.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.CitySearch.route) {
            CitySearchScreen(
                viewModel = viewModel,
                onCitySelected = {
                    navController.navigate(Screen.WeatherDashboard.route) {
                        popUpTo(Screen.CitySearch.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.WeatherDashboard.route) {
            WeatherDashboardScreen(
                viewModel = viewModel,
                onForecastClick = { navController.navigate(Screen.ForecastDetails.route) },
                onAlertsClick = { navController.navigate(Screen.Alerts.route) },
                onSettingsClick = { navController.navigate(Screen.Settings.route) },
                onSearchClick = { navController.navigate(Screen.CitySearch.route) }
            )
        }

        composable(Screen.ForecastDetails.route) {
            ForecastDetailsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Alerts.route) {
            AlertsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
