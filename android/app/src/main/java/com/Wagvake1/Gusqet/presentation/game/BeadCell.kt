package com.Wagvake1.Gusqet.presentation.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Wagvake1.Gusqet.R
import com.Wagvake1.Gusqet.core.theme.BeadPalette
import com.Wagvake1.Gusqet.core.theme.FlawRed

val beadSprites = listOf(R.drawable.sprite_1, R.drawable.sprite_2, R.drawable.sprite_3)

@Composable
fun BeadCell(
    color: Int,
    size: Dp,
    modifier: Modifier = Modifier,
    ghost: Boolean = false,
    wrong: Boolean = false,
    contentDescription: String? = null
) {
    if (color < 0) return
    val hue = BeadPalette[color % BeadPalette.size]
    Box(
        modifier = modifier
            .size(size)
            .then(
                if (wrong) {
                    Modifier.border(1.5.dp, FlawRed, CircleShape)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(beadSprites[color % beadSprites.size]),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(size * 0.92f)
                .alpha(if (ghost) 0.24f else 1f)
                .then(
                    if (ghost) {
                        Modifier
                    } else {
                        Modifier.shadow(
                            elevation = 10.dp,
                            shape = CircleShape,
                            clip = false,
                            ambientColor = hue,
                            spotColor = hue
                        )
                    }
                )
        )
    }
}
