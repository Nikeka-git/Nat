package com.example.weatherapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.weatherapp.viewmodel.FavoritesUiState
import com.example.weatherapp.viewmodel.FavoritesViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun FavoritesScreen(viewModel: FavoritesViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Favorites", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        var cityName by remember { mutableStateOf("") }
        OutlinedTextField(
            value = cityName,
            onValueChange = { cityName = it },
            label = { Text("Add favorite city") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (cityName.isNotEmpty()) {
                    viewModel.addFavorite(cityName)
                    cityName = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add")
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(uiState.favorites) { favorite ->  // ← uiState.favorites работает
                FavoriteItem(
                    favorite = favorite,
                    onUpdateNote = viewModel::updateNote,
                    onDelete = viewModel::deleteFavorite
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FavoriteItem(
    favorite: com.example.weatherapp.data.FavoriteCity,
    onUpdateNote: (String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    var note by remember { mutableStateOf(favorite.note) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(favorite.cityName, style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = note,
                onValueChange = {
                    note = it
                    onUpdateNote(favorite.cityId, it)
                },
                label = { Text("Note") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = SimpleDateFormat("dd/MM HH:mm").format(Date(favorite.createdAt)),
                    style = MaterialTheme.typography.bodySmall
                )
                IconButton(onClick = { onDelete(favorite.cityId) }) {
                    Icon(Icons.Default.Delete, "Delete")
                }
            }
        }
    }
}
