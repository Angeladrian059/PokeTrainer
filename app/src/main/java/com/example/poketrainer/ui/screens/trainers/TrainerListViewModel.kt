package com.example.poketrainer.ui.screens.trainers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.data.repository.TrainerRepository
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.container
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TrainerListViewModel(
    private val repository: TrainerRepository,
    tokenManager: TokenManager,
) : ViewModel() {
    private val _uiState = MutableStateFlow<UiState<List<TrainerDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<TrainerDto>>> = _uiState.asStateFlow()
    // id del entrenador de la sesión (para poner la etiqueta "Tú")
    val myId: StateFlow<Int?> = tokenManager.trainerId.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = when (val result = repository.getTrainers()) {
                is ApiResult.Success -> UiState.Success(result.data.data)
                is ApiResult.Error -> UiState.Error(result.message, result.code)
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { TrainerListViewModel(container().trainerRepository, container().tokenManager) }
        }
    }
}
