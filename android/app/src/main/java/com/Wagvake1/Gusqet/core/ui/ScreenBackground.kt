package com.Wagvake1.Gusqet.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.Wagvake1.Gusqet.R
import com.Wagvake1.Gusqet.core.theme.AccentSecondary

@Composable
fun ScreenBackground(
    overlay: Brush,
    modifier: Modifier = Modifier,
    warpAlpha: Float = 0.12f,
    warpLines: Int = 9,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(overlay)
        )
        WarpDecor(alpha = warpAlpha, lines = warpLines)
        content()
    }
}

@Composable
private fun WarpDecor(alpha: Float, lines: Int) {
    val stroke = with(LocalDensity.current) { 1.dp.toPx() }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val step = size.width / (lines + 1)
        for (i in 1..lines) {
            val x = step * i
            drawLine(
                color = AccentSecondary.copy(alpha = alpha),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = stroke
            )
        }
    }
}
