package com.example.ui.theme

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LunaThemeMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class StarSeed(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val phase: Float,
    val speed: Float,
)

private data class PetalSeed(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val swayAmp: Float,
    val sizeDp: Float,
    val rotSpeed: Float,
    val color: Color,
)

private object BackdropBrushes {
    val AuroraSky = Brush.verticalGradient(
        colors = listOf(Color(0xFF060E1B), Color(0xFF0A192B), Color(0xFF07111F))
    )
    val AuroraCurtain1 = Brush.verticalGradient(
        colors = listOf(
            Color(0x552DD4BF),
            Color(0x4438BDF8),
            Color(0x4D818CF8),
            Color(0x1107111F),
        )
    )
    val AuroraCurtain2 = Brush.verticalGradient(
        colors = listOf(Color(0x4A34D399), Color(0x2814B8A6), Color.Transparent)
    )

    val NebulaSky = Brush.verticalGradient(
        colors = listOf(Color(0xFF0A0618), Color(0xFF160B2E), Color(0xFF0D081F))
    )
    val NebulaOrb1 = Brush.radialGradient(
        colors = listOf(Color(0x709333EA), Color(0x286366F1), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )
    val NebulaOrb2 = Brush.radialGradient(
        colors = listOf(Color(0x66EC4899), Color(0x22A855F7), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )
    val NebulaOrb3 = Brush.radialGradient(
        colors = listOf(Color(0x4D38BDF8), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )

    val OceanSky = Brush.verticalGradient(
        colors = listOf(Color(0xFF04101B), Color(0xFF082032), Color(0xFF051320))
    )
    val OceanWave1 = Brush.verticalGradient(
        colors = listOf(Color(0x580EA5E9), Color(0x260284C7), Color.Transparent)
    )
    val OceanWave2 = Brush.verticalGradient(
        colors = listOf(Color(0x4D2DD4BF), Color(0x1E0EA5E9), Color.Transparent)
    )

    val SakuraSky = Brush.verticalGradient(
        colors = listOf(Color(0xFF170A16), Color(0xFF281124), Color(0xFF1A0B18))
    )
    val SakuraGlow = Brush.radialGradient(
        colors = listOf(Color(0x4DF472B6), Color(0x18EC4899), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )

    val GoddessSky = Brush.verticalGradient(
        colors = listOf(Color(0xFF060414), Color(0xFF120C2E), Color(0xFF09061B))
    )
    val GoddessVignette = Brush.horizontalGradient(
        colors = listOf(Color(0x9C070515), Color(0x1809061B), Color(0x0A070515), Color(0x68060412))
    )
    val GoddessBottomFade = Brush.verticalGradient(
        colors = listOf(Color(0x28060414), Color.Transparent, Color(0x1409061B), Color(0x9E070514))
    )
    val GoddessHaloViolet = Brush.radialGradient(
        colors = listOf(Color(0x708B5CF6), Color(0x286366F1), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )
    val GoddessHaloGold = Brush.radialGradient(
        colors = listOf(Color(0x6BFDE68A), Color(0x26F59E0B), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )
    val GoddessRibbon = Brush.verticalGradient(
        colors = listOf(Color(0x52A78BFA), Color(0x24FDE68A), Color.Transparent)
    )
    val GoddessRibbonGold = Brush.verticalGradient(
        colors = listOf(Color(0x30FDE68A), Color(0x14C4B5FD), Color.Transparent)
    )
}

private val StarSeeds = listOf(
    StarSeed(0.08f, 0.16f, 1.3f, 0.2f, 1.8f),
    StarSeed(0.18f, 0.42f, 1.0f, 1.4f, 2.3f),
    StarSeed(0.27f, 0.14f, 1.5f, 2.5f, 1.6f),
    StarSeed(0.39f, 0.30f, 1.1f, 3.8f, 2.1f),
    StarSeed(0.51f, 0.12f, 1.4f, 0.9f, 2.5f),
    StarSeed(0.63f, 0.38f, 1.2f, 4.1f, 1.7f),
    StarSeed(0.74f, 0.19f, 1.6f, 2.1f, 2.0f),
    StarSeed(0.84f, 0.45f, 1.0f, 5.0f, 2.4f),
    StarSeed(0.92f, 0.22f, 1.4f, 1.1f, 1.9f),
    StarSeed(0.14f, 0.72f, 1.1f, 3.1f, 2.2f),
    StarSeed(0.46f, 0.68f, 1.3f, 0.6f, 1.5f),
    StarSeed(0.81f, 0.78f, 1.2f, 2.9f, 2.0f),
)

private val SakuraPetals = listOf(
    PetalSeed(0.07f, 0.10f, 0.11f, 18f, 5.2f, 38f, Color(0xC7FBCFE8)),
    PetalSeed(0.15f, 0.48f, 0.14f, 24f, 4.4f, -44f, Color(0xC7F9A8D4)),
    PetalSeed(0.23f, 0.82f, 0.09f, 16f, 5.8f, 30f, Color(0xC7FDA4AF)),
    PetalSeed(0.32f, 0.26f, 0.13f, 22f, 4.8f, 52f, Color(0xC7FBCFE8)),
    PetalSeed(0.42f, 0.65f, 0.12f, 20f, 5.0f, -35f, Color(0xC7F472B6)),
    PetalSeed(0.51f, 0.04f, 0.15f, 25f, 4.2f, 46f, Color(0xC7FDA4AF)),
    PetalSeed(0.60f, 0.41f, 0.10f, 19f, 5.6f, -40f, Color(0xC7FBCFE8)),
    PetalSeed(0.69f, 0.79f, 0.13f, 21f, 4.6f, 34f, Color(0xC7F9A8D4)),
    PetalSeed(0.78f, 0.18f, 0.11f, 17f, 5.4f, -48f, Color(0xC7FDA4AF)),
    PetalSeed(0.87f, 0.54f, 0.14f, 23f, 4.5f, 41f, Color(0xC7FBCFE8)),
    PetalSeed(0.94f, 0.90f, 0.10f, 15f, 5.1f, -32f, Color(0xC7F9A8D4)),
    PetalSeed(0.36f, 0.92f, 0.12f, 18f, 4.3f, 28f, Color(0xC7F472B6)),
)

val LocalBackdropAnimationsEnabled = staticCompositionLocalOf { true }

private const val FRAME_INTERVAL_24FPS_NANOS = 41_000_000L
private const val FRAME_INTERVAL_60FPS_NANOS = 15_500_000L
private const val FRAME_INTERVAL_90FPS_NANOS = 10_600_000L

@Composable
fun rememberFrameClockSeconds(active: Boolean, targetFps: Int = 90): State<Float> {
    val enabled = active && LocalBackdropAnimationsEnabled.current
    val intervalNanos = when {
        targetFps >= 90 -> FRAME_INTERVAL_90FPS_NANOS
        targetFps <= 30 -> FRAME_INTERVAL_24FPS_NANOS
        else -> FRAME_INTERVAL_60FPS_NANOS
    }
    val timeSec = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(enabled, intervalNanos) {
        if (!enabled) return@LaunchedEffect
        var startNanos = -1L
        var lastEmitNanos = -1L
        while (true) {
            withInfiniteAnimationFrameNanos { frameNanos ->
                if (startNanos < 0L) startNanos = frameNanos
                if (lastEmitNanos < 0L || frameNanos - lastEmitNanos >= intervalNanos) {
                    lastEmitNanos = frameNanos
                    timeSec.floatValue = (frameNanos - startNanos) / 1_000_000_000f
                }
            }
        }
    }
    return timeSec
}

@Composable
fun AnimatedThemeBackdrop(
    themeMode: LunaThemeMode,
    modifier: Modifier = Modifier,
    ambientStatic: Boolean = false,
    targetFps: Int = 90,
    externalTimeState: State<Float>? = null,
) {
    val shouldAnimate = externalTimeState == null && (themeMode.isAnimated || ambientStatic)
    val internalTimeState = rememberFrameClockSeconds(active = shouldAnimate, targetFps = targetFps)
    val timeState = externalTimeState ?: internalTimeState
    val path1 = remember { Path() }
    val path2 = remember { Path() }
    val petalPath = remember { Path() }

    Canvas(modifier = modifier.clipToBounds()) {
        val t = timeState.value
        when (themeMode) {
            LunaThemeMode.AURORA -> drawAurora(t, path1, path2)
            LunaThemeMode.NEBULA -> drawNebula(t)
            LunaThemeMode.OCEAN -> drawOcean(t, path1, path2)
            LunaThemeMode.SAKURA -> drawSakura(t, petalPath)
            LunaThemeMode.CYBER_NEON -> drawCyberNeon(t)
            LunaThemeMode.GOLDEN_ECLIPSE -> drawGoldenEclipse(t)
            LunaThemeMode.CRIMSON_VELVET -> drawCrimsonVelvet(t, path1, path2)
            LunaThemeMode.EMERALD_MIST -> drawEmeraldMist(t, path1, path2)
            LunaThemeMode.CHRISTMAS -> drawChristmasSnow(t, path1, path2)
            LunaThemeMode.LIGHT -> {
                drawRect(color = LightLunaKeyboardColors.deckBackground)
            }
            LunaThemeMode.DARK,
            LunaThemeMode.AUTO -> {
                drawRect(color = DarkLunaKeyboardColors.deckBackground)
                if (ambientStatic) {
                    drawStars(t, alphaScale = 0.45f, tint = Color(0xFFB4C8FF))
                }
            }
        }
    }
}

@Composable
fun GoddessHeroBackdrop(
    modifier: Modifier = Modifier,
    targetFps: Int = 90,
    externalTimeState: State<Float>? = null,
) {
    val internalTimeState = rememberFrameClockSeconds(
        active = externalTimeState == null,
        targetFps = targetFps,
    )
    val timeState = externalTimeState ?: internalTimeState
    val ribbonPath = remember { Path() }
    val sparklePath = remember { Path() }

    Box(modifier = modifier.clipToBounds()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(BackdropBrushes.GoddessSky),
        )
        Image(
            painter = painterResource(id = R.drawable.img_goddess_luna),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            alpha = 0.92f,
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    val t = timeState.value
                    val floatY = sin(t * 0.72f) * 3.8.dp.toPx()
                    val swayX = cos(t * 0.45f) * 2.0.dp.toPx()
                    val breathe = 1.06f + 0.024f * sin(t * 0.52f)
                    translationX = size.width * 0.14f + swayX
                    translationY = -size.height * 0.06f + floatY
                    scaleX = breathe
                    scaleY = breathe
                    rotationZ = 0.65f * sin(t * 0.42f)
                },
        )
        // Left-side protective gradient scrim so Hero text & status pills stay crisp over the artwork
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xEE070515),
                        0.46f to Color(0xBD0D0926),
                        0.78f to Color(0x3D120C2E),
                        1.0f to Color(0x24070515),
                    )
                ),
        )
        Canvas(modifier = Modifier.matchParentSize()) {
            drawGoddessLuna(
                t = timeState.value,
                ribbonPath = ribbonPath,
                sparklePath = sparklePath,
                offsetX = 0.18f,
                offsetY = -0.06f,
            )
        }
    }
}

