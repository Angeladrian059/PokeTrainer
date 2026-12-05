package com.example.poketrainer.ui.screens.pokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.repository.PokemonChange
import com.example.poketrainer.data.repository.PokemonRepository
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.container
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PokemonDetailViewModel(
    private val id: Int,
    private val repository: PokemonRepository,
    tokenManager: TokenManager,
) : ViewModel() {
    private val _uiState = MutableStateFlow<UiState<PokemonDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<PokemonDto>> = _uiState.asStateFlow()

    // Soy el dueño si el user_id del Pokémon es igual al id guardado en la sesión
    val isOwner: StateFlow<Boolean> = combine(_uiState, tokenManager.trainerId) { state, myId ->
        state is UiState.Success && state.data.userId == myId
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val _released = MutableStateFlow(false)
    val released: StateFlow<Boolean> = _released.asStateFlow()

    init {
        load()
        viewModelScope.launch {
            repository.changes.collect { change ->
                if (change == PokemonChange.Saved) {
                    load()
                    _messages.emit("Cambios guardados")
                }
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = when (val result = repository.getPokemon(id)) {
                is ApiResult.Success -> UiState.Success(result.data)
                is ApiResult.Error -> UiState.Error(result.message, result.code)
            }
        }
    }

    fun release() {
        viewModelScope.launch {
            when (val result = repository.delete(id)) {
                is ApiResult.Success -> _released.value = true
                is ApiResult.Error -> _messages.emit(result.message)
            }
        }
    }

    companion object {
        fun factory(id: Int) = viewModelFactory {
            initializer { PokemonDetailViewModel(id, container().pokemonRepository, container().tokenManager) }
        }
    }
}
