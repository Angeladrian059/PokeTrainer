package com.example.poketrainer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

// Pokébola a color (logo)
@Composable
fun PokeballIcon(sizeDp: Dp) {
    Canvas(Modifier.size(sizeDp)) {
        val r = size.minDimension / 2
        val line = r * 0.08f
        drawArc(Color(0xFFC62828), 180f, 180f, true)
        drawArc(Color.White, 0f, 180f, true)
        drawCircle(Color.Black, r, style = Stroke(line))
        drawLine(Color.Black, Offset(0f, r), Offset(2 * r, r), line)
        drawCircle(Color.White, r * 0.25f)
        drawCircle(Color.Black, r * 0.25f, style = Stroke(line))
    }
}

// Pokébola gris con contorno discontinuo (cuando no hay sprite)
@Composable
fun PokeballPlaceholder(sizeDp: Dp) {
    Canvas(Modifier.size(sizeDp)) {
        val r = size.minDimension / 2
        val gray = Color(0xFF9E9E9E)
        drawCircle(gray, r * 0.8f, style = Stroke(r * 0.08f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))))
        drawLine(gray, Offset(r * 0.2f, r), Offset(r * 1.8f, r), r * 0.06f)
        drawCircle(gray, r * 0.18f, style = Stroke(r * 0.06f))
    }
}
