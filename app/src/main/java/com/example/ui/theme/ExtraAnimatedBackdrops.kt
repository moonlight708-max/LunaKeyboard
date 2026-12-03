package com.example.ui.theme

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.data.KeyTapEffect
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private object ExtraBackdropBrushes {
    val CyberSky = Brush.verticalGradient(
        colors = listOf(Color(0xFF050414), Color(0xFF0D0A2B), Color(0xFF07051A))
    )
    val CyberCyanOrb = Brush.radialGradient(
        colors = listOf(Color(0x5522D3EE), Color(0x1E06B6D4), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )
    val CyberPinkOrb = Brush.radialGradient(
        colors = listOf(Color(0x55F472B6), Color(0x1EEC4899), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )

    val GoldenSky = Brush.verticalGradient(
        colors = listOf(Color(0xFF090710), Color(0xFF151024), Color(0xFF0A0812))
    )
    val GoldenSunOrb = Brush.radialGradient(
        colors = listOf(Color(0x75FBBF24), Color(0x2CF59E0B), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )
    val GoldenVioletOrb = Brush.radialGradient(
        colors = listOf(Color(0x458B5CF6), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )

    val CrimsonSky = Brush.verticalGradient(
        colors = listOf(Color(0xFF12060B), Color(0xFF240B16), Color(0xFF14070D))
    )
    val CrimsonSilk1 = Brush.verticalGradient(
        colors = listOf(Color(0x52FB7185), Color(0x22E11D48), Color.Transparent)
    )
    val CrimsonSilk2 = Brush.verticalGradient(
        colors = listOf(Color(0x42F43F5E), Color(0x18BE123C), Color.Transparent)
    )

    val EmeraldSky = Brush.verticalGradient(
        colors = listOf(Color(0xFF04100C), Color(0xFF092219), Color(0xFF05140F))
    )
    val EmeraldMist1 = Brush.verticalGradient(
        colors = listOf(Color(0x5234D399), Color(0x2010B981), Color.Transparent)
    )
    val EmeraldMist2 = Brush.verticalGradient(
        colors = listOf(Color(0x406EE7B7), Color(0x16059669), Color.Transparent)
    )

    // v2.0.0 New Animated Theme Brushes
    val StarlightSky = Brush.verticalGradient(
        colors = listOf(Color(0xFF050817), Color(0xFF0D1433), Color(0xFF080C21))
    )
    val StarlightCyanOrb = Brush.radialGradient(
        colors = listOf(Color(0x6638BDF8), Color(0x227DD3FC), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )
    val StarlightVioletOrb = Brush.radialGradient(
        colors = listOf(Color(0x5EC084FC), Color(0x20818CF8), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )
    val StarlightRibbon = Brush.verticalGradient(
        colors = listOf(Color(0x487DD3FC), Color(0x28A78BFA), Color.Transparent)
    )

    val FrostSky = Brush.verticalGradient(
        colors = listOf(Color(0xFF040F1A), Color(0xFF0A2136), Color(0xFF051320))
    )
    val FrostIceOrb = Brush.radialGradient(
        colors = listOf(Color(0x6267E8F9), Color(0x2222D3EE), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )
    val FrostSilk = Brush.verticalGradient(
        colors = listOf(Color(0x4AA5F3FC), Color(0x1E38BDF8), Color.Transparent)
    )

    val SunsetSky = Brush.verticalGradient(
        colors = listOf(Color(0xFF150821), Color(0xFF2B1038), Color(0xFF1A0921))
    )
    val SunsetSunOrb = Brush.radialGradient(
        colors = listOf(Color(0x88FB923C), Color(0x3CF43F5E), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )
    val SunsetMagentaOrb = Brush.radialGradient(
        colors = listOf(Color(0x52EC4899), Color(0x18A855F7), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )

    val GalaxySky = Brush.verticalGradient(
        colors = listOf(Color(0xFF040312), Color(0xFF110C30), Color(0xFF060417))
    )
    val GalaxyCoreOrb = Brush.radialGradient(
        colors = listOf(Color(0x70A78BFA), Color(0x3038BDF8), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )
    val GalaxyCyanOrb = Brush.radialGradient(
        colors = listOf(Color(0x4D38BDF8), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )

    val ChristmasSky = Brush.verticalGradient(
        colors = listOf(Color(0xFF040917), Color(0xFF0A1D36), Color(0xFF071528))
    )
    val ChristmasGoldOrb = Brush.radialGradient(
        colors = listOf(Color(0x78FFD875), Color(0x2EF59E0B), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )
    val ChristmasCrimsonOrb = Brush.radialGradient(
        colors = listOf(Color(0x4AE11D48), Color(0x18BE123C), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )
    val ChristmasMoonOrb = Brush.radialGradient(
        colors = listOf(Color(0x667CE8FF), Color(0x2238BDF8), Color.Transparent),
        center = Offset.Zero,
        radius = 200f,
    )
    val ChristmasPineAurora = Brush.verticalGradient(
        colors = listOf(Color(0x482DD4BF), Color(0x220EA5E9), Color.Transparent)
    )
    val ChristmasBackHill = Brush.verticalGradient(
        colors = listOf(Color(0x2E93C5FD), Color(0x140E2A47), Color(0x0A050C1A))
    )
    val ChristmasSnowHill = Brush.verticalGradient(
        colors = listOf(Color(0x4EE0F2FE), Color(0x26BAE6FD), Color(0x0D071320))
    )
}

internal fun DrawScope.drawStarlightPrism(t: Float, path1: Path, path2: Path) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawRect(brush = ExtraBackdropBrushes.StarlightSky)

    drawScaledOrb(
        brush = ExtraBackdropBrushes.StarlightCyanOrb,
        cx = w * (0.24f + 0.14f * cos(t * 0.45f)),
        cy = h * (0.30f + 0.10f * sin(t * 0.55f)),
        radius = w * 0.52f,
    )
    drawScaledOrb(
        brush = ExtraBackdropBrushes.StarlightVioletOrb,
        cx = w * (0.76f + 0.14f * sin(t * 0.40f)),
        cy = h * (0.64f + 0.10f * cos(t * 0.50f)),
        radius = w * 0.50f,
    )

    // Flowing prism glass ribbon
    val steps = 16
    path1.reset()
    path1.moveTo(0f, h)
    for (i in 0..steps) {
        val frac = i / steps.toFloat()
        val y = h * 0.48f +
            sin(frac * PI.toFloat() * 2.1f + t * 0.85f) * h * 0.12f +
            cos(frac * PI.toFloat() * 3.1f - t * 0.55f) * h * 0.05f
        path1.lineTo(w * frac, y)
    }
    path1.lineTo(w, h)
    path1.close()
    drawPath(path = path1, brush = ExtraBackdropBrushes.StarlightRibbon)

    // Crisp diagonal prism refractions
    val rayOffset = ((t * 0.18f) % 1f)
    val rayX = w * (-0.2f + rayOffset * 1.4f)
    drawLine(
        color = Color(0x187DD3FC),
        start = Offset(rayX, 0f),
        end = Offset(rayX - w * 0.25f, h),
        strokeWidth = 28.dp.toPx(),
    )
    drawLine(
        color = Color(0x14C084FC),
        start = Offset(rayX + w * 0.18f, 0f),
        end = Offset(rayX - w * 0.07f, h),
        strokeWidth = 16.dp.toPx(),
    )

    // Luminous prism diamonds
    path2.reset()
    val px = density
    for (i in 0..4) {
        val seed = i / 5f
        val cx = w * ((0.12f + i * 0.20f + 0.03f * sin(t * 0.7f + i)) % 1f)
        val cy = h * ((0.20f + ((t * 0.05f + seed * 1.1f) % 0.75f)))
        val r = (3.4f + (i % 2) * 1.4f) * px
        val alpha = 0.35f + 0.45f * ((sin(t * 2.1f + i * 1.3f) + 1f) * 0.5f)
        path2.reset()
        path2.moveTo(cx, cy - r)
        path2.lineTo(cx + r * 0.45f, cy)
        path2.lineTo(cx, cy + r)
        path2.lineTo(cx - r * 0.45f, cy)
        path2.close()
        drawPath(path2, color = Color(0xFFE0F2FE).copy(alpha = alpha))
    }

    drawStars(t, alphaScale = 0.85f, tint = Color(0xFFBAE6FD))
}

internal fun DrawScope.drawFrostGlacier(t: Float, path1: Path, path2: Path) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawRect(brush = ExtraBackdropBrushes.FrostSky)

    drawScaledOrb(
        brush = ExtraBackdropBrushes.FrostIceOrb,
        cx = w * (0.72f + 0.10f * sin(t * 0.38f)),
        cy = h * 0.28f,
        radius = w * 0.50f,
    )

    val steps = 16
    path1.reset()
    path1.moveTo(0f, h)
    for (i in 0..steps) {
        val frac = i / steps.toFloat()
        val y = h * 0.42f +
            cos(frac * PI.toFloat() * 2.2f - t * 0.90f) * h * 0.10f +
            sin(frac * PI.toFloat() * 3.4f + t * 0.5f) * h * 0.04f
        path1.lineTo(w * frac, y)
    }
    path1.lineTo(w, h)
    path1.close()
    drawPath(path1, brush = ExtraBackdropBrushes.FrostSilk)

    // Geometric floating ice shards (clean hexagonal/diamond outlines)
    val px = density
    for (i in 0..5) {
        val cx = w * (0.10f + i * 0.16f)
        val cy = h * (0.24f + 0.42f * ((sin(t * 0.45f + i * 1.4f) + 1f) * 0.5f))
        val r = (7f + (i % 3) * 3f) * px
        val rot = t * (12f + i * 4f)
        val alpha = 0.22f + 0.20f * ((cos(t * 1.3f + i) + 1f) * 0.5f)
        rotate(degrees = rot, pivot = Offset(cx, cy)) {
            path2.reset()
            path2.moveTo(cx, cy - r)
            path2.lineTo(cx + r * 0.78f, cy)
            path2.lineTo(cx, cy + r)
            path2.lineTo(cx - r * 0.78f, cy)
            path2.close()
            drawPath(
                path = path2,
                color = Color(0xFFA5F3FC).copy(alpha = alpha),
                style = Stroke(width = 1.1.dp.toPx()),
            )
        }
    }

    drawStars(t, alphaScale = 0.72f, tint = Color(0xFFCFFAFE))
}

internal fun DrawScope.drawSunsetVapor(t: Float) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawRect(brush = ExtraBackdropBrushes.SunsetSky)

    val sunCx = w * 0.50f
    val sunCy = h * (0.36f + 0.03f * sin(t * 0.55f))
    val sunR = minOf(w, h) * 0.24f

    drawScaledOrb(
        brush = ExtraBackdropBrushes.SunsetMagentaOrb,
        cx = w * (0.22f + 0.12f * cos(t * 0.45f)),
        cy = h * 0.65f,
        radius = w * 0.48f,
    )
    drawScaledOrb(
        brush = ExtraBackdropBrushes.SunsetSunOrb,
        cx = sunCx,
        cy = sunCy,
        radius = sunR * 2.5f,
    )

    // Glowing retro sun disc
    drawCircle(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFDE047), Color(0xFFF97316), Color(0xFFEC4899)),
            startY = sunCy - sunR,
            endY = sunCy + sunR,
        ),
        radius = sunR,
        center = Offset(sunCx, sunCy),
        alpha = 0.75f,
    )

    // Perspective horizon grid below center
    val horizonY = h * 0.56f
    val lineColor = Color(0x36F472B6)
    val strokeW = 0.9.dp.toPx()
    for (i in 0..4) {
        val scroll = ((i / 5f + t * 0.14f) % 1f)
        val y = horizonY + (h - horizonY) * (scroll * scroll)
        drawLine(lineColor, Offset(0f, y), Offset(w, y), strokeWidth = strokeW)
    }

    drawStars(t, alphaScale = 0.65f, tint = Color(0xFFFDBA74))
}

internal fun DrawScope.drawMidnightGalaxy(t: Float) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawRect(brush = ExtraBackdropBrushes.GalaxySky)

    val cx = w * (0.52f + 0.08f * sin(t * 0.35f))
    val cy = h * (0.46f + 0.06f * cos(t * 0.42f))
    val ringR = minOf(w, h) * 0.34f

    drawScaledOrb(
        brush = ExtraBackdropBrushes.GalaxyCoreOrb,
        cx = cx,
        cy = cy,
        radius = w * 0.48f,
    )
    drawScaledOrb(
        brush = ExtraBackdropBrushes.GalaxyCyanOrb,
        cx = w * 0.18f,
        cy = h * 0.26f,
        radius = w * 0.38f,
    )

    // Tilted galactic rings & orbiting stardust
    rotate(degrees = -18f + 4f * sin(t * 0.3f), pivot = Offset(cx, cy)) {
        drawOval(
            color = Color(0x45A78BFA),
            topLeft = Offset(cx - ringR * 1.45f, cy - ringR * 0.42f),
            size = Size(ringR * 2.9f, ringR * 0.84f),
            style = Stroke(width = 1.2.dp.toPx()),
        )
        drawOval(
            color = Color(0x3038BDF8),
            topLeft = Offset(cx - ringR * 1.05f, cy - ringR * 0.28f),
            size = Size(ringR * 2.1f, ringR * 0.56f),
            style = Stroke(width = 0.9.dp.toPx()),
        )
        for (i in 0..4) {
            val angle = t * 0.85f + i * (2f * PI.toFloat() / 5f)
            val mx = cx + cos(angle) * ringR * 1.45f
            val my = cy + sin(angle) * ringR * 0.42f
            drawCircle(
                color = if (i % 2 == 0) Color(0xFF38BDF8) else Color(0xFFDDD6FE),
                radius = 1.8.dp.toPx(),
                center = Offset(mx, my),
            )
        }
    }

    drawStars(t, alphaScale = 0.95f, tint = Color(0xFFE9D5FF))
}

internal fun DrawScope.drawCyberNeon(t: Float) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawRect(brush = ExtraBackdropBrushes.CyberSky)

    drawScaledOrb(
        brush = ExtraBackdropBrushes.CyberCyanOrb,
        cx = w * (0.24f + 0.14f * sin(t * 0.65f)),
        cy = h * 0.34f,
        radius = w * 0.48f,
    )
    drawScaledOrb(
        brush = ExtraBackdropBrushes.CyberPinkOrb,
        cx = w * (0.78f + 0.14f * cos(t * 0.55f)),
        cy = h * 0.68f,
        radius = w * 0.46f,
    )

    val gridColor = Color(0x2422D3EE)
    val strokePx = 0.85.dp.toPx()
    val horizonY = h * 0.32f
    for (i in 0..4) {
        val frac = i / 4f
        val y = horizonY + (h - horizonY) * (frac * frac)
        drawLine(
            color = gridColor,
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = strokePx,
        )
    }

    val scroll = (t * 0.25f) % 1f
    val beamX = w * scroll
    drawLine(
        color = Color(0x2EF472B6),
        start = Offset(beamX, 0f),
        end = Offset(beamX, h),
        strokeWidth = 2.dp.toPx(),
    )

    drawStars(t, alphaScale = 0.72f, tint = Color(0xFFA5F3FC))
}

internal fun DrawScope.drawGoldenEclipse(t: Float) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawRect(brush = ExtraBackdropBrushes.GoldenSky)

    val cx = w * (0.72f + 0.05f * sin(t * 0.35f))
    val cy = h * (0.36f + 0.04f * cos(t * 0.45f))
    val moonR = minOf(w, h) * 0.20f

    drawScaledOrb(
        brush = ExtraBackdropBrushes.GoldenVioletOrb,
        cx = w * 0.22f,
        cy = h * 0.64f,
        radius = w * 0.46f,
    )
    drawScaledOrb(
        brush = ExtraBackdropBrushes.GoldenSunOrb,
        cx = cx,
        cy = cy,
        radius = moonR * (3.0f + 0.28f * sin(t * 1.1f)),
    )

    rotate(degrees = -14f, pivot = Offset(cx, cy)) {
        drawOval(
            color = Color(0x52FBBF24),
            topLeft = Offset(cx - moonR * 1.9f, cy - moonR * 0.55f),
            size = Size(moonR * 3.8f, moonR * 1.1f),
            style = Stroke(width = 1.dp.toPx()),
        )
        for (i in 0..2) {
            val angle = t * 0.95f + i * (2f * PI.toFloat() / 3f)
            val mx = cx + cos(angle) * moonR * 1.9f
            val my = cy + sin(angle) * moonR * 0.55f
            drawCircle(
                color = Color(0xFFFDE68A),
                radius = 1.8.dp.toPx(),
                center = Offset(mx, my),
            )
        }
    }

    drawCircle(
        color = Color(0xFF0A0812),
        radius = moonR * 0.86f,
        center = Offset(cx, cy),
    )
    drawCircle(
        color = Color(0x88FDE68A),
        radius = moonR * 0.88f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.4.dp.toPx()),
    )

    drawStars(t, alphaScale = 0.78f, tint = Color(0xFFFEF3C7))
}

internal fun DrawScope.drawCrimsonVelvet(t: Float, path1: Path, path2: Path) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawRect(brush = ExtraBackdropBrushes.CrimsonSky)

    val steps = 16
    path1.reset()
    path1.moveTo(0f, h)
    for (i in 0..steps) {
        val frac = i / steps.toFloat()
        val y = h * 0.40f +
            sin(frac * PI.toFloat() * 2.0f + t * 0.85f) * h * 0.13f +
            cos(frac * PI.toFloat() * 3.2f - t * 0.6f) * h * 0.05f
        path1.lineTo(w * frac, y)
    }
    path1.lineTo(w, h)
    path1.close()
    drawPath(path1, brush = ExtraBackdropBrushes.CrimsonSilk1)

    path2.reset()
    path2.moveTo(0f, h)
    for (i in 0..steps) {
        val frac = i / steps.toFloat()
        val y = h * 0.64f +
            cos(frac * PI.toFloat() * 2.4f - t * 1.05f) * h * 0.11f
        path2.lineTo(w * frac, y)
    }
    path2.lineTo(w, h)
    path2.close()
    drawPath(path2, brush = ExtraBackdropBrushes.CrimsonSilk2)

    drawStars(t, alphaScale = 0.72f, tint = Color(0xFFFECDD3))
}

internal fun DrawScope.drawEmeraldMist(t: Float, path1: Path, path2: Path) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawRect(brush = ExtraBackdropBrushes.EmeraldSky)

    val steps = 16
    path1.reset()
    path1.moveTo(0f, h)
    for (i in 0..steps) {
        val frac = i / steps.toFloat()
        val y = h * 0.36f +
            sin(frac * PI.toFloat() * 2.3f - t * 0.9f) * h * 0.14f +
            cos(frac * PI.toFloat() * 1.4f + t * 0.55f) * h * 0.06f
        path1.lineTo(w * frac, y)
    }
    path1.lineTo(w, h)
    path1.close()
    drawPath(path1, brush = ExtraBackdropBrushes.EmeraldMist1)

    path2.reset()
    path2.moveTo(0f, h)
    for (i in 0..steps) {
        val frac = i / steps.toFloat()
        val y = h * 0.60f +
            cos(frac * PI.toFloat() * 2.8f + t * 1.15f) * h * 0.10f
        path2.lineTo(w * frac, y)
    }
    path2.lineTo(w, h)
    path2.close()
    drawPath(path2, brush = ExtraBackdropBrushes.EmeraldMist2)

    val fireflyRadius = 2.0f * density
    val fireflyColor = Color(0xFF6EE7B7)
    for (i in 0..7) {
        val phase = i * 0.85f
        val x = w * ((0.10f + i * 0.11f + 0.04f * sin(t * 0.8f + phase)).coerceIn(0.05f, 0.95f))
        val y = h * ((0.22f + ((i * 0.17f - t * 0.06f) % 0.7f + 0.7f) % 0.7f))
        val alpha = 0.35f + 0.45f * ((sin(t * 2.0f + phase) + 1f) * 0.5f)
        drawCircle(
            color = fireflyColor.copy(alpha = alpha),
            radius = fireflyRadius,
            center = Offset(x, y),
        )
    }
}

fun DrawScope.drawKeyTapVisualEffect(
    effect: KeyTapEffect,
    progress: Float,
    cornerRadiusPx: Float,
    primaryGlow: Color,
    secondaryGlow: Color,
) {
    val p = progress.coerceIn(0f, 1f)
    if (p <= 0.01f) return
    val center = size.toCenter()

    when (effect) {
        KeyTapEffect.GLOW_PULSE -> {
            drawRoundedKeyGlow(
                center = center,
                radius = size.maxDimension * 0.74f,
                color = primaryGlow,
                alpha = 0.46f * p,
            )
        }
        KeyTapEffect.RIPPLE_RING -> {
            val inv = 1f - (1f - p) * 0.55f
            val ringRadius = size.minDimension * (0.28f + 0.52f * inv)
            drawCircle(
                color = primaryGlow.copy(alpha = (0.72f * p).coerceIn(0f, 1f)),
                radius = ringRadius,
                center = center,
                style = Stroke(width = (2.2f * density).coerceAtLeast(1.5f)),
            )
            drawCircle(
                color = secondaryGlow.copy(alpha = (0.30f * p).coerceIn(0f, 1f)),
                radius = ringRadius * 0.68f,
                center = center,
            )
        }
        KeyTapEffect.SPARK_BURST -> {
            drawRoundedKeyGlow(
                center = center,
                radius = size.maxDimension * 0.52f,
                color = primaryGlow,
                alpha = 0.28f * p,
            )
            val dist = size.minDimension * (0.18f + 0.34f * p)
            val dotR = (2.0f * density).coerceAtLeast(1.5f)
            for (i in 0..5) {
                val angle = i * (PI.toFloat() / 3f) + 0.26f
                val sx = center.x + cos(angle) * dist
                val sy = center.y + sin(angle) * dist
                val sparkColor = if (i % 2 == 0) primaryGlow else secondaryGlow
                drawCircle(
                    color = sparkColor.copy(alpha = (0.85f * p).coerceIn(0f, 1f)),
                    radius = dotR,
                    center = Offset(sx, sy),
                )
            }
        }
        KeyTapEffect.NEON_BORDER -> {
            drawRoundRect(
                color = primaryGlow.copy(alpha = (0.88f * p).coerceIn(0f, 1f)),
                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                style = Stroke(width = (2.1f * density).coerceAtLeast(2f)),
            )
            drawRoundRect(
                color = secondaryGlow.copy(alpha = (0.20f * p).coerceIn(0f, 1f)),
                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
            )
        }
        KeyTapEffect.SUBTLE_PRESS -> Unit
        KeyTapEffect.SNOW_SPARKLE -> {
            drawRoundedKeyGlow(
                center = center,
                radius = size.maxDimension * 0.78f,
                color = primaryGlow,
                alpha = 0.50f * p,
            )
            val inv = 1f - (1f - p) * 0.45f
            drawCircle(
                color = secondaryGlow.copy(alpha = (0.48f * p).coerceIn(0f, 1f)),
                radius = size.minDimension * (0.28f + 0.46f * inv),
                center = center,
                style = Stroke(width = (1.5f * density).coerceAtLeast(1.2f)),
            )
            val dist = size.minDimension * (0.18f + 0.40f * p)
            val flakeRadius = (3.1f * density).coerceAtLeast(2.4f)
            for (i in 0..5) {
                val angle = i * (PI.toFloat() / 3f) + 0.28f
                val sx = center.x + cos(angle) * dist
                val sy = center.y + sin(angle) * dist
                val tint = if (i % 2 == 0) Color(0xFFFFD875) else Color(0xFFE0F2FE)
                drawSnowflakeGlyph(
                    cx = sx,
                    cy = sy,
                    radius = flakeRadius * (0.72f + 0.40f * p),
                    color = tint.copy(alpha = (0.95f * p).coerceIn(0f, 1f)),
                    strokeWidth = (1.05f * density).coerceAtLeast(1f),
                    branched = true,
                )
            }
            val sparkDist = dist * 0.62f
            val sparkR = (1.5f * density).coerceAtLeast(1.2f)
            for (i in 0..5) {
                val angle = i * (PI.toFloat() / 3f) + 0.80f
                drawCircle(
                    color = Color(0xFFFFF4CC).copy(alpha = (0.85f * p).coerceIn(0f, 1f)),
                    radius = sparkR,
                    center = Offset(center.x + cos(angle) * sparkDist, center.y + sin(angle) * sparkDist),
                )
            }
        }
    }
}

internal fun DrawScope.drawChristmasEve(t: Float, path1: Path, path2: Path) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    drawRect(brush = ExtraBackdropBrushes.ChristmasSky)

    // Layered celestial & holiday warmth auras
    drawScaledOrb(
        brush = ExtraBackdropBrushes.ChristmasMoonOrb,
        cx = w * (0.18f + 0.05f * cos(t * 0.35f)),
        cy = h * 0.24f,
        radius = w * 0.46f,
    )
    drawScaledOrb(
        brush = ExtraBackdropBrushes.ChristmasGoldOrb,
        cx = w * (0.82f + 0.04f * sin(t * 0.40f)),
        cy = h * 0.22f,
        radius = w * 0.44f,
    )
    drawScaledOrb(
        brush = ExtraBackdropBrushes.ChristmasCrimsonOrb,
        cx = w * (0.50f + 0.14f * sin(t * 0.28f)),
        cy = h * 0.78f,
        radius = w * 0.52f,
    )

    // Winter frosted full moon glow on top-left
    val moonCx = w * 0.16f
    val moonCy = h * 0.22f
    val moonR = (minOf(w, h) * 0.095f).coerceIn(10.dp.toPx(), 26.dp.toPx())
    drawCircle(
        color = Color(0x28BAE6FD),
        radius = moonR * (1.85f + 0.14f * sin(t * 1.1f)),
        center = Offset(moonCx, moonCy),
    )
    drawCircle(
        color = Color(0xDDF0F9FF),
        radius = moonR,
        center = Offset(moonCx, moonCy),
    )

    // Silky northern teal-frost aurora ribbon
    val steps = 18
    path1.reset()
    path1.moveTo(0f, h)
    for (i in 0..steps) {
        val frac = i / steps.toFloat()
        val y = h * 0.36f +
            sin(frac * PI.toFloat() * 2.1f + t * 0.85f) * h * 0.10f +
            cos(frac * PI.toFloat() * 3.3f - t * 0.52f) * h * 0.045f
        path1.lineTo(w * frac, y)
    }
    path1.lineTo(w, h)
    path1.close()
    drawPath(path1, brush = ExtraBackdropBrushes.ChristmasPineAurora)

    // Distant snowy ridge
    path2.reset()
    path2.moveTo(0f, h)
    for (i in 0..steps) {
        val frac = i / steps.toFloat()
        val y = h * 0.68f + sin(frac * PI.toFloat() * 2.3f - 0.3f) * h * 0.06f
        path2.lineTo(w * frac, y)
    }
    path2.lineTo(w, h)
    path2.close()
    drawPath(path2, brush = ExtraBackdropBrushes.ChristmasBackHill)

    // Foreground rolling snow drift
    path2.reset()
    path2.moveTo(0f, h)
    for (i in 0..steps) {
        val frac = i / steps.toFloat()
        val y = h * 0.80f + sin(frac * PI.toFloat() * 1.6f + 0.5f) * h * 0.07f
        path2.lineTo(w * frac, y)
    }
    path2.lineTo(w, h)
    path2.close()
    drawPath(path2, brush = ExtraBackdropBrushes.ChristmasSnowHill)

    // Draped holiday garland string along the upper canopy
    val px = density
    path1.reset()
    path1.moveTo(0f, h * 0.04f)
    for (i in 1..steps) {
        val frac = i / steps.toFloat()
        val dip = sin(frac * PI.toFloat() * 2f) * h * 0.055f
        path1.lineTo(w * frac, h * 0.04f + kotlin.math.abs(dip))
    }
    drawPath(
        path = path1,
        color = Color(0x4DFFDE7D),
        style = Stroke(width = 1.0f * px),
    )

    val garlandColors = listOf(
        Color(0xFFFFD875),
        Color(0xFFFB7185),
        Color(0xFF7CE8FF),
        Color(0xFF34D399),
    )
    for (i in 1..9) {
        val frac = i / 10f
        val gx = w * frac
        val gy = h * 0.04f + kotlin.math.abs(sin(frac * PI.toFloat() * 2f) * h * 0.055f)
        val twinkle = 0.42f + 0.55f * ((sin(t * 2.6f + i * 1.15f) + 1f) * 0.5f)
        val bulbColor = garlandColors[i % garlandColors.size]
        drawCircle(
            color = bulbColor.copy(alpha = twinkle * 0.28f),
            radius = 5.4f * px,
            center = Offset(gx, gy),
        )
        drawCircle(
            color = bulbColor.copy(alpha = twinkle),
            radius = 2.0f * px,
            center = Offset(gx, gy),
        )
    }

    // Layered snow-tipped alpine pine silhouettes with tiny warm tree ornaments
    val leftTreeX = w * 0.085f
    val rightTreeX = w * 0.91f
    drawWinterPineSilhouette(path1, cx = leftTreeX, baseY = h * 0.90f, width = minOf(w, h) * 0.16f, height = h * 0.34f)
    drawWinterPineSilhouette(path1, cx = w * 0.165f, baseY = h * 0.92f, width = minOf(w, h) * 0.11f, height = h * 0.22f)
    drawWinterPineSilhouette(path1, cx = rightTreeX, baseY = h * 0.91f, width = minOf(w, h) * 0.18f, height = h * 0.36f)
    drawWinterPineSilhouette(path1, cx = w * 0.825f, baseY = h * 0.93f, width = minOf(w, h) * 0.12f, height = h * 0.24f)

    // Subtle warm tree ornament sparkles on corner pines
    for (i in 0..3) {
        val ox = if (i < 2) leftTreeX + (i - 0.5f) * minOf(w, h) * 0.05f else rightTreeX + (i - 2.5f) * minOf(w, h) * 0.055f
        val oy = h * (0.76f + (i % 2) * 0.07f)
        val bulbColor = garlandColors[i]
        val glow = 0.38f + 0.52f * ((sin(t * 2.3f + i * 1.7f) + 1f) * 0.5f)
        drawCircle(color = bulbColor.copy(alpha = glow * 0.35f), radius = 3.8f * px, center = Offset(ox, oy))
        drawCircle(color = bulbColor.copy(alpha = glow), radius = 1.4f * px, center = Offset(ox, oy))
    }

    // Radiant 8-point North Star on top-right
    val starCx = w * 0.82f
    val starCy = h * 0.22f
    val starPulse = 0.76f + 0.24f * ((sin(t * 2.2f) + 1f) * 0.5f)
    val starR = (9.5f * px) * starPulse
    drawCircle(
        color = Color(0x36FFD875),
        radius = starR * 1.6f,
        center = Offset(starCx, starCy),
    )
    path1.reset()
    val inner = starR * 0.22f
    path1.moveTo(starCx, starCy - starR)
    path1.lineTo(starCx + inner, starCy - inner)
    path1.lineTo(starCx + starR, starCy)
    path1.lineTo(starCx + inner, starCy + inner)
    path1.lineTo(starCx, starCy + starR)
    path1.lineTo(starCx - inner, starCy + inner)
    path1.lineTo(starCx - starR, starCy)
    path1.lineTo(starCx - inner, starCy - inner)
    path1.close()
    drawPath(path1, color = Color(0xFFFFF4CC).copy(alpha = 0.94f))
    val diagR = starR * 0.58f
    drawLine(
        color = Color(0x99FFD875),
        start = Offset(starCx - diagR * 0.7f, starCy - diagR * 0.7f),
        end = Offset(starCx + diagR * 0.7f, starCy + diagR * 0.7f),
        strokeWidth = 1.0f * px,
    )
    drawLine(
        color = Color(0x99FFD875),
        start = Offset(starCx + diagR * 0.7f, starCy - diagR * 0.7f),
        end = Offset(starCx - diagR * 0.7f, starCy + diagR * 0.7f),
        strokeWidth = 1.0f * px,
    )

    drawStars(t, alphaScale = 0.82f, tint = Color(0xFFE0F2FE))
    drawWinterSnowfall(t, count = 28, crystalCount = 9, alphaScale = 1.0f)
}

