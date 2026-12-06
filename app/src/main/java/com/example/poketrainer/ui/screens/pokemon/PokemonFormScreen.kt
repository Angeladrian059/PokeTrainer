package com.example.poketrainer.ui.screens.pokemon

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Slider
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.R
import com.example.poketrainer.ui.components.ConfirmDialog
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LevelBadge
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.PokemonSprite
import com.example.poketrainer.ui.theme.PokeTrainerTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun PokemonFormScreen(
    pokemonId: Int?,
    onBack: () -> Unit,
    onSaved: (Int) -> Unit,
    viewModel: PokemonFormViewModel = viewModel(factory = PokemonFormViewModel.factory(pokemonId)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Guardado correcto: se muestra el mensaje un momento y luego se navega
    LaunchedEffect(state.savedPokemonId) {
        val id = state.savedPokemonId ?: return@LaunchedEffect
        state.savedMessage?.let {
            launch { snackbarHostState.showSnackbar(it) }
            delay(1200)
        }
        onSaved(id)
    }
    // 403: avisamos y regresamos
    LaunchedEffect(state.forbidden) {
        if (state.forbidden) {
            launch { snackbarHostState.showSnackbar(state.errorMessage.orEmpty()) }
            delay(1200)
            onBack()
        }
    }
    PokemonFormContent(
        isEdit = pokemonId != null,
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onNombreChange = viewModel::onNombreChange,
        onTipoChange = viewModel::onTipoChange,
        onNivelChange = viewModel::onNivelChange,
        onSave = viewModel::save,
        onRetry = viewModel::loadOriginal,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonFormContent(
    isEdit: Boolean,
    state: PokemonFormUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onNombreChange: (String) -> Unit,
    onTipoChange: (String) -> Unit,
    onNivelChange: (Int) -> Unit,
    onSave: () -> Unit,
    onRetry: () -> Unit,
) {
    var showDiscard by remember { mutableStateOf(false) }
    val hasChanges = isEdit && state.changes > 0
    // Con cambios sin guardar, atrás pregunta antes de salir
    BackHandler(enabled = hasChanges) { showDiscard = true }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (isEdit) R.string.edit_title else R.string.create_title)) },
                navigationIcon = {
                    IconButton(onClick = { if (hasChanges) showDiscard = true else onBack() }) {
                        Icon(Icons.Filled.Close, stringResource(R.string.cd_close))
                    }
                },
            )
        },
    ) { padding ->
        when {
            state.isLoading -> LoadingView(Modifier.padding(padding).fillMaxSize())
            isEdit && state.original == null ->
                ErrorView(state.errorMessage.orEmpty(), onClick = onRetry, modifier = Modifier.padding(padding).fillMaxSize())
            else -> Column(
                Modifier.padding(padding).fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (!isEdit) {
                    // Vista previa que cambia mientras se escribe
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            PokemonSprite(null, 72.dp)
                            Text(
                                state.nombre.ifBlank { "—" },
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                            )
                            LevelBadge("Nv. " + state.nivel)
                        }
                    }
                }
                OutlinedTextField(
                    value = state.nombre,
                    onValueChange = onNombreChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.field_pokemon_name)) },
                    isError = state.fieldErrors.containsKey("nombre"),
                    supportingText = {
                        val error = state.fieldErrors["nombre"]
                        if (error != null) Text(error)
                        else if (isEdit && state.nombre != state.original?.nombre) Text(stringResource(R.string.modified))
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                )
                Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.secondaryContainer) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Info, null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(
                            stringResource(R.string.create_info),
                            modifier = Modifier.padding(start = 8.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
                OutlinedTextField(
                    value = state.tipo,
                    onValueChange = onTipoChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.field_type)) },
                    isError = state.fieldErrors.containsKey("tipo"),
                    supportingText = {
                        val error = state.fieldErrors["tipo"]
                        if (error != null) Text(error)
                        else if (isEdit && state.tipo != state.original?.tipo) Text(stringResource(R.string.modified))
                    },
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("fire", "water", "grass", "electric").forEach { tipo ->
                        SuggestionChip(onClick = { onTipoChange(tipo) }, label = { Text(tipo) })
                    }
                }
                // Nivel: slider de 1 a 100
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.field_level), modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    val original = state.original
                    LevelBadge(if (original != null && original.nivel != state.nivel) "Nv. " + original.nivel + " → " + state.nivel else "Nv. " + state.nivel)
                }
                Slider(
                    value = state.nivel.toFloat(),
                    onValueChange = { onNivelChange(it.roundToInt()) },
                    valueRange = 1f..100f,
                    steps = 98,
                )
                state.fieldErrors["nivel"]?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                if (isEdit) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = { onNivelChange(state.nivel - 1) }) { Text("−1") }
                        FilledTonalButton(onClick = { onNivelChange(state.nivel + 1) }) { Text("+1") }
                        FilledTonalButton(onClick = { onNivelChange(state.nivel + 5) }) { Text("+5") }
                    }
                }
                state.errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = onSave,
                    enabled = !state.isSaving && (!isEdit || hasChanges), // en editar solo si hay cambios
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                ) {
                    if (state.isSaving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = LocalContentColor.current)
                    else Text(stringResource(if (isEdit) R.string.save_changes else R.string.catch_button))
                }
                if (hasChanges) {
                    Text(stringResource(R.string.unsaved_changes, state.changes), style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (showDiscard) {
        ConfirmDialog(
            title = stringResource(R.string.discard_title),
            text = stringResource(R.string.discard_text),
            confirmText = stringResource(R.string.discard_confirm),
            onConfirm = { showDiscard = false; onBack() },
            onDismiss = { showDiscard = false },
        )
    }
}

@Preview
@Composable
private fun PokemonFormCreatePreview() {
    PokeTrainerTheme {
        PokemonFormContent(false, PokemonFormUiState(nombre = "Pikachu", tipo = "electric", nivel = 5), SnackbarHostState(), {}, {}, {}, {}, {}, {})
    }
}
