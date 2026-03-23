package ru.fefu.spacex.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.hilt.navigation.compose.hiltViewModel
import ru.fefu.spacex.ui.state.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaunchListScreen(
    navController: NavController,
    viewModel: LaunchListViewModel = hiltViewModel()
) {
    val state = viewModel.state
    val searchQuery = viewModel.searchQuery
    val filteredLaunches = viewModel.filteredLaunches
    val favoriteIds = viewModel.favoriteIds

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SpaceX Launches") },
                actions = {
                    IconButton(onClick = { navController.navigate("favorites") }) {
                        Icon(Icons.Default.Star, contentDescription = "Favorites")
                    }
                }
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "VariantCode: SPACEX-LAUNCHES-MOD_D17_TIMEOUT_NO_NET",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search...") },
                singleLine = true
            )

            when (state) {
                UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                is UiState.Content -> {
                    if (filteredLaunches.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Нет запусков, соответствующих запросу.")
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(filteredLaunches) { launch ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            navController.navigate("detail/${launch.id}")
                                        }
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = launch.name,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = if (launch.id in favoriteIds)
                                            Icons.Default.Star
                                        else
                                            Icons.Outlined.StarBorder,
                                        contentDescription = "Favorite",
                                        modifier = Modifier.clickable {
                                            viewModel.toggleFavorite(launch.id)
                                        }
                                    )
                                }
                                HorizontalDivider()
                            }
                        }
                    }
                }

                is UiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { viewModel.load() }) {
                            Text("Повторить")
                        }
                    }
                }

                UiState.Empty -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Нет доступных запусков.")
                    }
                }
            }
        }
    }
}