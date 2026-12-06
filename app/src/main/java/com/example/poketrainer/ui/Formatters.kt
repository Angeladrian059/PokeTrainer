package com.example.poketrainer.ui

import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.remote.dto.TrainerDto
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

// Convierte "2026-11-24T18:00:00+00:00" a "24/11/2026" (o al patrón que se pida)
fun formatDate(date: String?, pattern: String = "dd/MM/yyyy"): String =
    runCatching { OffsetDateTime.parse(date).format(DateTimeFormatter.ofPattern(pattern)) }.getOrDefault("-")

// Datos falsos para los @Preview
val fakePokemon = PokemonDto(
    id = 1, userId = 1, nombre = "Bulbasaur", tipo = "grass,poison", nivel = 5,
    spriteUrl = null, createdAt = "2026-11-24T18:00:00+00:00",
    trainer = TrainerDto(1, "Ash Ketchum", "ash@example.com", "Kanto"),
)
val fakeTrainer = TrainerDto(
    id = 1, name = "Ash Ketchum", email = "ash@example.com", region = "Kanto",
    pokemonCount = 2, pokemon = listOf(fakePokemon, fakePokemon.copy(id = 2, nombre = "Pikachu", tipo = "electric", nivel = 16)),
    createdAt = "2026-11-24T18:00:00+00:00",
)
