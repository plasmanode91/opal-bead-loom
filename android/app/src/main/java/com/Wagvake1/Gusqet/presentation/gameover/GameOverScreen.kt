package com.Wagvake1.Gusqet.presentation.gameover

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Wagvake1.Gusqet.R
import com.Wagvake1.Gusqet.core.config.GameConfig
import com.Wagvake1.Gusqet.core.di.ServiceLocator
import com.Wagvake1.Gusqet.core.navigation.Screen
import com.Wagvake1.Gusqet.core.theme.AccentSecondary
import com.Wagvake1.Gusqet.core.theme.BeadPalette
import com.Wagvake1.Gusqet.core.theme.BeadRose
import com.Wagvake1.Gusqet.core.theme.BeadTeal
import com.Wagvake1.Gusqet.core.theme.BgBase
import com.Wagvake1.Gusqet.core.theme.BgDeep
import com.Wagvake1.Gusqet.core.theme.FlawRed
import com.Wagvake1.Gusqet.core.theme.SurfaceRaised
import com.Wagvake1.Gusqet.core.theme.TextPrimary
import com.Wagvake1.Gusqet.core.theme.TextSecondary
import com.Wagvake1.Gusqet.core.ui.GlassPlate
import com.Wagvake1.Gusqet.core.ui.PrimaryButton
import com.Wagvake1.Gusqet.core.ui.ScreenBackground
import com.Wagvake1.Gusqet.core.ui.SecondaryButton
import com.Wagvake1.Gusqet.core.ui.StatCardData
import com.Wagvake1.Gusqet.core.ui.StatCardRow
import com.Wagvake1.Gusqet.domain.model.RoundOutcome

@Composable
fun GameOverScreen(
    result: Screen.GameOver,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(result.patternIndex) {
        gameOverViewModel.bind(result.patternIndex)
    }

    GameOverContent(
        result = result,
        state = state,
        onPlayAgain = onPlayAgain,
        onMenu = onMenu
    )
}

@Composable
private fun GameOverContent(
    result: Screen.GameOver,
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val won = result.outcome == RoundOutcome.COMPLETE
    val motion = rememberInfiniteTransition(label = "result")
    val sweep by motion.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(900, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "sweep"
    )
    ScreenBackground(
        overlay = Brush.verticalGradient(
            if (won) {
                listOf(
                    AccentSecondary.copy(alpha = 0.26f),
                    BgBase.copy(alpha = 0.86f),
                    BgDeep.copy(alpha = 0.94f)
                )
            } else {
                listOf(
                    FlawRed.copy(alpha = 0.20f),
                    BgDeep.copy(alpha = 0.88f),
                    BgDeep.copy(alpha = 0.95f)
                )
            }
        ),
        warpAlpha = 0.10f,
        warpLines = 5
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 22.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(
                    when (result.outcome) {
                        RoundOutcome.COMPLETE -> R.string.outcome_complete
                        RoundOutcome.TORN -> R.string.outcome_torn
                        RoundOutcome.SPENT -> R.string.outcome_spent
                    }
                ),
                style = MaterialTheme.typography.displaySmall,
                color = if (won) TextPrimary else FlawRed,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(0.76f + sweep * 0.24f)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
            if (state.patternNameRes != 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(state.patternNameRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            GlassPlate(
                modifier = Modifier.size(width = 196.dp, height = 164.dp),
                radius = 22.dp,
                elevation = 18.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FinishedWeave(accuracy = result.accuracy, glow = sweep, won = won)
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            StatCardRow(
                cards = listOfNotNull(
                    StatCardData(
                        value = stringResource(R.string.value_percent, result.accuracy),
                        label = stringResource(R.string.stat_accuracy),
                        color = AccentSecondary
                    ),
                    StatCardData(
                        value = result.beadsUsed.toString(),
                        label = stringResource(R.string.stat_beads_used),
                        color = BeadTeal
                    ),
                    if (result.bestStreak > 0) {
                        StatCardData(
                            value = result.bestStreak.toString(),
                            label = stringResource(R.string.stat_best_streak),
                            color = BeadRose
                        )
                    } else {
                        null
                    }
                )
            )
            if (result.unlockedNext && state.nextPatternNameRes != 0) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(
                        R.string.unlock_line,
                        stringResource(state.nextPatternNameRes)
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = BeadTeal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.result_best, state.bestAccuracy),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(22.dp))
            PrimaryButton(
                text = stringResource(R.string.play_again),
                onClick = onPlayAgain,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                iconRes = R.drawable.icon_home,
                iconDescription = stringResource(R.string.cd_back_to_menu),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun FinishedWeave(accuracy: Int, glow: Float, won: Boolean) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cellW = size.width / GameConfig.LANES
        val cellH = size.height / GameConfig.ROWS
        val radius = minOf(cellW, cellH) * 0.30f
        val correct = (accuracy * GameConfig.CELLS) / 100
        for (index in 0 until GameConfig.CELLS) {
            val lane = index % GameConfig.LANES
            val row = index / GameConfig.LANES
            val center = Offset(
                cellW * lane + cellW / 2f,
                size.height - (cellH * row + cellH / 2f)
            )
            val matched = index < correct
            drawCircle(
                color = if (matched) {
                    BeadPalette[index % BeadPalette.size].copy(alpha = 0.55f + glow * 0.45f)
                } else {
                    SurfaceRaised
                },
                radius = radius,
                center = center
            )
            if (!matched) {
                drawCircle(
                    color = FlawRed.copy(alpha = 0.7f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 2f)
                )
            }
        }
        if (won) {
            drawLine(
                color = AccentSecondary.copy(alpha = 0.35f * glow),
                start = Offset(0f, size.height * glow),
                end = Offset(size.width, size.height * glow),
                strokeWidth = 6f
            )
        }
    }
}
