package com.Wagvake1.Gusqet.presentation.menu

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Wagvake1.Gusqet.R
import com.Wagvake1.Gusqet.core.config.GameConfig
import com.Wagvake1.Gusqet.core.di.ServiceLocator
import com.Wagvake1.Gusqet.core.theme.AccentSecondary
import com.Wagvake1.Gusqet.core.theme.BeadPalette
import com.Wagvake1.Gusqet.core.theme.BeadTeal
import com.Wagvake1.Gusqet.core.theme.BgBase
import com.Wagvake1.Gusqet.core.theme.Hairline
import com.Wagvake1.Gusqet.core.theme.SurfaceBase
import com.Wagvake1.Gusqet.core.theme.TextPrimary
import com.Wagvake1.Gusqet.core.theme.TextSecondary
import com.Wagvake1.Gusqet.core.ui.PrimaryButton
import com.Wagvake1.Gusqet.core.ui.ScreenBackground
import com.Wagvake1.Gusqet.core.ui.SecondaryButton
import com.Wagvake1.Gusqet.core.ui.StatCardData
import com.Wagvake1.Gusqet.core.ui.StatCardRow
import com.Wagvake1.Gusqet.presentation.dialog.RulesDialog

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onPatterns: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()
    var rulesVisible by rememberSaveable { mutableStateOf(false) }

    MenuContent(
        state = state,
        onPlay = { onPlay(state.unlockedIndex) },
        onPatterns = onPatterns,
        onRules = { rulesVisible = true },
        onToggleGuide = menuViewModel::toggleGuide
    )

    if (rulesVisible) {
        RulesDialog(onClose = { rulesVisible = false })
    }
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: () -> Unit,
    onPatterns: () -> Unit,
    onRules: () -> Unit,
    onToggleGuide: () -> Unit
) {
    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(
                BgBase.copy(alpha = 0.18f),
                BgBase.copy(alpha = 0.52f),
                BgBase.copy(alpha = 0.92f)
            )
        ),
        warpAlpha = 0.14f,
        warpLines = 7
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                BeadCluster()
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = SurfaceBase.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, Hairline),
                shadowElevation = 24.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.logo),
                            contentDescription = stringResource(R.string.cd_logo),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.app_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.menu_tagline),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        letterSpacing = 1.4.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    val earned = listOfNotNull(
                        if (state.bestAccuracy > 0) {
                            StatCardData(
                                value = stringResource(
                                    R.string.value_percent,
                                    state.bestAccuracy
                                ),
                                label = stringResource(R.string.stat_best_accuracy),
                                color = AccentSecondary
                            )
                        } else {
                            null
                        },
                        if (state.patternsCompleted > 0) {
                            StatCardData(
                                value = stringResource(
                                    R.string.value_fraction,
                                    state.patternsCompleted,
                                    state.patternCount
                                ),
                                label = stringResource(R.string.stat_patterns_woven),
                                color = BeadTeal
                            )
                        } else {
                            null
                        }
                    )
                    val loomFacts = listOf(
                        StatCardData(
                            value = GameConfig.LANES.toString(),
                            label = stringResource(R.string.stat_warp_lines),
                            color = AccentSecondary
                        ),
                        StatCardData(
                            value = (state.unlockedIndex + 1).toString(),
                            label = stringResource(R.string.stat_patterns_open),
                            color = BeadTeal
                        )
                    )
                    StatCardRow(cards = (earned + loomFacts).take(2))
                    Spacer(modifier = Modifier.height(14.dp))
                    GuideChip(enabled = state.guideEnabled, onToggle = onToggleGuide)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.menu_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PrimaryButton(
                        text = stringResource(R.string.play),
                        onClick = onPlay,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SecondaryButton(
                            text = stringResource(R.string.patterns),
                            onClick = onPatterns,
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryButton(
                            text = stringResource(R.string.rules),
                            onClick = onRules,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideChip(enabled: Boolean, onToggle: () -> Unit) {
    val activeState = stringResource(
        if (enabled) R.string.state_guide_on else R.string.state_guide_off
    )
    SecondaryButton(
        text = stringResource(if (enabled) R.string.guide_on else R.string.guide_off),
        onClick = onToggle,
        height = 44.dp,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { stateDescription = activeState }
    )
}

@Composable
private fun BeadCluster() {
    val motion = rememberInfiniteTransition(label = "cluster")
    val drift by motion.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            tween(4800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "drift"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_4),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(34.dp)
                    .offset(y = (-drift * 0.6f).dp)
            )
            ClusterBead(R.drawable.sprite_1, 54.dp, BeadPalette[0], drift)
            ClusterBead(R.drawable.sprite_2, 44.dp, BeadPalette[1], -drift)
            ClusterBead(R.drawable.sprite_3, 50.dp, BeadPalette[2], drift * 0.5f)
            Image(
                painter = painterResource(R.drawable.sprite_4),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(34.dp)
                    .offset(y = (drift * 0.6f).dp)
            )
        }
    }
}

@Composable
private fun ClusterBead(
    resource: Int,
    size: Dp,
    glow: Color,
    drift: Float
) {
    Image(
        painter = painterResource(resource),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .size(size)
            .offset(y = drift.dp)
            .shadow(
                elevation = 16.dp,
                shape = CircleShape,
                clip = false,
                ambientColor = glow,
                spotColor = glow
            )
    )
}
