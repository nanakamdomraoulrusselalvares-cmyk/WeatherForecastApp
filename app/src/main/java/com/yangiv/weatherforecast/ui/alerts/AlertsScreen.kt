package com.yangiv.weatherforecast.ui.alerts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yangiv.weatherforecast.data.model.AlertSeverity
import com.yangiv.weatherforecast.data.model.WeatherAlert
import com.yangiv.weatherforecast.ui.theme.SkyBlueDark
import com.yangiv.weatherforecast.viewmodel.UiState
import com.yangiv.weatherforecast.viewmodel.WeatherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(
    viewModel: WeatherViewModel,
    onBack: () -> Unit
) {
    val weatherState by viewModel.weatherState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Weather Alerts", fontWeight = FontWeight.Bold) },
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
                val alerts = state.data.alerts
                val activeAlerts = alerts.filter { it.isActive }
                val inactiveAlerts = alerts.filter { !it.isActive }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(MaterialTheme.colorScheme.background),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        // Summary header
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    brush = Brush.horizontalGradient(
                                        listOf(
                                            if (activeAlerts.isNotEmpty()) Color(0xFFB71C1C) else Color(0xFF1B5E20),
                                            if (activeAlerts.isNotEmpty()) Color(0xFFD32F2F) else Color(0xFF2E7D32)
                                        )
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(20.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (activeAlerts.isNotEmpty()) {
                                    Text("⚠️", fontSize = 36.sp)
                                } else {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(
                                        if (activeAlerts.isNotEmpty()) "${activeAlerts.size} Active Alert${if (activeAlerts.size > 1) "s" else ""}"
                                        else "No Active Alerts",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        if (activeAlerts.isNotEmpty()) "Take precautionary measures"
                                        else "Conditions are safe currently",
                                        color = Color.White.copy(alpha=0.85f),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }

                    if (activeAlerts.isNotEmpty()) {
                        item {
                            Text(
                                "Active Alerts",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        items(activeAlerts) { alert ->
                            AlertCard(alert = alert)
                        }
                    }

                    if (inactiveAlerts.isNotEmpty()) {
                        item {
                            Text(
                                "Expired Alerts",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                        items(inactiveAlerts) { alert ->
                            AlertCard(alert = alert)
                        }
                    }

                    if (alerts.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("✅", fontSize = 64.sp)
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        "No Weather Alerts",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "All clear! No weather warnings for this area.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha=0.6f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            else -> {}
        }
    }
}

@Composable
fun AlertCard(alert: WeatherAlert) {
    val (bgColor, borderColor, textColor) = when (alert.severity) {
        AlertSeverity.EXTREME -> Triple(Color(0xFFFFEBEE), Color(0xFFB71C1C), Color(0xFFB71C1C))
        AlertSeverity.SEVERE -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), Color(0xFFE65100))
        AlertSeverity.MODERATE -> Triple(Color(0xFFFFFDE7), Color(0xFFF9A825), Color(0xFFF57F17))
        AlertSeverity.MINOR -> Triple(Color(0xFFE3F2FD), Color(0xFF1565C0), Color(0xFF1565C0))
    }

    val severityIcon = when (alert.severity) {
        AlertSeverity.EXTREME -> "🔴"
        AlertSeverity.SEVERE -> "🟠"
        AlertSeverity.MODERATE -> "🟡"
        AlertSeverity.MINOR -> "🔵"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (alert.isActive) bgColor else bgColor.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(if (alert.isActive) 2.dp else 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(severityIcon, fontSize = 22.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        alert.title,
                        fontWeight = FontWeight.Bold,
                        color = if (alert.isActive) textColor else textColor.copy(alpha=0.5f),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        alert.severity.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (alert.isActive) textColor.copy(alpha=0.7f) else textColor.copy(alpha=0.4f)
                    )
                }
                if (!alert.isActive) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Gray.copy(alpha=0.2f)
                    ) {
                        Text(
                            "EXPIRED",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = textColor.copy(alpha=0.15f)
                    ) {
                        Text(
                            "ACTIVE",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = textColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                alert.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(if (alert.isActive) 0.75f else 0.45f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "🕐 ${alert.startTime} – ${alert.endTime}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha=0.5f)
                )
            }
        }
    }
}
