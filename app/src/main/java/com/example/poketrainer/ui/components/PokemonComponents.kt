package com.example.poketrainer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.poketrainer.data.remote.dto.PokemonDto

// Imagen del Pokémon; si no hay sprite (o falla) muestra la Pokébola gris
@Composable
fun PokemonSprite(url: String?, sizeDp: Dp) {
    if (url == null) {
        PokeballPlaceholder(sizeDp * 0.7f)
    } else {
        SubcomposeAsyncImage(
            model = url,
            contentDescription = null,
            modifier = Modifier.size(sizeDp),
            loading = { PokeballPlaceholder(sizeDp * 0.7f) },
            error = { PokeballPlaceholder(sizeDp * 0.7f) },
        )
    }
}

@Composable
fun LevelBadge(text: String) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.tertiaryContainer) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
    }
}

@Composable
fun PokemonCard(pokemon: PokemonDto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = pokemon.tipos.firstOrNull()?.let { typeColor(it) } ?: Color.Gray
    ElevatedCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(72.dp).clip(MaterialTheme.shapes.medium).background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) { PokemonSprite(pokemon.spriteUrl, 72.dp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(pokemon.nombre, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    LevelBadge("Nv. " + pokemon.nivel)
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { pokemon.tipos.forEach { TypeChip(it) } }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(progress = { pokemon.nivel / 100f }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
