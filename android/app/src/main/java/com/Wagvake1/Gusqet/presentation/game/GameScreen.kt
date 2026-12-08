package com.Wagvake1.Gusqet.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Wagvake1.Gusqet.R
import com.Wagvake1.Gusqet.core.config.GameConfig
import com.Wagvake1.Gusqet.core.di.ServiceLocator
import com.Wagvake1.Gusqet.core.theme.BgBase
import com.Wagvake1.Gusqet.core.theme.BgDeep
import com.Wagvake1.Gusqet.core.theme.Hairline
import com.Wagvake1.Gusqet.core.theme.SurfaceBase
import com.Wagvake1.Gusqet.core.theme.TextMuted
import com.Wagvake1.Gusqet.core.theme.TextPrimary
import com.Wagvake1.Gusqet.core.theme.TextSecondary
import com.Wagvake1.Gusqet.core.ui.PrimaryButton
import com.Wagvake1.Gusqet.core.ui.ScreenBackground
import com.Wagvake1.Gusqet.core.ui.SecondaryButton
import com.Wagvake1.Gusqet.domain.model.RoundStats
import com.Wagvake1.Gusqet.presentation.dialog.PauseDialog

@Composable
fun GameScreen(
    patternIndex: Int,
    onFinished: (RoundStats) -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(patternIndex) {
        gameViewModel.startRound(patternIndex)
    }
    LaunchedEffect(gameViewModel) {
        gameViewModel.events.collect { event -> onFinished(event.stats) }
    }
    DisposableEffect(gameViewModel) {
        onDispose { gameViewModel.pause() }
    }

    GameContent(
        state = state,
        onSlot = gameViewModel::selectSlot,
        onSlide = gameViewModel::slideRack,
        onDrop = gameViewModel::drop,
        onFlip = gameViewModel::toggleFlip,
        onPause = gameViewModel::pause,
        onResume = gameViewModel::resume,
        onMenu = onMenu
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    onSlot: (Int) -> Unit,
    onSlide: (Int, Int) -> Unit,
    onDrop: () -> Unit,
    onFlip: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(
                BgDeep.copy(alpha = 0.86f),
                BgBase.copy(alpha = 0.74f),
                BgDeep.copy(alpha = 0.92f)
            )
        ),
        warpAlpha = 0.09f,
        warpLines = 5
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(state = state, onMenu = onMenu, onPause = onPause)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val cell = boardCellSize(maxWidth, maxHeight)
                    LoomBoard(
                        state = state,
                        cell = cell,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.game_hint),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = TextMuted,
                    modifier = Modifier.weight(1f)
                )
                BeadQueueStrip(queue = state.nextBeads)
            }
            ControlBar(
                state = state,
                onSlot = onSlot,
                onSlide = onSlide,
                onDrop = onDrop,
                onFlip = onFlip
            )
        }
    }
    if (state.paused) {
        PauseDialog(
            beadsLeft = state.beadsLeft,
            onResume = onResume,
            onMenu = onMenu
        )
    }
}

@Composable
private fun GameHeader(
    state: GameUiState,
    onMenu: () -> Unit,
    onPause: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(Color.Black.copy(alpha = 0.34f))
            .border(width = 1.dp, color = Hairline)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlyphButton(
            iconRes = R.drawable.icon_home,
            description = stringResource(R.string.cd_back_to_menu),
            onClick = onMenu
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            if (state.patternNameRes != 0) {
                Text(
                    text = stringResource(state.patternNameRes),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(
                        R.string.beads_counter,
                        state.beadsLeft,
                        state.budget
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = TextSecondary,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
                Spacer(modifier = Modifier.width(10.dp))
                FlawPips(used = state.flaws)
            }
        }
        GlyphButton(
            iconRes = R.drawable.icon_pause,
            description = stringResource(R.string.cd_pause),
            onClick = onPause
        )
    }
}

@Composable
private fun GlyphButton(
    iconRes: Int,
    description: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .background(
                color = Color.White.copy(alpha = 0.06f),
                shape = RoundedCornerShape(14.dp)
            )
            .semantics { contentDescription = description }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun ControlBar(
    state: GameUiState,
    onSlot: (Int) -> Unit,
    onSlide: (Int, Int) -> Unit,
    onDrop: () -> Unit,
    onFlip: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        color = SurfaceBase.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, Hairline),
        shadowElevation = 20.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (rack in 0 until GameConfig.RACKS) {
                    RackSliderRow(
                        rack = rack,
                        canLeft = state.canSlide && state.racks.canShift(rack, -1),
                        canRight = state.canSlide && state.racks.canShift(rack, 1),
                        onSlide = onSlide,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            SlotChipRow(
                selected = state.selectedSlot,
                usable = state.usableSlots,
                enabled = !state.falling && !state.roundOver,
                onSelect = onSlot
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PrimaryButton(
                    text = stringResource(R.string.drop),
                    onClick = onDrop,
                    enabled = state.canDrop,
                    height = 56.dp,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.flip),
                    onClick = onFlip,
                    height = 56.dp,
                    modifier = Modifier.width(96.dp)
                )
            }
        }
    }
}
