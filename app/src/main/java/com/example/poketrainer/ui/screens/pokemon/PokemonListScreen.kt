package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.R
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.ConfirmDialog
import com.example.poketrainer.ui.components.EmptyView
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.PokemonCard
import com.example.poketrainer.ui.fakePokemon
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun PokemonListScreen(
    onPokemonClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    viewModel: PokemonListViewModel = viewModel(factory = PokemonListViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) { viewModel.messages.collect { snackbarHostState.showSnackbar(it) } }
    PokemonListContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onPokemonClick = onPokemonClick,
        onAddClick = onAddClick,
        onRetry = viewModel::load,
        onRelease = viewModel::release,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListContent(
    state: UiState<List<PokemonDto>>,
    snackbarHostState: SnackbarHostState,
    onPokemonClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onRetry: () -> Unit,
    onRelease: (PokemonDto) -> Unit,
) {
    val listState = rememberLazyListState()
    var toRelease by remember { mutableStateOf<PokemonDto?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.nav_team))
                        if (state is UiState.Success) {
                            Text(stringResource(R.string.team_count, state.data.size), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onRetry) { Icon(Icons.Filled.Refresh, stringResource(R.string.refresh)) }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text(stringResource(R.string.team_catch)) },
                expanded = !listState.canScrollBackward, // se contrae al hacer scroll
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state is UiState.Loading,
            onRefresh = onRetry,
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            when (state) {
                UiState.Loading -> LoadingView()
                is UiState.Error -> ErrorView(state.message, onClick = onRetry)
                is UiState.Success ->
                    if (state.data.isEmpty()) {
                        EmptyView(
                            text = stringResource(R.string.team_empty),
                            buttonText = stringResource(R.string.team_catch_first),
                            onClick = onAddClick,
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(state.data, key = { it.id }) { pokemon ->
                                // Deslizar a la izquierda abre el diálogo; la tarjeta regresa a su lugar
                                val dismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = {
                                        if (it == SwipeToDismissBoxValue.EndToStart) toRelease = pokemon
                                        false
                                    },
                                )
                                SwipeToDismissBox(
                                    state = dismissState,
                                    enableDismissFromStartToEnd = false,
                                    backgroundContent = {
                                        Box(
                                            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.errorContainer).padding(16.dp),
                                            contentAlignment = Alignment.CenterEnd,
                                        ) { Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error) }
                                    },
                                ) {
                                    PokemonCard(pokemon, onClick = { onPokemonClick(pokemon.id) })
                                }
                            }
                        }
                    }
            }
        }
    }

    toRelease?.let { pokemon ->
        ConfirmDialog(
            title = stringResource(R.string.release_title, pokemon.nombre),
            text = stringResource(R.string.release_text),
            confirmText = stringResource(R.string.release_confirm),
            onConfirm = { onRelease(pokemon); toRelease = null },
            onDismiss = { toRelease = null },
        )
    }
}

@Preview
@Composable
private fun PokemonListPreview() {
    PokeTrainerTheme {
        PokemonListContent(
            state = UiState.Success(listOf(fakePokemon, fakePokemon.copy(id = 2, nombre = "Pikachu", tipo = "electric", nivel = 16))),
            snackbarHostState = SnackbarHostState(),
            onPokemonClick = {}, onAddClick = {}, onRetry = {}, onRelease = {},
        )
    }
}
