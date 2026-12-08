package com.Wagvake1.Gusqet.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Wagvake1.Gusqet.core.theme.Hairline
import com.Wagvake1.Gusqet.core.theme.SurfaceElevated

@Composable
fun GlassPlate(
    modifier: Modifier = Modifier,
    radius: Dp = 22.dp,
    elevation: Dp = 14.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(radius),
        color = SurfaceElevated.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, Hairline),
        shadowElevation = elevation
    ) {
        Box(content = content)
    }
}
