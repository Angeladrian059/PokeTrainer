package com.example.poketrainer.ui.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.poketrainer.di.AppContainer
import com.example.poketrainer.ui.components.PokeTrainerNavigationBar
import com.example.poketrainer.ui.screens.auth.LoginScreen
import com.example.poketrainer.ui.screens.auth.RegisterScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonDetailScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonFormScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonListScreen
import com.example.poketrainer.ui.screens.profile.ProfileScreen
import com.example.poketrainer.ui.screens.splash.SplashScreen
import com.example.poketrainer.ui.screens.trainers.TrainerDetailScreen
import com.example.poketrainer.ui.screens.trainers.TrainerListScreen

@Composable
fun PokeTrainerNavigation(container: AppContainer) {
    // El back stack se guarda como lista de textos para sobrevivir a la rotación
    val backStack = rememberSaveable(
        saver = listSaver<SnapshotStateList<NavKey>, String>(
            save = { lista -> lista.map { keyToText(it) } },
            restore = { textos -> textos.map { textToKey(it) }.toMutableStateList() },
        ),
    ) { mutableStateListOf<NavKey>(Splash) }
    val navigator = remember(backStack) { Navigator(backStack) }
    val activity = LocalActivity.current

    // 401 global: si el token desaparece estando dentro de la app, volver a Login
    val isLoggedIn by container.authRepository.isLoggedIn.collectAsStateWithLifecycle(initialValue = true)
    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn && navigator.current !in listOf(Splash, Login, Register)) navigator.replaceAll(Login)
    }

    val currentTab = TopLevelDestination.entries.find { it.key == navigator.current }

    Scaffold(
        bottomBar = {
            if (currentTab != null) PokeTrainerNavigationBar(selected = currentTab, onSelect = navigator::switchTab)
        },
        contentWindowInsets = WindowInsets(0), // cada pantalla aplica sus propios insets
    ) { padding ->
        NavDisplay(
            backStack = backStack,
            onBack = { if (!navigator.goBack()) activity?.finish() },
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(), // rememberSaveable por pantalla
                rememberViewModelStoreNavEntryDecorator(), // un ViewModel por pantalla
            ),
            entryProvider = entryProvider {
                entry<Splash> {
                    SplashScreen(onResult = { logged -> navigator.replaceAll(if (logged) MyPokemon else Login) })
                }
                entry<Login> {
                    LoginScreen(
                        onLoggedIn = { navigator.replaceAll(MyPokemon) },
                        onRegisterClick = { navigator.navigate(Register) },
                    )
                }
                entry<Register> {
                    RegisterScreen(onBack = { navigator.goBack() }, onRegistered = { navigator.replaceAll(MyPokemon) })
                }
                entry<MyPokemon> {
                    PokemonListScreen(
                        onPokemonClick = { id -> navigator.navigate(PokemonDetail(id)) },
                        onAddClick = { navigator.navigate(CreatePokemon) },
                    )
                }
                entry<CreatePokemon> {
                    PokemonFormScreen(
                        pokemonId = null,
                        onBack = { navigator.goBack() },
                        onSaved = { id -> navigator.replaceTop(PokemonDetail(id)) },
                    )
                }
                entry<PokemonDetail> { key ->
                    PokemonDetailScreen(
                        id = key.id,
                        onBack = { navigator.goBack() },
                        onEdit = { navigator.navigate(EditPokemon(key.id)) },
                        onTrainerClick = { trainerId -> navigator.navigate(TrainerDetail(trainerId)) },
                    )
                }
                entry<EditPokemon> { key ->
                    PokemonFormScreen(pokemonId = key.id, onBack = { navigator.goBack() }, onSaved = { navigator.goBack() })
                }
                entry<Trainers> {
                    TrainerListScreen(onTrainerClick = { id -> navigator.navigate(TrainerDetail(id)) })
                }
                entry<TrainerDetail> { key ->
                    TrainerDetailScreen(
                        id = key.id,
                        onBack = { navigator.goBack() },
                        onPokemonClick = { id -> navigator.navigate(PokemonDetail(id)) },
                        onEditProfile = { navigator.switchTab(TopLevelDestination.PROFILE) },
                    )
                }
                entry<Profile> {
                    ProfileScreen(onSessionClosed = { navigator.replaceAll(Login) })
                }
            },
        )
    }
}