private fun DrawScope.drawAurora(t: Float, path1: Path, path2: Path) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawRect(brush = BackdropBrushes.AuroraSky)

    path1.reset()
    val steps = 16
    path1.moveTo(0f, h)
    for (i in 0..steps) {
        val frac = i / steps.toFloat()
        val x = w * frac
        val wave = sin(frac * PI.toFloat() * 2.2f + t * 0.95f) * h * 0.16f +
            cos(frac * PI.toFloat() * 3.8f - t * 0.65f) * h * 0.08f
        val y = h * 0.36f + wave
        path1.lineTo(x, y)
    }
    path1.lineTo(w, h)
    path1.close()

    drawPath(path = path1, brush = BackdropBrushes.AuroraCurtain1)

    path2.reset()
    path2.moveTo(0f, h)
    for (i in 0..steps) {
        val frac = i / steps.toFloat()
        val x = w * frac
        val wave = cos(frac * PI.toFloat() * 2.6f - t * 1.15f) * h * 0.13f +
            sin(frac * PI.toFloat() * 1.5f + t * 0.7f) * h * 0.07f
        val y = h * 0.56f + wave
        path2.lineTo(x, y)
    }
    path2.lineTo(w, h)
    path2.close()

    drawPath(path = path2, brush = BackdropBrushes.AuroraCurtain2)

    drawStars(t, alphaScale = 0.7f, tint = Color(0xFFCCFBF1))
}

