package com.example.poketrainer.ui.screens.trainers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.R
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.EmptyView
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.TrainerCard
import com.example.poketrainer.ui.fakeTrainer
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun TrainerListScreen(
    onTrainerClick: (Int) -> Unit,
    viewModel: TrainerListViewModel = viewModel(factory = TrainerListViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val myId by viewModel.myId.collectAsStateWithLifecycle()
    TrainerListContent(state, myId, onTrainerClick, viewModel::load)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerListContent(
    state: UiState<List<TrainerDto>>,
    myId: Int?,
    onTrainerClick: (Int) -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.nav_trainers)) }) }) { padding ->
        PullToRefreshBox(
            isRefreshing = state is UiState.Loading,
            onRefresh = onRetry,
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            when (state) {
                UiState.Loading -> LoadingView()
                is UiState.Error -> ErrorView(state.message, onClick = onRetry)
                is UiState.Success ->
                    if (state.data.isEmpty()) EmptyView(stringResource(R.string.trainers_empty))
                    else LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.data, key = { it.id }) { trainer ->
                            TrainerCard(trainer, isMe = trainer.id == myId, onClick = { onTrainerClick(trainer.id) })
                        }
                    }
            }
        }
    }
}

@Preview
@Composable
private fun TrainerListPreview() {
    PokeTrainerTheme {
        TrainerListContent(UiState.Success(listOf(fakeTrainer, fakeTrainer.copy(id = 2, name = "Misty", region = "Kanto"))), 1, {}, {})
    }
}
