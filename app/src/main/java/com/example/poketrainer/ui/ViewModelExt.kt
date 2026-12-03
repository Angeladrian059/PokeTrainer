package com.example.poketrainer.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.poketrainer.PokeTrainerApp
import com.example.poketrainer.di.AppContainer

// Para obtener el AppContainer dentro de cada ViewModel Factory
fun CreationExtras.container(): AppContainer = (this[APPLICATION_KEY] as PokeTrainerApp).container
