package com.example.weatherapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatherapp.viewmodel.WeatherViewModel
import java.text.SimpleDateFormat
import java.util.*

data class ForecastDay(
    val time: String,
    val maxTemp: Double,
    val minTemp: Double
)

@Composable
fun WeatherScreen(viewModel: WeatherViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "🌤Weather",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = viewModel::onSearchQueryChange,
            label = { Text("Enter city (e.g. Astana)") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                if (uiState.suggestions.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                if (uiState.searchQuery.isNotEmpty()) {
                    viewModel.loadWeather(uiState.searchQuery)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Get weather")
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (uiState.suggestions.isNotEmpty()) {
            Text("Suggestions:", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.suggestions.take(5)) { location ->
                    Button(
                        onClick = { viewModel.selectCity(location) },
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text(location.name, fontSize = 14.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text("Loading weather...")
            }
        }

        uiState.error?.let { error ->
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(
                    text = "$error",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    textAlign = TextAlign.Center
                )
            }
        }

        uiState.weather?.let { weather ->
            Spacer(modifier = Modifier.height(16.dp))
            WeatherCardSection(weather, uiState.isOffline, uiState.units, viewModel)
        }
    }
}

@Composable
private fun WeatherCardSection(
    weather: com.example.weatherapp.data.WeatherResponse,
    isOffline: Boolean,
    units: String,
    viewModel: WeatherViewModel
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        CurrentWeatherCard(weather, isOffline)

        Row(horizontalArrangement = Arrangement.Center) {
            Button(
                onClick = { viewModel.toggleUnits() }
            ) {
                Text(if (units == "celsius") "🌡Switch to °F" else "🌡Switch to °C")
            }
        }

        Text(
            text = "3-Day Forecast",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        weather.daily?.let { daily ->
            val forecastDays = List(3) { index ->
                ForecastDay(
                    time = daily.time.getOrNull(index) ?: "",
                    maxTemp = daily.temperature_2m_max.getOrNull(index) ?: 0.0,
                    minTemp = daily.temperature_2m_min.getOrNull(index) ?: 0.0
                )
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(forecastDays) { day ->
                    ForecastDayCard(day)
                }
            }
        }
    }
}

@Composable
private fun CurrentWeatherCard(
    weather: com.example.weatherapp.data.WeatherResponse,
    isOffline: Boolean
) {
    Column {
        if (isOffline) {
            Text(
                text = "⚠OFFLINE (showing cached data)",
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        WeatherCard(label = "City", value = "Astana")

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            WeatherCard(
                label = "🌡Temperature",
                value = "${weather.current?.temperature_2m?.toInt() ?: "?"}°"
            )
            WeatherCard(
                label = "Humidity",
                value = "${weather.current?.relative_humidity_2m?.toInt() ?: "?"}%"
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            WeatherCard(
                label = "Wind",
                value = "${weather.current?.wind_speed_10m?.toInt() ?: "?"} km/h"
            )
            WeatherCard(
                label = "Updated",
                value = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            )
        }
    }
}

@Composable
private fun WeatherCard(label: String, value: String) {
    Card(
        modifier = Modifier
            .padding(vertical = 4.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontWeight = FontWeight.Medium)
            Text(text = value, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ForecastDayCard(day: ForecastDay) {
    Card(
        modifier = Modifier.width(100.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = day.time.takeLast(5),
                fontSize = 14.sp
            )
            Text(
                text = "${day.maxTemp.toInt()}/${day.minTemp.toInt()}°",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
