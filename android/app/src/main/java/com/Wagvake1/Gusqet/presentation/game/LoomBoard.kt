package com.Wagvake1.Gusqet.presentation.game

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Wagvake1.Gusqet.R
import com.Wagvake1.Gusqet.core.config.GameConfig
import com.Wagvake1.Gusqet.core.theme.AccentPrimary
import com.Wagvake1.Gusqet.core.theme.AccentSecondary
import com.Wagvake1.Gusqet.core.theme.BeadPalette
import com.Wagvake1.Gusqet.core.theme.BgDeep
import com.Wagvake1.Gusqet.core.theme.SurfaceElevated

private const val BOARD_UNITS = 8
private val BOARD_FRAME = 10.dp

fun boardCellSize(maxWidth: Dp, maxHeight: Dp): Dp {
    val widthLimit = if (maxWidth < 380.dp) maxWidth else 380.dp
    val byWidth = (widthLimit - BOARD_FRAME * 2) / GameConfig.LANES
    val byHeight = (maxHeight - BOARD_FRAME * 2) / BOARD_UNITS
    return if (byWidth < byHeight) byWidth else byHeight
}

@Composable
fun LoomBoard(
    state: GameUiState,
    cell: Dp,
    modifier: Modifier = Modifier
) {
    val boardWidth = cell * GameConfig.LANES + BOARD_FRAME * 2
    val boardHeight = cell * BOARD_UNITS + BOARD_FRAME * 2
    val density = LocalDensity.current.density
    val flipAngle by animateFloatAsState(
        targetValue = if (state.flipped) 180f else 0f,
        animationSpec = tween(450, easing = FastOutSlowInEasing)
    )
    Box(
        modifier = modifier
            .size(width = boardWidth, height = boardHeight)
            .graphicsLayer {
                rotationY = flipAngle
                cameraDistance = 14f * density
            }
            .background(
                brush = Brush.verticalGradient(
                    listOf(
                        BgDeep.copy(alpha = 0.72f),
                        SurfaceElevated.copy(alpha = 0.58f)
                    )
                ),
                shape = RoundedCornerShape(18.dp)
            )
            .border(
                width = 2.dp,
                color = AccentSecondary.copy(alpha = 0.26f),
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        WarpThreads(cell = cell, frame = BOARD_FRAME, height = boardHeight)
        if (flipAngle <= 90f) {
            FrontFace(state = state, cell = cell)
        } else {
            BackFace(state = state, cell = cell)
        }
    }
}

@Composable
private fun WarpThreads(cell: Dp, frame: Dp, height: Dp) {
    val stroke = with(LocalDensity.current) { 2.dp.toPx() }
    val cellPx = with(LocalDensity.current) { cell.toPx() }
    val framePx = with(LocalDensity.current) { frame.toPx() }
    Canvas(modifier = Modifier.size(width = cell * GameConfig.LANES + frame * 2, height = height)) {
        for (lane in 0 until GameConfig.LANES) {
            val x = framePx + cellPx * lane + cellPx / 2f
            drawLine(
                color = AccentSecondary.copy(alpha = 0.18f),
                start = Offset(x, framePx),
                end = Offset(x, size.height - framePx),
                strokeWidth = stroke
            )
        }
    }
}

@Composable
private fun FrontFace(state: GameUiState, cell: Dp) {
    for (rack in 0 until GameConfig.RACKS) {
        PegRack(
            pegs = state.pegRows.getOrElse(rack) { emptyList() },
            cell = cell,
            frame = BOARD_FRAME,
            top = BOARD_FRAME + cell * (rack + 1)
        )
    }
    for (index in state.target.indices) {
        val lane = index % GameConfig.LANES
        val row = index / GameConfig.LANES
        val threaded = state.cells.getOrElse(index) { -1 }
        val x = BOARD_FRAME + cell * lane
        val y = BOARD_FRAME + cell * (BOARD_UNITS - 1 - row)
        if (threaded >= 0) {
            BeadCell(
                color = threaded,
                size = cell * 0.82f,
                wrong = state.target[index] != threaded,
                contentDescription = null,
                modifier = Modifier
                    .offset(x = x + cell * 0.09f, y = y + cell * 0.09f)
            )
        } else if (state.guideEnabled) {
            BeadCell(
                color = state.target[index],
                size = cell * 0.82f,
                ghost = true,
                contentDescription = null,
                modifier = Modifier
                    .offset(x = x + cell * 0.09f, y = y + cell * 0.09f)
            )
        }
    }
    RowClasps(state = state, cell = cell)
    FallingBead(state = state, cell = cell)
}

@Composable
private fun RowClasps(state: GameUiState, cell: Dp) {
    for (row in 0 until GameConfig.ROWS) {
        val complete = (0 until GameConfig.LANES).all {
            state.cells.getOrElse(row * GameConfig.LANES + it) { -1 } >= 0
        }
        if (!complete) continue
        Image(
            painter = painterResource(R.drawable.sprite_5),
            contentDescription = stringResource(R.string.cd_row_locked),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset(
                    x = BOARD_FRAME * 0.2f,
                    y = BOARD_FRAME + cell * (BOARD_UNITS - 1 - row) + cell * 0.3f
                )
                .size(cell * 0.34f)
        )
    }
}

@Composable
private fun FallingBead(state: GameUiState, cell: Dp) {
    if (!state.falling || state.fallingColor < 0) return
    val targetX = BOARD_FRAME + cell * state.fallingLane + cell * 0.09f
    val landedRow = state.fallingRow
    val targetY = when {
        state.fallingStage == 0 -> BOARD_FRAME + cell * 0.09f
        state.fallingStage <= GameConfig.RACKS ->
            BOARD_FRAME + cell * state.fallingStage + cell * 0.09f

        landedRow >= 0 ->
            BOARD_FRAME + cell * (BOARD_UNITS - 1 - landedRow) + cell * 0.09f

        else -> BOARD_FRAME + cell * (BOARD_UNITS - 1) + cell * 0.09f
    }
    val x by animateDpAsState(
        targetValue = targetX,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 520f)
    )
    val y by animateDpAsState(
        targetValue = targetY,
        animationSpec = tween(220, easing = FastOutSlowInEasing)
    )
    val hue = BeadPalette[state.fallingColor % BeadPalette.size]
    Box(
        modifier = Modifier
            .offset(x = x, y = y - cell * 0.42f)
            .size(cell * 0.82f)
            .alpha(0.22f)
    ) {
        BeadCell(color = state.fallingColor, size = cell * 0.82f, contentDescription = null)
    }
    Box(
        modifier = Modifier
            .offset(x = x, y = y - cell * 0.2f)
            .size(cell * 0.82f)
            .alpha(0.40f)
    ) {
        BeadCell(color = state.fallingColor, size = cell * 0.82f, contentDescription = null)
    }
    Box(
        modifier = Modifier
            .offset(x = x, y = y)
            .size(cell)
            .background(
                brush = Brush.radialGradient(
                    listOf(hue.copy(alpha = 0.34f), AccentPrimary.copy(alpha = 0f))
                )
            ),
        contentAlignment = Alignment.TopStart
    ) {
        BeadCell(
            color = state.fallingColor,
            size = cell * 0.82f,
            contentDescription = stringResource(R.string.cd_falling_bead)
        )
    }
}

