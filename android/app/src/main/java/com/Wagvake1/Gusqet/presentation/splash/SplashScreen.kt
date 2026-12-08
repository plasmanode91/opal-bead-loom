package com.Wagvake1.Gusqet.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Wagvake1.Gusqet.R
import com.Wagvake1.Gusqet.core.di.ServiceLocator
import com.Wagvake1.Gusqet.core.theme.AccentPrimary
import com.Wagvake1.Gusqet.core.theme.AccentSecondary
import com.Wagvake1.Gusqet.core.theme.BgDeep
import com.Wagvake1.Gusqet.core.theme.BgViolet
import com.Wagvake1.Gusqet.core.theme.SurfaceElevated
import com.Wagvake1.Gusqet.core.theme.SurfaceRaised
import com.Wagvake1.Gusqet.core.theme.TextMuted
import com.Wagvake1.Gusqet.core.theme.TextPrimary
import com.Wagvake1.Gusqet.core.theme.TextSecondary
import com.Wagvake1.Gusqet.core.ui.ScreenBackground

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()

    LaunchedEffect(finished) {
        if (finished) onFinished()
    }

    SplashContent()
}

@Composable
private fun SplashContent() {
    val motion = rememberInfiniteTransition(label = "splash")
    val ringAngle by motion.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing)),
        label = "ring"
    )
    val shimmer by motion.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(2200, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "shimmer"
    )
    val drift by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(5200, easing = LinearEasing),
            RepeatMode.Reverse
        ),
        label = "drift"
    )

    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(
                BgDeep.copy(alpha = 0.90f),
                BgViolet.copy(alpha = 0.82f),
                BgDeep.copy(alpha = 0.94f)
            )
        ),
        warpAlpha = 0.07f,
        warpLines = 13
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(AccentPrimary.copy(alpha = 0.20f), Color.Transparent),
                        radius = 620f
                    )
                )
        )
        MoteField(drift = drift)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(
                    modifier = Modifier
                        .size(216.dp)
                        .rotate(ringAngle)
                ) {
                    val widest = size.minDimension / 2f
                    listOf(1f, 0.82f, 0.64f).forEachIndexed { index, factor ->
                        drawCircle(
                            color = AccentSecondary.copy(alpha = 0.22f - index * 0.05f),
                            radius = widest * factor,
                            style = Stroke(width = 2f)
                        )
                    }
                }
                Canvas(
                    modifier = Modifier
                        .size(196.dp)
                        .rotate(-ringAngle * 0.6f)
                ) {
                    val radius = size.minDimension / 2f
                    for (i in 0 until 12) {
                        val angle = (kotlin.math.PI * 2 * i / 12).toFloat()
                        drawCircle(
                            color = AccentPrimary.copy(alpha = 0.30f),
                            radius = 3f,
                            center = center + Offset(
                                radius * 0.94f * kotlin.math.cos(angle),
                                radius * 0.94f * kotlin.math.sin(angle)
                            )
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(CircleShape),
                    shape = CircleShape,
                    color = SurfaceElevated.copy(alpha = 0.76f),
                    border = BorderStroke(1.dp, AccentSecondary.copy(alpha = 0.26f)),
                    shadowElevation = 20.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(R.drawable.logo),
                            contentDescription = stringResource(R.string.cd_logo),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(132.dp)
                                .alpha(0.70f + shimmer * 0.30f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(36.dp))
            Text(
                text = stringResource(R.string.app_title),
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(0.78f + shimmer * 0.22f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.splash_tagline),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                letterSpacing = 2.4.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(44.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .width(148.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = AccentSecondary,
                trackColor = SurfaceRaised
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.loading),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun MoteField(drift: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val seeds = listOf(0.14f, 0.28f, 0.44f, 0.61f, 0.76f, 0.9f)
        seeds.forEachIndexed { index, x ->
            val phase = (drift + index * 0.17f) % 1f
            val y = size.height * (0.88f - phase * 0.62f)
            drawCircle(
                color = AccentSecondary.copy(alpha = 0.10f + 0.16f * (1f - phase)),
                radius = 4f + index % 3 * 2.5f,
                center = Offset(size.width * x, y)
            )
        }
    }
}
