package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.R
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.ConfirmDialog
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LevelBadge
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.PokemonSprite
import com.example.poketrainer.ui.components.TrainerAvatar
import com.example.poketrainer.ui.components.TypeChip
import com.example.poketrainer.ui.components.typeColor
import com.example.poketrainer.ui.fakePokemon
import com.example.poketrainer.ui.formatDate
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun PokemonDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onTrainerClick: (Int) -> Unit,
    viewModel: PokemonDetailViewModel = viewModel(factory = PokemonDetailViewModel.factory(id)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isOwner by viewModel.isOwner.collectAsStateWithLifecycle()
    val released by viewModel.released.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) { viewModel.messages.collect { snackbarHostState.showSnackbar(it) } }
    // Al liberar, regresamos; la lista se actualiza sola con PokemonChange.Released
    LaunchedEffect(released) { if (released) onBack() }
    PokemonDetailContent(
        state = state,
        isOwner = isOwner,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onEdit = onEdit,
        onRelease = viewModel::release,
        onTrainerClick = onTrainerClick,
        onRetry = viewModel::load,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailContent(
    state: UiState<PokemonDto>,
    isOwner: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onRelease: () -> Unit,
    onTrainerClick: (Int) -> Unit,
    onRetry: () -> Unit,
) {
    var showRelease by remember { mutableStateOf(false) }
    val pokemon = (state as? UiState.Success)?.data
    val accent = pokemon?.tipos?.firstOrNull()?.let { typeColor(it) } ?: MaterialTheme.colorScheme.primary

    Box(Modifier.fillMaxSize()) {
        // Fondo degradado con el color del primer tipo
        Box(
            Modifier.fillMaxWidth().height(380.dp).background(
                Brush.verticalGradient(listOf(accent.copy(alpha = 0.2f), accent.copy(alpha = 0.1f))),
                RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
            ),
        )
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {},
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    navigationIcon = {
                        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
                    },
                    actions = {
                        // Editar y liberar solo si el Pokémon es mío
                        if (isOwner) {
                            IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, stringResource(R.string.cd_edit)) }
                            IconButton(onClick = { showRelease = true }) { Icon(Icons.Filled.Delete, stringResource(R.string.cd_release)) }
                        }
                    },
                )
            },
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                when (state) {
                    UiState.Loading -> LoadingView()
                    is UiState.Error ->
                        if (state.code == 404) ErrorView(stringResource(R.string.pokemon_not_found), onClick = onBack, buttonText = stringResource(R.string.back_button))
                        else ErrorView(state.message, onClick = onRetry)
                    is UiState.Success -> DetailBody(state.data, onTrainerClick)
                }
            }
        }
    }

    if (showRelease && pokemon != null) {
        ConfirmDialog(
            title = stringResource(R.string.release_title, pokemon.nombre),
            text = stringResource(R.string.release_text),
            confirmText = stringResource(R.string.release_confirm),
            onConfirm = { showRelease = false; onRelease() },
            onDismiss = { showRelease = false },
        )
    }
}

@Composable
private fun DetailBody(pokemon: PokemonDto, onTrainerClick: (Int) -> Unit) {
    val accent = pokemon.tipos.firstOrNull()?.let { typeColor(it) } ?: Color.Gray
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(168.dp).clip(CircleShape).background(accent.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
            PokemonSprite(pokemon.spriteUrl, 168.dp)
        }
        Spacer(Modifier.height(12.dp))
        Text(pokemon.nombre, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { pokemon.tipos.forEach { TypeChip(it) } }
        Spacer(Modifier.height(16.dp))
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(stringResource(R.string.detail_level), style = MaterialTheme.typography.labelMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(pokemon.nivel.toString() + " / 100", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    LevelBadge("Nv. " + pokemon.nivel)
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(progress = { pokemon.nivel / 100f }, modifier = Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.height(16.dp))
        OutlinedCard(Modifier.fillMaxWidth()) {
            pokemon.trainer?.let { trainer ->
                ListItem(
                    modifier = Modifier.clickable { onTrainerClick(pokemon.userId) },
                    overlineContent = { Text(stringResource(R.string.detail_trainer)) },
                    headlineContent = { Text(trainer.name) },
                    leadingContent = { TrainerAvatar(trainer.name, 40.dp) },
                    trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) },
                )
                HorizontalDivider()
                ListItem(
                    overlineContent = { Text(stringResource(R.string.detail_region)) },
                    headlineContent = { Text(trainer.region) },
                )
                HorizontalDivider()
            }
            ListItem(
                overlineContent = { Text(stringResource(R.string.detail_captured)) },
                headlineContent = { Text(formatDate(pokemon.createdAt)) },
            )
        }
    }
}

@Preview
@Composable
private fun PokemonDetailPreview() {
    PokeTrainerTheme {
        PokemonDetailContent(UiState.Success(fakePokemon), true, SnackbarHostState(), {}, {}, {}, {}, {})
    }
}