private fun DrawScope.drawNebula(t: Float) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawRect(brush = BackdropBrushes.NebulaSky)

    drawScaledOrb(
        brush = BackdropBrushes.NebulaOrb1,
        cx = w * (0.28f + 0.18f * cos(t * 0.55f)),
        cy = h * (0.38f + 0.18f * sin(t * 0.72f)),
        radius = w * 0.55f,
    )
    drawScaledOrb(
        brush = BackdropBrushes.NebulaOrb2,
        cx = w * (0.72f + 0.16f * sin(t * 0.48f)),
        cy = h * (0.58f + 0.16f * cos(t * 0.62f)),
        radius = w * 0.48f,
    )
    drawScaledOrb(
        brush = BackdropBrushes.NebulaOrb3,
        cx = w * (0.50f + 0.22f * sin(t * 0.35f + 1.2f)),
        cy = h * (0.28f + 0.14f * cos(t * 0.50f)),
        radius = w * 0.38f,
    )

    drawStars(t, alphaScale = 0.85f, tint = Color(0xFFE9D5FF))
}

private fun DrawScope.drawOcean(t: Float, path1: Path, path2: Path) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawRect(brush = BackdropBrushes.OceanSky)

    val steps = 18
    path1.reset()
    path1.moveTo(0f, h)
    for (i in 0..steps) {
        val frac = i / steps.toFloat()
        val x = w * frac
        val y = h * 0.34f +
            sin(frac * PI.toFloat() * 3.0f - t * 1.4f) * h * 0.11f +
            cos(frac * PI.toFloat() * 1.8f + t * 0.8f) * h * 0.06f
        path1.lineTo(x, y)
    }
    path1.lineTo(w, h)
    path1.close()

    drawPath(path = path1, brush = BackdropBrushes.OceanWave1)

    path2.reset()
    path2.moveTo(0f, h)
    for (i in 0..steps) {
        val frac = i / steps.toFloat()
        val x = w * frac
        val y = h * 0.58f +
            cos(frac * PI.toFloat() * 2.5f + t * 1.65f) * h * 0.10f +
            sin(frac * PI.toFloat() * 4.0f - t * 1.1f) * h * 0.04f
        path2.lineTo(x, y)
    }
    path2.lineTo(w, h)
    path2.close()

    drawPath(path = path2, brush = BackdropBrushes.OceanWave2)

    val pxScale = density
    val eightDp = 8f * pxScale
    for (i in 0 until 8) {
        val seed = StarSeeds[i]
        val cycle = ((seed.yFrac - t * (0.08f + seed.speed * 0.02f)) % 1f + 1f) % 1f
        val x = w * seed.xFrac + sin(t * 1.5f + seed.phase) * eightDp
        val y = h * cycle
        drawCircle(
            color = Color(0x667DD3FC),
            radius = seed.radiusDp * 1.5f * pxScale,
            center = Offset(x, y),
        )
    }
}

