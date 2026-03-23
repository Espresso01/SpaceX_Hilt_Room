package ru.fefu.spacex.ui.favorite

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
class FavoriteLaunchesViewModel @Inject constructor(
    private val repository: LaunchRepository
) : ViewModel() {

    var state by mutableStateOf<UiState<List<Launch>>>(UiState.Loading)
        private set

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            state = UiState.Loading

            val result = repository.getFavoriteLaunches()

            state = result.fold(
                onSuccess = { launches ->
                    if (launches.isEmpty()) UiState.Empty
                    else UiState.Content(launches)
                },
                onFailure = { e ->
                    UiState.Error(ErrorMapper.mapErrorToString(e))
                }
            )
        }
    }
}