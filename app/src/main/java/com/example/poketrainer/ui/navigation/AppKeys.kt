package com.example.poketrainer.ui.navigation

import androidx.navigation3.runtime.NavKey

// Cada destino es una clave. Los argumentos son propiedades (ya no hay rutas de texto)
data object Splash : NavKey
data object Login : NavKey
data object Register : NavKey
data object MyPokemon : NavKey
data object CreatePokemon : NavKey
data class PokemonDetail(val id: Int) : NavKey
data class EditPokemon(val id: Int) : NavKey
data object Trainers : NavKey
data class TrainerDetail(val id: Int) : NavKey
data object Profile : NavKey

// Para guardar el back stack al rotar la pantalla lo convertimos a texto ("PokemonDetail:5")
// y lo regresamos a clave. Así no se necesita @Serializable.
fun keyToText(key: NavKey): String = when (key) {
    is PokemonDetail -> "PokemonDetail:" + key.id
    is EditPokemon -> "EditPokemon:" + key.id
    is TrainerDetail -> "TrainerDetail:" + key.id
    Login -> "Login"
    Register -> "Register"
    MyPokemon -> "MyPokemon"
    CreatePokemon -> "CreatePokemon"
    Trainers -> "Trainers"
    Profile -> "Profile"
    else -> "Splash"
}

fun textToKey(text: String): NavKey {
    val partes = text.split(":")
    val id = partes.getOrNull(1)?.toIntOrNull() ?: 0
    return when (partes[0]) {
        "Login" -> Login
        "Register" -> Register
        "MyPokemon" -> MyPokemon
        "CreatePokemon" -> CreatePokemon
        "PokemonDetail" -> PokemonDetail(id)
        "EditPokemon" -> EditPokemon(id)
        "Trainers" -> Trainers
        "TrainerDetail" -> TrainerDetail(id)
        "Profile" -> Profile
        else -> Splash
    }
}
