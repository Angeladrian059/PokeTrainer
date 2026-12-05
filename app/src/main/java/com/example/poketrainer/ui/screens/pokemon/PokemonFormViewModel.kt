package com.example.poketrainer.ui.screens.pokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.remote.dto.StorePokemonRequest
import com.example.poketrainer.data.remote.dto.UpdatePokemonRequest
import com.example.poketrainer.data.repository.PokemonRepository
import com.example.poketrainer.ui.container
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Se usa para Capturar (pokemonId = null) y para Editar
data class PokemonFormUiState(
    val nombre: String = "",
    val tipo: String = "",
    val nivel: Int = 1,
    val original: PokemonDto? = null, // solo en editar: sirve para detectar cambios
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val savedPokemonId: Int? = null,
    val savedMessage: String? = null,
    val forbidden: Boolean = false,
) {
    // cuántos campos son distintos al original
    val changes: Int
        get() = original?.let { listOf(nombre != it.nombre, tipo != it.tipo, nivel != it.nivel).count { c -> c } } ?: 0
}

class PokemonFormViewModel(
    private val pokemonId: Int?,
    private val repository: PokemonRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(PokemonFormUiState(isLoading = pokemonId != null))
    val uiState: StateFlow<PokemonFormUiState> = _uiState.asStateFlow()

    init {
        if (pokemonId != null) loadOriginal()
    }

    fun loadOriginal() {
        val id = pokemonId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getPokemon(id)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false, original = result.data,
                        nombre = result.data.nombre, tipo = result.data.tipo, nivel = result.data.nivel,
                    )
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    fun onNombreChange(v: String) = _uiState.update { it.copy(nombre = v, fieldErrors = it.fieldErrors - "nombre") }
    fun onTipoChange(v: String) = _uiState.update { it.copy(tipo = v, fieldErrors = it.fieldErrors - "tipo") }
    fun onNivelChange(v: Int) = _uiState.update { it.copy(nivel = v.coerceIn(1, 100), fieldErrors = it.fieldErrors - "nivel") }

    fun save() {
        val s = _uiState.value
        if (s.isSaving) return
        val errors = mutableMapOf<String, String>()
        if (s.nombre.isBlank()) errors["nombre"] = "El nombre es obligatorio"
        if (s.tipo.isBlank()) errors["tipo"] = "El tipo es obligatorio"
        if (s.nivel !in 1..100) errors["nivel"] = "El nivel debe estar entre 1 y 100"
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }
        _uiState.update { it.copy(isSaving = true, errorMessage = null, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            val nombre = s.nombre.trim()
            val tipo = s.tipo.trim()
            val original = s.original
            val result = if (pokemonId == null) {
                repository.create(StorePokemonRequest(nombre, tipo, s.nivel))
            } else {
                // PATCH: solo se mandan los campos que cambiaron (los demás van null y Gson los omite)
                repository.update(
                    pokemonId,
                    UpdatePokemonRequest(
                        nombre = nombre.takeIf { it != original?.nombre },
                        tipo = tipo.takeIf { it != original?.tipo },
                        nivel = s.nivel.takeIf { it != original?.nivel },
                    ),
                )
            }
            when (result) {
                is ApiResult.Success -> {
                    val p = result.data
                    // El servidor puede cambiar el tipo con el de PokéAPI
                    val message = if (pokemonId == null) {
                        "¡Capturaste a " + p.nombre + "!" + if (p.tipo != tipo) " Tipo actualizado desde PokéAPI" else ""
                    } else null
                    _uiState.update { it.copy(isSaving = false, savedPokemonId = p.id, savedMessage = message) }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = if (result.code == 403) "No puedes editar un Pokémon de otro entrenador" else result.message,
                        fieldErrors = result.fieldErrors.mapValues { e -> e.value.firstOrNull().orEmpty() },
                        forbidden = result.code == 403,
                    )
                }
            }
        }
    }

    companion object {
        fun factory(pokemonId: Int?) = viewModelFactory {
            initializer { PokemonFormViewModel(pokemonId, container().pokemonRepository) }
        }
    }
}
