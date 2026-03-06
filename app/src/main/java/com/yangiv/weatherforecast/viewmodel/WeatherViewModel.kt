package com.yangiv.weatherforecast.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yangiv.weatherforecast.data.model.*
import com.yangiv.weatherforecast.data.repository.SettingsRepository
import com.yangiv.weatherforecast.data.repository.WeatherRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val weatherRepository = WeatherRepository()
    private val settingsRepository = SettingsRepository(application)

    // Settings
    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    // City search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<City>> = _searchQuery
        .debounce(300)
        .map { query -> weatherRepository.searchCities(query) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), weatherRepository.getAllCities())

    // Selected city
    private val _selectedCity = MutableStateFlow<City?>(null)
    val selectedCity: StateFlow<City?> = _selectedCity.asStateFlow()

    // Weather data
    private val _weatherState = MutableStateFlow<UiState<WeatherData>>(UiState.Loading)
    val weatherState: StateFlow<UiState<WeatherData>> = _weatherState.asStateFlow()

    init {
        // Load default city (New York)
        loadWeatherForCity(1)
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun selectCity(city: City) {
        _selectedCity.value = city
        loadWeatherForCity(city.id)
    }

    fun loadWeatherForCity(cityId: Int) {
        viewModelScope.launch {
            _weatherState.value = UiState.Loading
            try {
                val data = weatherRepository.getWeatherData(cityId)
                _weatherState.value = UiState.Success(data)
            } catch (e: Exception) {
                _weatherState.value = UiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun setTemperatureUnit(isCelsius: Boolean) {
        viewModelScope.launch {
            settingsRepository.setTemperatureUnit(isCelsius)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setNotificationsEnabled(enabled)
        }
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDarkModeEnabled(enabled)
        }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch {
            settingsRepository.setLanguage(language)
        }
    }

    fun formatTemperature(celsius: Double, isCelsius: Boolean): String {
        return if (isCelsius) {
            "${celsius.toInt()}°C"
        } else {
            val fahrenheit = (celsius * 9.0 / 5.0) + 32.0
            "${fahrenheit.toInt()}°F"
        }
    }
}
