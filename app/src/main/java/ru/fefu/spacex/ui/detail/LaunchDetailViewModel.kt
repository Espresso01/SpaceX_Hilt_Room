package ru.fefu.spacex.ui.detail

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
class LaunchDetailViewModel @Inject constructor(
    private val repository: LaunchRepository
) : ViewModel() {

    var state by mutableStateOf<UiState<Launch>>(UiState.Loading)
        private set

    var isFavorite by mutableStateOf(false)
        private set

    private var currentId: String? = null

    fun load(id: String) {
        currentId = id

        viewModelScope.launch {

            state = UiState.Loading

            val result = repository.getLaunchById(id)

            state = result.fold(
                onSuccess = {
                    isFavorite = repository.isFavorite(id)
                    UiState.Content(it)
                },
                onFailure = {
                    UiState.Error(ErrorMapper.mapErrorToString(it))
                }
            )
        }
    }

    fun toggleFavorite() {

        val id = currentId ?: return

        viewModelScope.launch {

            if (isFavorite) {
                repository.removeFavorite(id)
            } else {
                repository.addFavorite(id)
            }

            isFavorite = !isFavorite
        }
    }
}