private fun DrawScope.drawSakura(t: Float, petalPath: Path) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawRect(brush = BackdropBrushes.SakuraSky)

    drawScaledOrb(
        brush = BackdropBrushes.SakuraGlow,
        cx = w * (0.82f + 0.06f * sin(t * 0.4f)),
        cy = h * 0.25f,
        radius = w * 0.55f,
    )

    val pxScale = density
    SakuraPetals.forEach { p ->
        val progressY = ((p.yOffset + t * p.speed) % 1.16f) - 0.08f
        val y = h * progressY
        val x = w * p.xFrac + sin(t * 1.6f + p.yOffset * 6f) * p.swayAmp * pxScale
        val angle = t * p.rotSpeed + p.yOffset * 180f
        val r = p.sizeDp * pxScale

        rotate(degrees = angle, pivot = Offset(x, y)) {
            petalPath.reset()
            petalPath.moveTo(x, y - r)
            petalPath.cubicTo(
                x + r * 0.9f,
                y - r * 0.4f,
                x + r * 0.7f,
                y + r * 0.8f,
                x,
                y + r,
            )
            petalPath.cubicTo(
                x - r * 0.7f,
                y + r * 0.8f,
                x - r * 0.9f,
                y - r * 0.4f,
                x,
                y - r,
            )
            petalPath.close()
            drawPath(petalPath, color = p.color)
        }
    }
}

