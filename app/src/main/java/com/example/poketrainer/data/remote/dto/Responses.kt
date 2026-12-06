package com.example.poketrainer.data.remote.dto

// Sin @SerializedName: Gson convierte userId <-> user_id con FieldNamingPolicy (ver NetworkModule)
data class TrainerDto(
    val id: Int,
    val name: String,
    val email: String,
    val region: String,
    val pokemonCount: Int? = null,
    val pokemon: List<PokemonDto>? = null,
    val createdAt: String? = null,
)

data class PokemonDto(
    val id: Int,
    val userId: Int,
    val nombre: String,
    val tipo: String, // "grass,poison"
    val nivel: Int,
    val spriteUrl: String?,
    val createdAt: String? = null,
    val trainer: TrainerDto? = null, // solo en GET pokemons/{id}
) {
    val tipos: List<String> get() = tipo.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

data class AuthResponse(val trainer: TrainerDto, val accessToken: String, val tokenType: String)
data class DataResponse<T>(val data: T)
data class PageResponse<T>(val data: List<T>, val meta: PageMeta)
data class PageMeta(val currentPage: Int, val lastPage: Int, val total: Int)
data class MessageResponse(val message: String)
data class ApiErrorResponse(val message: String, val errors: Map<String, List<String>>? = null)
