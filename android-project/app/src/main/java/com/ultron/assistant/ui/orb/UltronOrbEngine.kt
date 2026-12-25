package com.ultron.assistant.ui.orb

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class OrbState {
    STANDBY,
    LISTENING,
    THINKING,
    SPEAKING,
    VISION_ACTIVE
}

private data class SpherePoint(val x: Float, val y: Float, val z: Float)

private val FibonacciSpherePoints: List<SpherePoint> by lazy {
    val count = 700
    val goldenAngle = PI * (3.0 - sqrt(5.0))
    List(count) { i ->
        val y = 1.0 - (i / 699.0) * 2.0
        val radiusAtY = sqrt((1.0 - y * y).coerceAtLeast(0.0))
        val theta = goldenAngle * i
        SpherePoint(
            x = (cos(theta) * radiusAtY).toFloat(),
            y = y.toFloat(),
            z = (sin(theta) * radiusAtY).toFloat()
        )
    }
}

@Composable
fun UltronFibonacciOrb(
    state: OrbState,
    audioLevel: Float,
    foregroundColor: Color,
    secondaryColor: Color,
    orbScale: Float = 1.0f,
    rotationMultiplier: Float = 1.0f,
    size: Dp = 280.dp,
    modifier: Modifier = Modifier
) {
    var rotY by remember { mutableFloatStateOf(0f) }
    var rotX by remember { mutableFloatStateOf(0.24f) }
    var phase by remember { mutableFloatStateOf(0f) }
    var currentScale by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(state, rotationMultiplier) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) 0.016f
                else ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = frameNanos

                val angularSpeed = when (state) {
                    OrbState.STANDBY -> 0.22f
                    OrbState.LISTENING -> 0.48f
                    OrbState.THINKING -> 1.65f
                    OrbState.SPEAKING -> 0.72f
                    OrbState.VISION_ACTIVE -> 0.92f
                } * rotationMultiplier

                rotY += angularSpeed * dt
                rotX = 0.22f + sin(phase * 0.45f) * 0.14f
                phase += dt * if (state == OrbState.SPEAKING) 5.2f else 2.0f

                val targetScale = when (state) {
                    OrbState.STANDBY -> 1.0f + sin(phase * 0.9f) * 0.025f
                    OrbState.LISTENING -> 1.0f + audioLevel.coerceIn(0f, 1f) * 0.18f
                    OrbState.THINKING -> 0.72f
                    OrbState.SPEAKING -> 1.02f + audioLevel.coerceIn(0f, 1f) * 0.22f
                    OrbState.VISION_ACTIVE -> 0.94f + sin(phase * 1.4f) * 0.04f
                }
                currentScale += (targetScale - currentScale) * (dt * 8f).coerceIn(0f, 1f)
            }
        }
    }

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val baseRadius = (this.size.minDimension * 0.36f) * orbScale * currentScale

        val cosY = cos(rotY)
        val sinY = sin(rotY)
        val cosX = cos(rotX)
        val sinX = sin(rotX)

        val level = audioLevel.coerceIn(0f, 1f)
        val standbyAlpha = if (state == OrbState.STANDBY) 0.42f else 1f
        val baseDotMin = this.size.minDimension * 0.0024f
        val baseDotMax = this.size.minDimension * 0.0095f

        for (i in FibonacciSpherePoints.indices) {
            val pt = FibonacciSpherePoints[i]
            val spread = when (state) {
                OrbState.LISTENING -> 1f + level * 0.14f * sin(i * 0.37f + phase * 3.1f)
                OrbState.SPEAKING -> 1f + level * 0.18f * cos(i * 0.29f + phase * 2.7f)
                OrbState.VISION_ACTIVE -> if (i % 14 == 0) 1.08f else 1f
                else -> 1f
            }

            val px = pt.x * spread
            val py = pt.y * spread
            val pz = pt.z * spread

            // Rotate around Y axis then X axis
            val rx = px * cosY - pz * sinY
            val rz1 = px * sinY + pz * cosY
            val ry = py * cosX - rz1 * sinX
            val zRot = py * sinX + rz1 * cosX

            val perspective = 2.8f / (2.8f - zRot * 0.6f)
            val screenX = cx + rx * baseRadius * perspective
            val screenY = cy + ry * baseRadius * perspective

            val depthNorm = ((zRot + 1f) * 0.5f).coerceIn(0f, 1f)
            val speakingBoost = if (state == OrbState.SPEAKING) 1f + level * 0.45f else 1f
            val dotRadius = (baseDotMin + depthNorm * (baseDotMax - baseDotMin)) * speakingBoost

            val isFront = zRot > 0.05f
            val color = if (isFront) {
                foregroundColor.copy(alpha = (0.45f + depthNorm * 0.55f) * standbyAlpha)
            } else {
                secondaryColor.copy(alpha = (0.18f + depthNorm * 0.55f) * standbyAlpha)
            }

            drawCircle(
                color = color,
                radius = dotRadius,
                center = Offset(screenX, screenY)
            )
        }
    }
}

@Composable
fun UltronWaveformBar(
    state: OrbState,
    audioLevel: Float,
    foregroundColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    var wavePhase by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(state) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) 0.016f
                else ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = frameNanos
                val speed = when (state) {
                    OrbState.STANDBY -> 1.1f
                    OrbState.LISTENING -> 4.2f
                    OrbState.THINKING -> 6.5f
                    OrbState.SPEAKING -> 7.0f
                    OrbState.VISION_ACTIVE -> 3.0f
                }
                wavePhase += dt * speed
            }
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
    ) {
        val bars = 28
        val gap = 4.dp.toPx()
        val totalGap = gap * (bars - 1)
        val barWidth = ((this.size.width - totalGap) / bars).coerceAtLeast(1.5f)
        val centerY = this.size.height / 2f
        val level = audioLevel.coerceIn(0f, 1f)

        for (i in 0 until bars) {
            val norm = (i - (bars - 1) / 2f) / ((bars - 1) / 2f)
            val envelope = (1f - norm * norm).coerceAtLeast(0.18f)
            val wave = kotlin.math.abs(sin(wavePhase + i * 0.42f))
            val heightFraction = when (state) {
                OrbState.STANDBY -> 0.08f + 0.06f * envelope * wave
                OrbState.LISTENING -> 0.12f + (0.28f + 0.60f * level) * envelope * wave
                OrbState.THINKING -> 0.14f + 0.34f * envelope * kotlin.math.abs(cos(wavePhase * 1.3f - i * 0.3f))
                OrbState.SPEAKING -> 0.16f + (0.42f + 0.46f * level) * envelope * wave
                OrbState.VISION_ACTIVE -> 0.12f + 0.25f * envelope * wave
            }.coerceIn(0.06f, 0.96f)

            val barHeight = this.size.height * heightFraction
            val x = i * (barWidth + gap)
            drawRect(
                color = if (state == OrbState.STANDBY) secondaryColor else foregroundColor,
                topLeft = Offset(x, centerY - barHeight / 2f),
                size = Size(barWidth, barHeight)
            )
        }
    }
}
