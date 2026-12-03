package com.example.poketrainer.data.repository

import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.PokeApiService
import com.example.poketrainer.data.remote.dto.AuthResponse
import com.example.poketrainer.data.remote.dto.LoginRequest
import com.example.poketrainer.data.remote.dto.MessageResponse
import com.example.poketrainer.data.remote.dto.RegisterRequest
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.data.safeApiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class AuthRepository(private val api: PokeApiService, private val tokenManager: TokenManager) {
    val isLoggedIn: Flow<Boolean> = tokenManager.token.map { it != null }

    // Aviso que se muestra en Login (por ejemplo, "cuenta eliminada")
    private val _notice = MutableStateFlow<String?>(null)
    val notice: StateFlow<String?> = _notice.asStateFlow()
    fun clearNotice() { _notice.value = null }

    suspend fun login(email: String, password: String) =
        saveSession(safeApiCall { api.login(LoginRequest(email, password)) })

    suspend fun register(request: RegisterRequest) =
        saveSession(safeApiCall { api.register(request) })

    private suspend fun saveSession(result: ApiResult<AuthResponse>): ApiResult<TrainerDto> = when (result) {
        is ApiResult.Success -> {
            tokenManager.save(result.data.accessToken, result.data.trainer.id)
            ApiResult.Success(result.data.trainer)
        }
        is ApiResult.Error -> result
    }

    suspend fun logout() {
        safeApiCall { api.logout() } // aunque falle, se borra la sesión local
        tokenManager.clear()
    }

    suspend fun deleteAccount(id: Int): ApiResult<MessageResponse> {
        val result = safeApiCall { api.deleteTrainer(id) }
        if (result is ApiResult.Success) {
            _notice.value = "Tu cuenta y tus Pokémon fueron eliminados"
            tokenManager.clear()
        }
        return result
    }
}