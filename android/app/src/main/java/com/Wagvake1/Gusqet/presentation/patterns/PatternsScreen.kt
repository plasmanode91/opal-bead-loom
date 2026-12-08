package com.Wagvake1.Gusqet.presentation.patterns

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Wagvake1.Gusqet.R
import com.Wagvake1.Gusqet.core.config.GameConfig
import com.Wagvake1.Gusqet.core.di.ServiceLocator
import com.Wagvake1.Gusqet.core.theme.AccentSecondary
import com.Wagvake1.Gusqet.core.theme.BeadPalette
import com.Wagvake1.Gusqet.core.theme.BgBase
import com.Wagvake1.Gusqet.core.theme.BgDeep
import com.Wagvake1.Gusqet.core.theme.SurfaceRaised
import com.Wagvake1.Gusqet.core.theme.TextMuted
import com.Wagvake1.Gusqet.core.theme.TextPrimary
import com.Wagvake1.Gusqet.core.theme.TextSecondary
import com.Wagvake1.Gusqet.core.ui.GlassPlate
import com.Wagvake1.Gusqet.core.ui.ScreenBackground
import com.Wagvake1.Gusqet.core.ui.SecondaryButton

@Composable
fun PatternsScreen(
    onStart: (Int) -> Unit,
    onBack: () -> Unit
) {
    val patternsViewModel: PatternsViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by patternsViewModel.state.collectAsStateWithLifecycle()
    PatternsContent(state = state, onStart = onStart, onBack = onBack)
}

@Composable
private fun PatternsContent(
    state: PatternsUiState,
    onStart: (Int) -> Unit,
    onBack: () -> Unit
) {
    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(BgBase.copy(alpha = 0.90f), BgDeep.copy(alpha = 0.95f))
        ),
        warpAlpha = 0.10f,
        warpLines = 7
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SecondaryButton(
                    text = stringResource(R.string.menu),
                    onClick = onBack,
                    height = 48.dp,
                    iconRes = R.drawable.icon_home,
                    iconDescription = stringResource(R.string.cd_back_to_menu)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = stringResource(R.string.patterns_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
            }
            if (state.cards.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.patterns_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 36.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.cards, key = { it.index }) { card ->
                        PatternRow(card = card, onStart = onStart)
                    }
                    if (!state.anyUnlockedBeaten) {
                        item {
                            Text(
                                text = stringResource(R.string.patterns_hint),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PatternRow(card: PatternCard, onStart: (Int) -> Unit) {
    val name = stringResource(card.nameRes)
    GlassPlate(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .alpha(if (card.unlocked) 1f else 0.45f)
            .then(
                if (card.unlocked) {
                    Modifier
                        .semantics { contentDescription = name }
                        .clickable { onStart(card.index) }
                } else {
                    Modifier
                }
            ),
        radius = 20.dp,
        elevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PatternThumbnail(cells = card.cells)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.pattern_budget, card.budget),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = TextSecondary
                )
            }
            if (card.unlocked) {
                if (card.bestAccuracy > 0) {
                    Text(
                        text = stringResource(R.string.pattern_best, card.bestAccuracy),
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentSecondary
                    )
                } else {
                    Text(
                        text = stringResource(R.string.pattern_open),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.sprite_5),
                        contentDescription = stringResource(R.string.cd_locked_pattern),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.pattern_locked),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun PatternThumbnail(cells: List<Int>) {
    Canvas(modifier = Modifier.size(58.dp)) {
        val cellW = size.width / GameConfig.LANES
        val cellH = size.height / GameConfig.ROWS
        val dot = minOf(cellW, cellH) * 0.34f
        for (index in cells.indices) {
            val row = index / GameConfig.LANES
            val lane = index % GameConfig.LANES
            val cx = cellW * lane + cellW / 2f
            val cy = size.height - (cellH * row + cellH / 2f)
            drawCircle(
                color = BeadPalette[cells[index]],
                radius = dot,
                center = Offset(cx, cy)
            )
        }
        drawRect(
            color = SurfaceRaised,
            topLeft = Offset(0f, 0f),
            size = Size(size.width, size.height),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
        )
    }
}
