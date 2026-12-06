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

class TrainerDetailViewModel(
    private val id: Int,
    private val repository: TrainerRepository,
    tokenManager: TokenManager,
) : ViewModel() {
    private val _uiState = MutableStateFlow<UiState<TrainerDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<TrainerDto>> = _uiState.asStateFlow()
    val myId: StateFlow<Int?> = tokenManager.trainerId.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = when (val result = repository.getTrainer(id)) {
                is ApiResult.Success -> UiState.Success(result.data)
                is ApiResult.Error -> UiState.Error(result.message, result.code)
            }
        }
    }

    companion object {
        fun factory(id: Int) = viewModelFactory {
            initializer { TrainerDetailViewModel(id, container().trainerRepository, container().tokenManager) }
        }
    }
}