internal fun DrawScope.drawScaledOrb(
    brush: Brush,
    cx: Float,
    cy: Float,
    radius: Float,
) {
    val scaleFactor = (radius / 200f).coerceAtLeast(0.01f)
    withTransform({
        translate(left = cx, top = cy)
        scale(scaleX = scaleFactor, scaleY = scaleFactor, pivot = Offset.Zero)
    }) {
        drawCircle(
            brush = brush,
            radius = 200f,
            center = Offset.Zero,
        )
    }
}

private fun DrawScope.drawGoddessLuna(
    t: Float,
    ribbonPath: Path,
    sparklePath: Path,
    offsetX: Float,
    offsetY: Float,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    // Soft atmospheric vignette blending edges smoothly when portrait is repositioned
    drawRect(brush = BackdropBrushes.GoddessVignette)
    drawRect(brush = BackdropBrushes.GoddessBottomFade)

    val moonCx = (w * (0.72f + offsetX.coerceIn(-1f, 1f) * 0.24f)).coerceIn(w * 0.12f, w * 0.90f)
    val moonCy = (h * (0.34f + offsetY.coerceIn(-1f, 1f) * 0.22f + 0.025f * sin(t * 0.75f))).coerceIn(h * 0.14f, h * 0.82f)
    val moonRadius = (minOf(w, h) * 0.22f).coerceIn(16.dp.toPx(), 48.dp.toPx())

    // Breathing celestial aura halos
    drawScaledOrb(
        brush = BackdropBrushes.GoddessHaloViolet,
        cx = w * (0.24f + 0.10f * cos(t * 0.42f)),
        cy = h * (0.42f + 0.08f * sin(t * 0.55f)),
        radius = w * 0.50f,
    )
    drawScaledOrb(
        brush = BackdropBrushes.GoddessHaloGold,
        cx = moonCx,
        cy = moonCy,
        radius = moonRadius * (3.1f + 0.38f * sin(t * 1.15f)),
    )

    // Soft Moonbeam God-Rays radiating diagonally from the lunar halo
    val rayAlpha = 0.06f + 0.045f * ((sin(t * 0.9f) + 1f) * 0.5f)
    drawLine(
        color = Color(0xFFFDE68A).copy(alpha = rayAlpha),
        start = Offset(moonCx + moonRadius * 0.3f, moonCy - moonRadius * 0.8f),
        end = Offset(moonCx - w * 0.48f, h),
        strokeWidth = moonRadius * 0.85f,
    )
    drawLine(
        color = Color(0xFFC4B5FD).copy(alpha = rayAlpha * 0.85f),
        start = Offset(moonCx - moonRadius * 0.2f, moonCy - moonRadius * 0.5f),
        end = Offset(moonCx - w * 0.22f, h),
        strokeWidth = moonRadius * 0.55f,
    )

    // Dual silky moonbeam aurora veils at bottom
    ribbonPath.reset()
    val steps = 16
    ribbonPath.moveTo(0f, h)
    for (i in 0..steps) {
        val frac = i / steps.toFloat()
        val x = w * frac
        val wave = sin(frac * PI.toFloat() * 2.1f + t * 0.85f) * h * 0.08f +
            cos(frac * PI.toFloat() * 3.4f - t * 0.55f) * h * 0.04f
        ribbonPath.lineTo(x, h * 0.68f + wave)
    }
    ribbonPath.lineTo(w, h)
    ribbonPath.close()
    drawPath(path = ribbonPath, brush = BackdropBrushes.GoddessRibbon)

    ribbonPath.reset()
    ribbonPath.moveTo(0f, h)
    for (i in 0..steps) {
        val frac = i / steps.toFloat()
        val x = w * frac
        val wave = cos(frac * PI.toFloat() * 1.8f - t * 0.72f) * h * 0.06f +
            sin(frac * PI.toFloat() * 3.0f + t * 0.48f) * h * 0.03f
        ribbonPath.lineTo(x, h * 0.76f + wave)
    }
    ribbonPath.lineTo(w, h)
    ribbonPath.close()
    drawPath(path = ribbonPath, brush = BackdropBrushes.GoddessRibbonGold)

    // Delicate constellation starlight threads on the left sky
    val c1 = Offset(w * 0.10f, h * 0.24f)
    val c2 = Offset(w * 0.22f, h * 0.16f)
    val c3 = Offset(w * 0.32f, h * 0.30f)
    val c4 = Offset(w * 0.22f, h * 0.46f)
    val threadAlpha = 0.20f + 0.14f * ((sin(t * 1.3f) + 1f) * 0.5f)
    val threadColor = Color(0xFFFDE68A).copy(alpha = threadAlpha)
    val threadWidth = 0.85.dp.toPx()
    drawLine(threadColor, c1, c2, strokeWidth = threadWidth)
    drawLine(threadColor, c2, c3, strokeWidth = threadWidth)
    drawLine(threadColor, c3, c4, strokeWidth = threadWidth)
    drawLine(threadColor, c4, c1, strokeWidth = threadWidth)

    // Gentle shooting star streak gliding gracefully every ~5.5 seconds
    val cometCycle = (t % 5.5f) / 5.5f
    if (cometCycle < 0.26f) {
        val p = cometCycle / 0.26f
        val headX = w * (0.08f + p * 0.48f)
        val headY = h * (0.12f + p * 0.22f)
        val tailX = headX - w * 0.11f
        val tailY = headY - h * 0.05f
        val cometAlpha = sin(p * PI.toFloat()) * 0.78f
        drawLine(
            color = Color(0xFFFFF4CC).copy(alpha = cometAlpha * 0.55f),
            start = Offset(tailX, tailY),
            end = Offset(headX, headY),
            strokeWidth = 1.4.dp.toPx(),
        )
        drawCircle(
            color = Color(0xFFFFFBEB).copy(alpha = cometAlpha),
            radius = 2.0.dp.toPx(),
            center = Offset(headX, headY),
        )
    }

    // Dual Sacred Lunar Magic Rings + Orbiting Starlight Motes
    val orbitRx = moonRadius * 1.90f
    val orbitRy = moonRadius * 0.60f
    rotate(degrees = -16f, pivot = Offset(moonCx, moonCy)) {
        drawOval(
            color = Color(0x58FDE68A),
            topLeft = Offset(moonCx - orbitRx, moonCy - orbitRy),
            size = Size(orbitRx * 2f, orbitRy * 2f),
            style = Stroke(width = 1.0.dp.toPx()),
        )
        for (i in 0..3) {
            val angle = t * 1.1f + i * (PI.toFloat() * 0.5f)
            val mx = moonCx + cos(angle) * orbitRx
            val my = moonCy + sin(angle) * orbitRy
            val moteColor = if (i % 2 == 0) Color(0xFFFDE68A) else Color(0xFFE9D5FF)
            drawCircle(
                color = moteColor.copy(alpha = 0.42f),
                radius = 4.2.dp.toPx(),
                center = Offset(mx, my),
            )
            drawCircle(
                color = moteColor,
                radius = 1.8.dp.toPx(),
                center = Offset(mx, my),
            )
        }
    }

    val innerRx = moonRadius * 1.42f
    val innerRy = moonRadius * 0.44f
    rotate(degrees = 14f, pivot = Offset(moonCx, moonCy)) {
        drawOval(
            color = Color(0x36D8B4FE),
            topLeft = Offset(moonCx - innerRx, moonCy - innerRy),
            size = Size(innerRx * 2f, innerRy * 2f),
            style = Stroke(width = 0.75.dp.toPx()),
        )
        for (i in 0..1) {
            val angle = -t * 1.45f + i * PI.toFloat()
            val mx = moonCx + cos(angle) * innerRx
            val my = moonCy + sin(angle) * innerRy
            drawCircle(
                color = Color(0xFFFFF4CC).copy(alpha = 0.85f),
                radius = 1.5.dp.toPx(),
                center = Offset(mx, my),
            )
        }
    }

    // 12 Rising luminous stardust motes floating gracefully upward at 60fps
    val pxScale = density
    val outerGlowR = 3.4f * pxScale
    val innerCoreR = 1.4f * pxScale
    val goldColor = Color(0xFFFDE68A)
    val lilacColor = Color(0xFFD8B4FE)
    for (i in 0..11) {
        val seed = i / 12f
        val xFrac = (0.06f + seed * 0.88f + 0.035f * sin(t * 0.9f + i * 1.7f)).coerceIn(0.03f, 0.97f)
        val rawY = 1f - ((t * (0.075f + (i % 3) * 0.024f) + seed * 1.25f) % 1.15f)
        val alpha = (sin((rawY.coerceIn(0f, 1f)) * PI.toFloat()) * 0.78f).coerceIn(0f, 0.78f)
        val moteColor = if (i % 2 == 0) goldColor else lilacColor
        val center = Offset(w * xFrac, h * rawY)
        drawCircle(
            color = moteColor.copy(alpha = alpha * 0.36f),
            radius = outerGlowR,
            center = center,
        )
        drawCircle(
            color = moteColor.copy(alpha = alpha),
            radius = innerCoreR,
            center = center,
        )
    }

    // 4-point luminous starlight sparkles around the Moon Goddess & sky
    drawCelestialSparkle(sparklePath, w * 0.16f, h * 0.28f, 5.5f * pxScale, Color(0xFFFDE68A), t, 0.2f)
    drawCelestialSparkle(sparklePath, w * 0.38f, h * 0.20f, 4.4f * pxScale, Color(0xFFE9D5FF), t, 1.8f)
    drawCelestialSparkle(sparklePath, w * 0.88f, h * 0.22f, 5.2f * pxScale, Color(0xFFFDE68A), t, 3.1f)
    drawCelestialSparkle(sparklePath, w * 0.84f, h * 0.64f, 4.0f * pxScale, Color(0xFFFFF4CC), t, 4.4f)
    drawCelestialSparkle(sparklePath, moonCx - moonRadius * 1.2f, moonCy - moonRadius * 0.6f, 4.5f * pxScale, Color(0xFFFDE68A), t, 2.5f)
    drawCelestialSparkle(sparklePath, w * 0.28f, h * 0.72f, 3.6f * pxScale, Color(0xFFD8B4FE), t, 5.1f)

    drawStars(t, alphaScale = 0.88f, tint = Color(0xFFFFF4CC))
}

