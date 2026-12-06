package com.example.poketrainer.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.data.remote.dto.UpdateTrainerRequest
import com.example.poketrainer.data.repository.AuthRepository
import com.example.poketrainer.data.repository.TrainerRepository
import com.example.poketrainer.ui.container
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val trainer: TrainerDto? = null,
    val name: String = "",
    val email: String = "",
    val region: String = "Kanto",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap(),
    val errorMessage: String? = null,
    val sessionClosed: Boolean = false,
) {
    val hasChanges: Boolean
        get() = trainer != null && (name != trainer.name || email != trainer.email || region != trainer.region)
}

class ProfileViewModel(
    private val trainerRepository: TrainerRepository,
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val myId = tokenManager.trainerId.first() ?: return@launch
            when (val result = trainerRepository.getTrainer(myId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, trainer = result.data, name = result.data.name, email = result.data.email, region = result.data.region)
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    fun onNameChange(v: String) = _uiState.update { it.copy(name = v, fieldErrors = it.fieldErrors - "name") }
    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, fieldErrors = it.fieldErrors - "email") }
    fun onRegionChange(v: String) = _uiState.update { it.copy(region = v) }

    // PATCH solo con lo que cambió
    fun save() {
        val s = _uiState.value
        val trainer = s.trainer ?: return
        if (s.isSaving) return
        _uiState.update { it.copy(isSaving = true, errorMessage = null, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            val request = UpdateTrainerRequest(
                name = s.name.trim().takeIf { it != trainer.name },
                email = s.email.trim().takeIf { it != trainer.email },
                region = s.region.takeIf { it != trainer.region },
            )
            when (val result = trainerRepository.update(trainer.id, request)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isSaving = false, trainer = result.data) }
                    _messages.emit("Perfil actualizado")
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = result.message,
                        fieldErrors = result.fieldErrors.mapValues { e -> e.value.firstOrNull().orEmpty() },
                    )
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { it.copy(sessionClosed = true) }
        }
    }

    fun deleteAccount() {
        val id = _uiState.value.trainer?.id ?: return
        viewModelScope.launch {
            when (val result = authRepository.deleteAccount(id)) {
                is ApiResult.Success -> _uiState.update { it.copy(sessionClosed = true) }
                is ApiResult.Error -> _messages.emit(result.message)
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { ProfileViewModel(container().trainerRepository, container().authRepository, container().tokenManager) }
        }
    }
}
