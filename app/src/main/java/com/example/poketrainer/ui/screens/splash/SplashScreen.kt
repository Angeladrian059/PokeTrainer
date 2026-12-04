package com.example.poketrainer.ui.screens.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.R
import com.example.poketrainer.ui.components.PokeballIcon
import com.example.poketrainer.ui.theme.PokeTrainerTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onResult: (Boolean) -> Unit,
    viewModel: SplashViewModel = viewModel(factory = SplashViewModel.Factory),
) {
    val logged by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    LaunchedEffect(logged) {
        val value = logged
        if (value != null) {
            delay(800) // para que se alcance a ver el splash
            onResult(value)
        }
    }
    SplashContent()
}

@Composable
fun SplashContent() {
    val primary = MaterialTheme.colorScheme.primary
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(primary, Color(0xFF8E0000)))),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Surface(shape = CircleShape, shadowElevation = 8.dp, modifier = Modifier.size(132.dp)) {
                Box(contentAlignment = Alignment.Center) { PokeballIcon(88.dp) }
            }
            Spacer(Modifier.height(24.dp))
            Text(stringResource(R.string.splash_title), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onPrimary)
            Text(stringResource(R.string.splash_tagline), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary)
            Spacer(Modifier.height(32.dp))
            LinearProgressIndicator(Modifier.fillMaxWidth(0.5f), color = Color.White, trackColor = Color.White.copy(alpha = 0.3f))
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.splash_checking), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary)
        }
    }
}

@Preview
@Composable
private fun SplashPreview() {
    PokeTrainerTheme { SplashContent() }
}
