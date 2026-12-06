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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.poketrainer.R
import com.example.poketrainer.data.remote.dto.TrainerDto

// Círculo con las iniciales del entrenador
@Composable
fun TrainerAvatar(name: String, sizeDp: Dp) {
    Box(
        Modifier.size(sizeDp).clip(CircleShape).background(MaterialTheme.colorScheme.secondary),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.split(" ").filter { it.isNotEmpty() }.take(2).joinToString("") { it.first().uppercase() },
            color = MaterialTheme.colorScheme.onSecondary,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
fun TrainerCard(trainer: TrainerDto, isMe: Boolean, onClick: () -> Unit) {
    val team = trainer.pokemon.orEmpty()
    val total = trainer.pokemonCount ?: team.size
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TrainerAvatar(trainer.name, 44.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(trainer.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(R.string.trainer_pokemon_count, trainer.region, total),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                if (isMe) {
                    Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            stringResource(R.string.trainer_you),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            if (team.isEmpty()) {
                Text(stringResource(R.string.trainer_no_pokemon), style = MaterialTheme.typography.bodySmall)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    team.take(4).forEach { PokemonSprite(it.spriteUrl, 32.dp) }
                    if (total > 4) Text("+" + (total - 4), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
