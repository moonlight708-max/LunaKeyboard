package com.example.ui.companion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalBackdropAnimationsEnabled
import com.example.ui.theme.rememberFrameClockSeconds
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LunaWelcomeOverlay(
    targetFps: Int = 90,
    autoDismiss: Boolean = true,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val animationsEnabled = LocalBackdropAnimationsEnabled.current
    val timeState = rememberFrameClockSeconds(active = true, targetFps = targetFps)
    val latestOnFinished by rememberUpdatedState(onFinished)

    var dismissed by remember { mutableStateOf(false) }
    var stageIconVisible by remember { mutableStateOf(!animationsEnabled) }
    var stageTitleVisible by remember { mutableStateOf(!animationsEnabled) }
    var stageActionVisible by remember { mutableStateOf(!animationsEnabled) }

    val progressAnim = remember { Animatable(if (animationsEnabled) 0f else 1f) }

    fun finishOnce() {
        if (!dismissed) {
            dismissed = true
            latestOnFinished()
        }
    }

    LaunchedEffect(animationsEnabled, autoDismiss) {
        if (!animationsEnabled) {
            stageIconVisible = true
            stageTitleVisible = true
            stageActionVisible = true
            if (autoDismiss) {
                delay(2200L)
                finishOnce()
            }
            return@LaunchedEffect
        }
        stageIconVisible = true
        delay(180L)
        stageTitleVisible = true
        delay(190L)
        stageActionVisible = true
        progressAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1950, easing = FastOutSlowInEasing),
        )
        if (autoDismiss) {
            delay(180L)
            finishOnce()
        }
    }

    val iconScale by animateFloatAsState(
        targetValue = if (stageIconVisible) 1f else 0.62f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "welcome_icon_scale",
    )
    val iconAlpha by animateFloatAsState(
        targetValue = if (stageIconVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 360),
        label = "welcome_icon_alpha",
    )

    val sparklePath = remember { Path() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF050816),
                        Color(0xFF0C122D),
                        Color(0xFF14183E),
                        Color(0xFF070B1A),
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("luna_welcome_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        // Luminous Aurora & Stardust Particle Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val t = timeState.value
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val cx = w * 0.5f
            val cy = h * 0.39f

            // Ambient radial aurora blooms
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x6638BDF8),
                        Color(0x286366F1),
                        Color.Transparent,
                    ),
                    center = Offset(cx + cos(t * 0.9f) * 26f, cy - 30f + sin(t * 0.7f) * 20f),
                    radius = w * 0.65f,
                ),
                center = Offset(cx, cy - 20f),
                radius = w * 0.65f,
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x55A855F7),
                        Color(0x22EC4899),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.72f, h * 0.56f),
                    radius = w * 0.52f,
                ),
                center = Offset(w * 0.72f, h * 0.56f),
                radius = w * 0.52f,
            )

            // Orbital Halo Rings around the emblem center
            val outerRingR = minOf(w, h) * 0.25f
            val innerRingR = outerRingR * 0.78f

            rotate(degrees = t * 22f, pivot = Offset(cx, cy)) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color(0xFF38BDF8),
                            Color(0x44818CF8),
                            Color.Transparent,
                            Color(0xFFA855F7),
                            Color(0xFF38BDF8),
                        )
                    ),
                    startAngle = 0f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(cx - outerRingR, cy - outerRingR),
                    size = Size(outerRingR * 2f, outerRingR * 2f),
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            rotate(degrees = -t * 32f, pivot = Offset(cx, cy)) {
                drawArc(
                    color = Color(0x88FDE68A),
                    startAngle = 35f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(cx - innerRingR, cy - innerRingR),
                    size = Size(innerRingR * 2f, innerRingR * 2f),
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
                )
                drawArc(
                    color = Color(0x777DD3FC),
                    startAngle = 215f,
                    sweepAngle = 105f,
                    useCenter = false,
                    topLeft = Offset(cx - innerRingR, cy - innerRingR),
                    size = Size(innerRingR * 2f, innerRingR * 2f),
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // Rising drifting stardust motes
            val px = density
            for (i in 0..17) {
                val seed = i / 18f
                val xFrac = (0.06f + seed * 0.88f + 0.04f * sin(t * 0.85f + i * 1.9f)).coerceIn(0.03f, 0.97f)
                val yFrac = 1f - ((t * (0.09f + (i % 4) * 0.024f) + seed * 1.3f) % 1.15f)
                val alpha = (sin((yFrac.coerceIn(0f, 1f)) * PI.toFloat()) * 0.78f).coerceIn(0f, 0.78f)
                val dotColor = when (i % 3) {
                    0 -> Color(0xFF7DD3FC)
                    1 -> Color(0xFFFDE68A)
                    else -> Color(0xFFC4B5FD)
                }
                val center = Offset(w * xFrac, h * yFrac)
                drawCircle(
                    color = dotColor.copy(alpha = alpha * 0.34f),
                    radius = (3.8f + (i % 3)) * px,
                    center = center,
                )
                drawCircle(
                    color = dotColor.copy(alpha = alpha),
                    radius = 1.5f * px,
                    center = center,
                )
            }

            // 4-point twinkling stars
            val sparkles = listOf(
                Triple(0.16f, 0.22f, 5.5f),
                Triple(0.84f, 0.20f, 6.0f),
                Triple(0.20f, 0.62f, 4.6f),
                Triple(0.83f, 0.58f, 5.2f),
                Triple(0.50f, 0.14f, 4.4f),
            )
            sparkles.forEachIndexed { idx, (xf, yf, baseR) ->
                val pulse = 0.45f + 0.55f * ((sin(t * 2.4f + idx * 1.3f) + 1f) * 0.5f)
                val r = baseR * px * (0.72f + 0.42f * pulse)
                val inner = r * 0.22f
                val sx = w * xf
                val sy = h * yf
                sparklePath.reset()
                sparklePath.moveTo(sx, sy - r)
                sparklePath.lineTo(sx + inner, sy - inner)
                sparklePath.lineTo(sx + r, sy)
                sparklePath.lineTo(sx + inner, sy + inner)
                sparklePath.lineTo(sx, sy + r)
                sparklePath.lineTo(sx - inner, sy + inner)
                sparklePath.lineTo(sx - r, sy)
                sparklePath.lineTo(sx - inner, sy - inner)
                sparklePath.close()
                drawPath(
                    path = sparklePath,
                    color = (if (idx % 2 == 0) Color(0xFFFDE68A) else Color(0xFFBAE6FD))
                        .copy(alpha = (0.85f * pulse).coerceIn(0f, 1f)),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Hero Emblem with spring entrance + float bobbing
            val bobOffsetDp = if (animationsEnabled) {
                (sin(timeState.value * 2.2f) * 5f).dp
            } else {
                0.dp
            }
            Box(
                modifier = Modifier
                    .size(124.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                        alpha = iconAlpha
                        translationY = bobOffsetDp.toPx()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0x5538BDF8), Color(0x55A855F7))
                            )
                        )
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF7DD3FC), Color(0xFFC084FC), Color(0xFFFDE68A))
                            ),
                            shape = RoundedCornerShape(32.dp),
                        )
                        .padding(6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.luna_v2_app_icon_1796290636815),
                        contentDescription = stringResource(R.string.cd_app_icon),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(26.dp)),
                    )
                }
            }

            // Staggered Title & Feature Tagline
            AnimatedVisibility(
                visible = stageTitleVisible,
                enter = fadeIn(tween(340)) + slideInVertically(
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
                    initialOffsetY = { it / 3 },
                ),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .border(1.dp, Color(0x667DD3FC), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFFDE68A),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "WELCOME TO",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp,
                            color = Color(0xFFBAE6FD),
                        )
                    }

                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text = "v2.2 Ultra • Zero-Lag Engine, 2D Trackpad, Calculator & Studio",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Shimmer Progress Track + Enter Button
            AnimatedVisibility(
                visible = stageActionVisible,
                enter = fadeIn(tween(280)) + slideInVertically(
                    animationSpec = tween(300),
                    initialOffsetY = { it / 4 },
                ),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    // Glowing Animated Progress Track
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f)),
                    ) {
                        val fraction = progressAnim.value.coerceIn(0.06f, 1f)
                        val shimmerShift = ((timeState.value * 0.8f) % 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            colorScheme.primary,
                                            Color(0xFF38BDF8),
                                            if (shimmerShift > 0.5f) Color(0xFFFDE68A) else Color(0xFFC084FC),
                                        )
                                    )
                                ),
                        )
                    }

                    // Enter / Skip Pill (always 48dp+ interactive touch target)
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                            .clickable(onClick = ::finishOnce)
                            .padding(horizontal = 22.dp, vertical = 12.dp)
                            .testTag("welcome_continue_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Enter Luna Studio",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Enter app",
                                tint = Color(0xFFBAE6FD),
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "Crafted for zero-lag 120fps typing",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.55f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp)
                .alpha(if (stageActionVisible) 1f else 0f),
        )
    }
}
