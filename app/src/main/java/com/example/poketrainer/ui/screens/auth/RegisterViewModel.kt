package com.example.poketrainer.ui.screens.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.RegisterRequest
import com.example.poketrainer.data.repository.AuthRepository
import com.example.poketrainer.ui.container
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val region: String = "Kanto",
    val password: String = "",
    val passwordConfirmation: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val isRegistered: Boolean = false,
)

class RegisterViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(v: String) = _uiState.update { it.copy(name = v, fieldErrors = it.fieldErrors - "name") }
    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, fieldErrors = it.fieldErrors - "email") }
    fun onRegionChange(v: String) = _uiState.update { it.copy(region = v) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v, fieldErrors = it.fieldErrors - "password") }
    fun onConfirmChange(v: String) = _uiState.update { it.copy(passwordConfirmation = v, fieldErrors = it.fieldErrors - "password_confirmation") }

    fun register() {
        val s = _uiState.value
        if (s.isLoading) return
        val errors = mutableMapOf<String, String>()
        if (s.name.isBlank()) errors["name"] = "El nombre es obligatorio"
        else if (s.name.length > 255) errors["name"] = "Máximo 255 caracteres"
        if (!Patterns.EMAIL_ADDRESS.matcher(s.email).matches()) errors["email"] = "Escribe un email válido"
        if (s.password.isEmpty()) errors["password"] = "Escribe una contraseña"
        if (s.password != s.passwordConfirmation) errors["password_confirmation"] = "Las contraseñas no coinciden"
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors, errorMessage = null) }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            val request = RegisterRequest(s.name.trim(), s.email.trim(), s.password, s.passwordConfirmation, s.region)
            when (val result = repository.register(request)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, isRegistered = true) }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.message,
                        fieldErrors = result.fieldErrors.mapValues { e -> e.value.firstOrNull().orEmpty() },
                    )
                }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { RegisterViewModel(container().authRepository) }
        }
    }
}
