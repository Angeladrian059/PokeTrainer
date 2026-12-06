package com.example.poketrainer.ui.navigation

import androidx.navigation3.runtime.NavKey

// Único que modifica el back stack. Las pantallas solo reciben lambdas.
class Navigator(private val backStack: MutableList<NavKey>) {
    val current: NavKey? get() = backStack.lastOrNull()

    fun navigate(key: NavKey) { backStack.add(key) }

    // Regresa una pantalla. Devuelve false si ya estamos en la raíz (hay que cerrar la Activity)
    fun goBack(): Boolean =
        if (backStack.size > 1) { backStack.removeLastOrNull(); true } else false

    // Sustituye la pantalla actual (Capturar -> Detalle)
    fun replaceTop(key: NavKey) {
        backStack.removeLastOrNull()
        backStack.add(key)
    }

    // Borra todo el historial
    fun replaceAll(key: NavKey) {
        backStack.clear()
        backStack.add(key)
    }

    // Cambia de pestaña. La raíz siempre es Mi equipo
    fun switchTab(tab: TopLevelDestination) {
        backStack.clear()
        backStack.add(MyPokemon)
        if (tab.key != MyPokemon) backStack.add(tab.key)
    }
}
