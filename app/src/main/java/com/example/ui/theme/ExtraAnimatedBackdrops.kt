package com.example.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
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

    // Subtle cyberpunk perspective horizon lines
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

    // Eclipse ring & orbiting golden crescent motes
    rotate(degrees = -14f, pivot = Offset(cx, cy)) {
        drawOval(
            color = Color(0x52FBBF24),
            topLeft = Offset(cx - moonR * 1.9f, cy - moonR * 0.55f),
            size = androidx.compose.ui.geometry.Size(moonR * 3.8f, moonR * 1.1f),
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

    // Floating forest firefly motes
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