private fun DrawScope.drawWinterPineSilhouette(
    path: Path,
    cx: Float,
    baseY: Float,
    width: Float,
    height: Float,
) {
    val color = Color(0x88072622)
    val snowTip = Color(0x52E0F2FE)
    for (tier in 0..2) {
        val tierTop = baseY - height * (0.45f + tier * 0.27f)
        val tierBottom = baseY - height * (tier * 0.25f)
        val halfW = width * (0.58f - tier * 0.13f)
        path.reset()
        path.moveTo(cx, tierTop)
        path.lineTo(cx + halfW, tierBottom)
        path.lineTo(cx - halfW, tierBottom)
        path.close()
        drawPath(path, color = color)
        drawLine(
            color = snowTip,
            start = Offset(cx, tierTop),
            end = Offset(cx + halfW * 0.65f, tierTop + (tierBottom - tierTop) * 0.45f),
            strokeWidth = 1.25.dp.toPx(),
        )
    }
}

internal fun DrawScope.drawWinterSnowfall(
    t: Float,
    count: Int = 24,
    crystalCount: Int = 8,
    alphaScale: Float = 1.0f,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return
    val px = density

    for (i in 0 until count) {
        val seed = (i + 0.37f) / count.toFloat()
        val speed = 0.065f + (i % 5) * 0.022f
        val yFrac = ((seed * 1.73f + t * speed) % 1.14f) - 0.07f
        val xDrift = 0.036f * sin(t * (0.85f + (i % 3) * 0.24f) + i * 1.85f)
        val xFrac = ((seed * 1.27f + 0.07f * (i % 4) + xDrift) % 1f + 1f) % 1f
        val cx = w * xFrac
        val cy = h * yFrac
        val edgeFade = when {
            yFrac < 0.05f -> (yFrac + 0.07f) / 0.12f
            yFrac > 0.88f -> (1.07f - yFrac) / 0.19f
            else -> 1f
        }.coerceIn(0f, 1f)
        val baseAlpha = (0.40f + (i % 3) * 0.20f) * edgeFade * alphaScale
        if (i < crystalCount) {
            val r = (4.6f + (i % 3) * 1.5f) * px
            rotate(degrees = t * (14f + i * 4.5f), pivot = Offset(cx, cy)) {
                drawSnowflakeGlyph(
                    cx = cx,
                    cy = cy,
                    radius = r,
                    color = Color(0xFFE0F2FE).copy(alpha = (baseAlpha * 1.12f).coerceIn(0f, 1f)),
                    strokeWidth = (1.05f * px).coerceAtLeast(1f),
                    branched = true,
                )
            }
        } else if (i % 4 == 0) {
            // Soft bokeh winter orb
            val r = (2.8f + (i % 2) * 1.2f) * px
            drawCircle(
                color = Color(0xFFBAE6FD).copy(alpha = (baseAlpha * 0.28f).coerceIn(0f, 1f)),
                radius = r * 1.75f,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = Color(0xFFF8FAFC).copy(alpha = (baseAlpha * 0.72f).coerceIn(0f, 1f)),
                radius = r * 0.7f,
                center = Offset(cx, cy),
            )
        } else {
            val r = (1.3f + (i % 3) * 0.65f) * px
            drawCircle(
                color = Color(0xFFF8FAFC).copy(alpha = baseAlpha.coerceIn(0f, 1f)),
                radius = r,
                center = Offset(cx, cy),
            )
        }
    }
}

