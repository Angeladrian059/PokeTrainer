package com.example.poketrainer.ui.screens.trainers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.R
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LevelBadge
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.PokemonSprite
import com.example.poketrainer.ui.components.TrainerAvatar
import com.example.poketrainer.ui.fakeTrainer
import com.example.poketrainer.ui.formatDate
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun TrainerDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onPokemonClick: (Int) -> Unit,
    onEditProfile: () -> Unit,
    viewModel: TrainerDetailViewModel = viewModel(factory = TrainerDetailViewModel.factory(id)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val myId by viewModel.myId.collectAsStateWithLifecycle()
    TrainerDetailContent(state, isMe = myId == id, onBack, onPokemonClick, onEditProfile, viewModel::load)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerDetailContent(
    state: UiState<TrainerDto>,
    isMe: Boolean,
    onBack: () -> Unit,
    onPokemonClick: (Int) -> Unit,
    onEditProfile: () -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text((state as? UiState.Success)?.data?.name.orEmpty()) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            when (state) {
                UiState.Loading -> LoadingView()
                is UiState.Error ->
                    if (state.code == 404) ErrorView(stringResource(R.string.trainer_not_found), onClick = onBack, buttonText = stringResource(R.string.back_button))
                    else ErrorView(state.message, onClick = onRetry)
                is UiState.Success -> {
                    val trainer = state.data
                    val team = trainer.pokemon.orEmpty()
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // El encabezado ocupa toda la fila
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                TrainerAvatar(trainer.name, 88.dp)
                                Spacer(Modifier.height(8.dp))
                                Text(trainer.name, style = MaterialTheme.typography.headlineSmall)
                                AssistChip(
                                    onClick = {},
                                    label = { Text(trainer.region) },
                                    leadingIcon = { Icon(Icons.Filled.LocationOn, null) },
                                )
                                Spacer(Modifier.height(8.dp))
                                Card(
                                    Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                ) {
                                    Row(Modifier.padding(16.dp)) {
                                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text((trainer.pokemonCount ?: team.size).toString(), style = MaterialTheme.typography.titleLarge)
                                            Text(stringResource(R.string.trainer_total), style = MaterialTheme.typography.bodySmall)
                                        }
                                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(formatDate(trainer.createdAt, "MM/yyyy"), style = MaterialTheme.typography.titleLarge)
                                            Text(stringResource(R.string.trainer_since_label), style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                                if (isMe) {
                                    Spacer(Modifier.height(8.dp))
                                    FilledTonalButton(onClick = onEditProfile) { Text(stringResource(R.string.edit_profile)) }
                                }
                            }
                        }
                        items(team, key = { it.id }) { pokemon ->
                            ElevatedCard(onClick = { onPokemonClick(pokemon.id) }) {
                                Column(Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    PokemonSprite(pokemon.spriteUrl, 96.dp)
                                    Text(pokemon.nombre, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                                    LevelBadge("Nv. " + pokemon.nivel)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun TrainerDetailPreview() {
    PokeTrainerTheme {
        TrainerDetailContent(UiState.Success(fakeTrainer), true, {}, {}, {}, {})
    }
}
