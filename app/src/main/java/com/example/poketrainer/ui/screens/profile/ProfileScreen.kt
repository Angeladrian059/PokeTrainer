package com.example.poketrainer.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.R
import com.example.poketrainer.ui.components.ConfirmDialog
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.RegionDropdown
import com.example.poketrainer.ui.components.TrainerAvatar
import com.example.poketrainer.ui.fakeTrainer
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun ProfileScreen(
    onSessionClosed: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) { viewModel.messages.collect { snackbarHostState.showSnackbar(it) } }
    LaunchedEffect(state.sessionClosed) { if (state.sessionClosed) onSessionClosed() }
    ProfileContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onRegionChange = viewModel::onRegionChange,
        onSave = viewModel::save,
        onLogout = viewModel::logout,
        onDelete = viewModel::deleteAccount,
        onRetry = viewModel::load,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContent(
    state: ProfileUiState,
    snackbarHostState: SnackbarHostState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onRegionChange: (String) -> Unit,
    onSave: () -> Unit,
    onLogout: () -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit,
) {
    var showLogout by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var confirmText by remember { mutableStateOf("") }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.profile_title)) },
                actions = {
                    IconButton(onClick = { showLogout = true }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, stringResource(R.string.logout))
                    }
                },
            )
        },
    ) { padding ->
        val trainer = state.trainer
        when {
            state.isLoading -> LoadingView(Modifier.padding(padding).fillMaxSize())
            trainer == null -> ErrorView(state.errorMessage.orEmpty(), onClick = onRetry, modifier = Modifier.padding(padding).fillMaxSize())
            else -> Column(
                Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TrainerAvatar(trainer.name, 64.dp)
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(trainer.name, style = MaterialTheme.typography.titleLarge)
                        Text(
                            trainer.email + " · " + (trainer.pokemonCount ?: trainer.pokemon.orEmpty().size) + " Pokémon",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                OutlinedTextField(
                    value = state.name,
                    onValueChange = onNameChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.field_name)) },
                    isError = state.fieldErrors.containsKey("name"),
                    supportingText = state.fieldErrors["name"]?.let { { Text(it) } },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = state.email,
                    onValueChange = onEmailChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.field_email)) },
                    isError = state.fieldErrors.containsKey("email"),
                    supportingText = state.fieldErrors["email"]?.let { { Text(it) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                )
                RegionDropdown(selected = state.region, onSelect = onRegionChange, modifier = Modifier.fillMaxWidth())
                state.errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = onSave,
                    enabled = state.hasChanges && !state.isSaving,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                ) {
                    if (state.isSaving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = LocalContentColor.current)
                    else Text(stringResource(R.string.save_changes))
                }
                OutlinedButton(onClick = { showLogout = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.logout))
                }
                Spacer(Modifier.height(8.dp))
                // Zona de peligro
                OutlinedCard(Modifier.fillMaxWidth(), border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(stringResource(R.string.danger_zone), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = { confirmText = ""; showDelete = true }) {
                            Text(stringResource(R.string.delete_account), color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showLogout) {
        ConfirmDialog(
            title = stringResource(R.string.logout_title),
            text = stringResource(R.string.logout_text),
            confirmText = stringResource(R.string.logout),
            onConfirm = { showLogout = false; onLogout() },
            onDismiss = { showLogout = false },
        )
    }
    if (showDelete) {
        // Para eliminar hay que escribir ELIMINAR
        val palabra = stringResource(R.string.delete_word)
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text(stringResource(R.string.delete_title)) },
            text = {
                Column {
                    Text(stringResource(R.string.delete_text, palabra))
                    OutlinedTextField(value = confirmText, onValueChange = { confirmText = it }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = { showDelete = false; onDelete() }, enabled = confirmText == palabra) {
                    Text(stringResource(R.string.delete_confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Preview
@Composable
private fun ProfilePreview() {
    PokeTrainerTheme {
        ProfileContent(
            ProfileUiState(trainer = fakeTrainer, name = fakeTrainer.name, email = fakeTrainer.email, region = fakeTrainer.region, isLoading = false),
            SnackbarHostState(), {}, {}, {}, {}, {}, {}, {},
        )
    }
}
