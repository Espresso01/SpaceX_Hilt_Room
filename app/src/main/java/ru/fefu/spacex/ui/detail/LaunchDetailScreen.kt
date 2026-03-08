package ru.fefu.spacex.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.hilt.navigation.compose.hiltViewModel
import ru.fefu.spacex.ui.state.UiState

@Composable
fun LaunchDetailScreen(
    id: String,
    viewModel: LaunchDetailViewModel = hiltViewModel()
) {

    LaunchedEffect(id) {
        viewModel.load(id)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {

        when (val state = viewModel.state) {

            UiState.Loading -> {
                CircularProgressIndicator()
            }

            is UiState.Content -> {

                val launch = state.data
                val isFavorite = viewModel.isFavorite

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = launch.name,
                            style = MaterialTheme.typography.headlineMedium
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = { viewModel.toggleFavorite() }
                        ) {
                            Icon(
                                imageVector =
                                    if (isFavorite)
                                        Icons.Default.Star
                                    else
                                        Icons.Outlined.StarBorder,
                                contentDescription = "Favorite"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Дата: ${launch.date}")
                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Успех: ${launch.success}")
                }
            }

            is UiState.Error -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { viewModel.load(id) }) {
                        Text("Retry")
                    }
                }
            }
        }
    }
}