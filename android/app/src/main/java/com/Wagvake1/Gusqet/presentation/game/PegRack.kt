package com.Wagvake1.Gusqet.presentation.game

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Wagvake1.Gusqet.R
import com.Wagvake1.Gusqet.core.theme.AccentSecondary

@Composable
fun PegRack(
    pegs: List<Int>,
    cell: Dp,
    frame: Dp,
    top: Dp
) {
    pegs.forEachIndexed { order, lane ->
        val direction = if (order % 2 == 0) -1 else 1
        val targetX = frame + cell * lane
        val x by animateDpAsState(
            targetValue = targetX,
            animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f)
        )
        Box(
            modifier = Modifier
                .offset(x = x, y = top)
                .size(cell),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_4),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(cell * 0.62f)
                    .graphicsLayer { scaleX = if (direction < 0) 1f else -1f }
            )
            Canvas(
                modifier = Modifier
                    .size(cell * 0.3f)
                    .offset(y = cell * 0.3f)
            ) {
                val wedge = Path().apply {
                    if (direction < 0) {
                        moveTo(size.width, 0f)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height / 2f)
                    } else {
                        moveTo(0f, 0f)
                        lineTo(0f, size.height)
                        lineTo(size.width, size.height / 2f)
                    }
                    close()
                }
                drawPath(path = wedge, color = AccentSecondary.copy(alpha = 0.85f))
                drawCircle(
                    color = AccentSecondary.copy(alpha = 0.18f),
                    radius = size.minDimension * 0.62f,
                    center = Offset(size.width / 2f, size.height / 2f)
                )
            }
        }
    }
}
