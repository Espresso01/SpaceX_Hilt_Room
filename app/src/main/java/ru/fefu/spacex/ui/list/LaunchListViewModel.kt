package ru.fefu.spacex.ui.list

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import ru.fefu.spacex.domain.model.Launch
import ru.fefu.spacex.domain.repository.LaunchRepository
import ru.fefu.spacex.ui.state.UiState
import ru.fefu.spacex.ui.common.ErrorMapper
import javax.inject.Inject

@HiltViewModel
class LaunchListViewModel @Inject constructor(
    private val repository: LaunchRepository
) : ViewModel() {

    var state by mutableStateOf<UiState<List<Launch>>>(UiState.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    private var allLaunches: List<Launch> = emptyList()

    val filteredLaunches: List<Launch>
        get() = allLaunches.filter {
            it.name.contains(searchQuery, ignoreCase = true)
        }

    var favoriteIds by mutableStateOf<Set<String>>(emptySet())
        private set

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            state = UiState.Loading

            val launchesResult = repository.getLaunches()
            val favoritesResult = runCatching { repository.getAllFavoriteIds() }

            launchesResult.fold(
                onSuccess = { launches ->
                    allLaunches = launches
                    favoriteIds = favoritesResult.getOrElse { emptySet() }
                    if (allLaunches.isEmpty()) {
                        state = UiState.Empty
                    } else {
                        state = UiState.Content(allLaunches)
                    }
                },
                onFailure = { e ->
                    state = UiState.Error(ErrorMapper.mapErrorToString(e))
                }
            )
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch {
            val wasFavorite = id in favoriteIds
            if (wasFavorite) {
                repository.removeFavorite(id)
            } else {
                repository.addFavorite(id)
            }
            favoriteIds = repository.getAllFavoriteIds()
        }
    }
}