private fun DrawScope.drawSnowflakeGlyph(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    strokeWidth: Float,
    branched: Boolean = false,
) {
    for (arm in 0..2) {
        val angle = arm * (PI.toFloat() / 3f)
        val cosA = cos(angle)
        val sinA = sin(angle)
        val dx = cosA * radius
        val dy = sinA * radius
        drawLine(
            color = color,
            start = Offset(cx - dx, cy - dy),
            end = Offset(cx + dx, cy + dy),
            strokeWidth = strokeWidth,
        )
        if (branched && radius >= 4f) {
            val branchDist = radius * 0.58f
            val twigLen = radius * 0.30f
            for (dir in intArrayOf(-1, 1)) {
                val bx = cx + cosA * branchDist * dir
                val by = cy + sinA * branchDist * dir
                val leftAngle = angle + dir * 0.58f
                val rightAngle = angle - dir * 0.58f
                drawLine(
                    color = color,
                    start = Offset(bx, by),
                    end = Offset(bx + cos(leftAngle) * twigLen * dir, by + sin(leftAngle) * twigLen * dir),
                    strokeWidth = strokeWidth * 0.82f,
                )
                drawLine(
                    color = color,
                    start = Offset(bx, by),
                    end = Offset(bx + cos(rightAngle) * twigLen * dir, by + sin(rightAngle) * twigLen * dir),
                    strokeWidth = strokeWidth * 0.82f,
                )
            }
        }
    }
}
