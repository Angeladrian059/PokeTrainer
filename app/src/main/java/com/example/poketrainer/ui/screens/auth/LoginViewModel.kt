package com.example.poketrainer.ui.screens.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.repository.AuthRepository
import com.example.poketrainer.ui.container
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val isLoggedIn: Boolean = false,
)

class LoginViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()
    // aviso que llega desde otra pantalla (por ejemplo "cuenta eliminada")
    val notice: StateFlow<String?> = repository.notice

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, fieldErrors = it.fieldErrors - "email") }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, fieldErrors = it.fieldErrors - "password") }
    fun clearNotice() = repository.clearNotice()

    fun login() {
        val s = _uiState.value
        if (s.isLoading) return // evita doble toque
        val errors = mutableMapOf<String, String>()
        if (!Patterns.EMAIL_ADDRESS.matcher(s.email).matches()) errors["email"] = "Escribe un email válido"
        if (s.password.isEmpty()) errors["password"] = "Escribe tu contraseña"
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors, errorMessage = null) }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            when (val result = repository.login(s.email.trim(), s.password)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }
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
            initializer { LoginViewModel(container().authRepository) }
        }
    }
}