private fun DrawScope.drawCelestialSparkle(
    path: Path,
    cx: Float,
    cy: Float,
    baseSize: Float,
    color: Color,
    t: Float,
    phase: Float,
) {
    val pulse = 0.45f + 0.55f * ((sin(t * 2.1f + phase) + 1f) * 0.5f)
    val r = baseSize * (0.7f + 0.45f * pulse)
    val inner = r * 0.22f
    path.reset()
    path.moveTo(cx, cy - r)
    path.lineTo(cx + inner, cy - inner)
    path.lineTo(cx + r, cy)
    path.lineTo(cx + inner, cy + inner)
    path.lineTo(cx, cy + r)
    path.lineTo(cx - inner, cy + inner)
    path.lineTo(cx - r, cy)
    path.lineTo(cx - inner, cy - inner)
    path.close()
    drawPath(path = path, color = color.copy(alpha = (0.85f * pulse).coerceIn(0f, 1f)))
}

internal fun DrawScope.drawStars(t: Float, alphaScale: Float, tint: Color) {
    val w = size.width
    val h = size.height
    val pxScale = density
    StarSeeds.forEach { star ->
        val twinkle = (0.35f + 0.65f * ((sin(t * star.speed + star.phase) + 1f) * 0.5f)) * alphaScale
        drawCircle(
            color = tint.copy(alpha = twinkle),
            radius = star.radiusDp * pxScale,
            center = Offset(w * star.xFrac, h * star.yFrac),
        )
    }
}

fun DrawScope.drawRoundedKeyGlow(
    center: Offset,
    radius: Float,
    color: Color,
    alpha: Float,
) {
    if (alpha <= 0.01f) return
    drawCircle(
        color = color.copy(alpha = (alpha * 0.28f).coerceIn(0f, 1f)),
        radius = radius,
        center = center,
    )
    drawCircle(
        color = color.copy(alpha = (alpha * 0.52f).coerceIn(0f, 1f)),
        radius = radius * 0.62f,
        center = center,
    )
}

fun Size.toCenter(): Offset = Offset(width / 2f, height / 2f)
