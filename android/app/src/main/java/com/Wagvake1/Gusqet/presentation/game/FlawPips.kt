package com.Wagvake1.Gusqet.presentation.game

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.Wagvake1.Gusqet.core.config.GameConfig
import com.Wagvake1.Gusqet.R
import com.Wagvake1.Gusqet.core.theme.FlawRed
import com.Wagvake1.Gusqet.core.theme.SurfaceRaised

@Composable
fun FlawPips(
    used: Int,
    modifier: Modifier = Modifier
) {
    val description = stringResource(R.string.cd_flaws, used, GameConfig.FLAW_LIMIT)
    Row(
        modifier = modifier.semantics {
            contentDescription = description
            liveRegion = LiveRegionMode.Polite
        },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (pip in 0 until GameConfig.FLAW_LIMIT) {
            val color by animateColorAsState(
                targetValue = if (pip < used) FlawRed else SurfaceRaised,
                animationSpec = tween(220)
            )
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(color = color, shape = CircleShape)
            )
        }
    }
}