@Composable
private fun BackFace(state: GameUiState, cell: Dp) {
    for (index in state.target.indices) {
        val lane = index % GameConfig.LANES
        val row = index / GameConfig.LANES
        val x = BOARD_FRAME + cell * lane + cell * 0.09f
        val y = BOARD_FRAME + cell * (BOARD_UNITS - 1 - row) + cell * 0.09f
        BeadCell(
            color = state.target[index],
            size = cell * 0.82f,
            contentDescription = null,
            modifier = Modifier.offset(x = x, y = y)
        )
        val threaded = state.cells.getOrElse(index) { -1 }
        if (threaded >= 0) {
            Box(
                modifier = Modifier
                    .offset(x = x, y = y)
                    .size(cell * 0.82f)
                    .alpha(0.30f)
            ) {
                BeadCell(
                    color = threaded,
                    size = cell * 0.82f,
                    ghost = true,
                    contentDescription = null
                )
            }
        }
    }
    LaneTicks(state = state, cell = cell)
}

@Composable
private fun LaneTicks(state: GameUiState, cell: Dp) {
    val density = LocalDensity.current
    val tickPx = with(density) { 3.dp.toPx() }
    val cellPx = with(density) { cell.toPx() }
    val framePx = with(density) { BOARD_FRAME.toPx() }
    Canvas(
        modifier = Modifier
            .offset(y = BOARD_FRAME + cell * (GameConfig.RACKS + 1) - cell * 0.5f)
            .size(width = cell * GameConfig.LANES + BOARD_FRAME * 2, height = cell * 0.5f)
    ) {
        for (lane in 0 until GameConfig.LANES) {
            val matched = (0 until GameConfig.ROWS).all { row ->
                val index = row * GameConfig.LANES + lane
                state.cells.getOrElse(index) { -1 } == state.target.getOrElse(index) { -2 }
            }
            drawCircle(
                color = if (matched) {
                    AccentSecondary.copy(alpha = 0.9f)
                } else {
                    AccentPrimary.copy(alpha = 0.35f)
                },
                radius = if (matched) tickPx * 1.6f else tickPx,
                center = Offset(framePx + cellPx * (lane + 0.5f), size.height / 2f)
            )
        }
    }
}
