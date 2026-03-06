package com.yangiv.weatherforecast.ui.forecast

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Air
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yangiv.weatherforecast.data.model.ForecastDay
import com.yangiv.weatherforecast.ui.theme.SkyBlue
import com.yangiv.weatherforecast.ui.theme.SkyBlueDark
import com.yangiv.weatherforecast.viewmodel.UiState
import com.yangiv.weatherforecast.viewmodel.WeatherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForecastDetailsScreen(
    viewModel: WeatherViewModel,
    onBack: () -> Unit
) {
    val weatherState by viewModel.weatherState.collectAsState()
    val settings by viewModel.settings.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("5-Day Forecast", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SkyBlueDark,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        when (val state = weatherState) {
            is UiState.Success -> {
                val cityName = state.data.current.city.name
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(MaterialTheme.colorScheme.background),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        // Header
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(SkyBlueDark, SkyBlue)
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Column {
                                Text(
                                    "📅 Weekly Forecast",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    cityName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha=0.8f)
                                )
                            }
                        }
                    }
                    items(state.data.forecast) { day ->
                        ForecastDayCard(
                            day = day,
                            isCelsius = settings.isCelsius,
                            viewModel = viewModel
                        )
                    }
                }
            }
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = SkyBlue)
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Error loading forecast", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun ForecastDayCard(
    day: ForecastDay,
    isCelsius: Boolean,
    viewModel: WeatherViewModel
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Text(day.conditionIcon, fontSize = 40.sp, modifier = Modifier.width(56.dp))

            // Day info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    day.dayOfWeek,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    day.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    day.condition,
                    style = MaterialTheme.typography.bodySmall,
                    color = SkyBlue,
                    fontWeight = FontWeight.Medium
                )
            }

            // Stats
            Column(horizontalAlignment = Alignment.End) {
                // Temp range
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        viewModel.formatTemperature(day.maxTempCelsius, isCelsius),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        " / ${viewModel.formatTemperature(day.minTempCelsius, isCelsius)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = Color(0xFF0288D1),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            "${day.precipitationChance}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF0288D1)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Air,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            "${day.windSpeedKmh.toInt()} km/h",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}


