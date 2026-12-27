package com.northfield.formantdeck.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.formantdeck.domain.AcousticMapper
import com.northfield.formantdeck.domain.IpaVowel
import com.northfield.formantdeck.ui.theme.SourceSerif4Family
import kotlin.math.hypot

@Composable
fun VowelTrapezoidCanvas(
    vowels: List<IpaVowel>,
    selectedVowel: IpaVowel,
    probeF1Hz: Int,
    probeF2Hz: Int,
    isProbeCustom: Boolean,
    pulseTick: Int,
    onSelectVowel: (IpaVowel) -> Unit,
    onProbeFormants: (f1Hz: Int, f2Hz: Int, playAudio: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val padPx = with(density) { 26.dp.toPx() }
    val hitRadiusPx = with(density) { 24.dp.toPx() }
    val selectedRadiusPx = with(density) { 10.dp.toPx() }
    val defaultRadiusPx = with(density) { 8.dp.toPx() }
    val textMeasurer = rememberTextMeasurer()
    val ripple = remember { Animatable(0f) }

    LaunchedEffect(pulseTick) {
        if (pulseTick > 0) {
            ripple.snapTo(0f)
            ripple.animateTo(1f, tween(durationMillis = 520, easing = FastOutSlowInEasing))
        }
    }

    val surfaceBg = MaterialTheme.colorScheme.surfaceContainerLow
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(224.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(surfaceBg)
            .border(1.dp, gridColor, RoundedCornerShape(20.dp))
            .testTag("vowel_trapezoid_canvas")
            .semantics {
                contentDescription = "Interactive IPA vowel formant trapezoid F1 versus F2"
            },
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(vowels, padPx, hitRadiusPx) {
                    detectTapGestures { offset ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        val innerW = (w - padPx * 2f).coerceAtLeast(1f)
                        val innerH = (h - padPx * 2f).coerceAtLeast(1f)

                        val closest = vowels.minByOrNull { vowel ->
                            val pt = AcousticMapper.formantsToTrapezoid(vowel.f1Hz, vowel.f2Hz)
                            val vx = padPx + pt.x * innerW
                            val vy = padPx + pt.y * innerH
                            hypot(offset.x - vx, offset.y - vy)
                        }
                        val hitDist = closest?.let { vowel ->
                            val pt = AcousticMapper.formantsToTrapezoid(vowel.f1Hz, vowel.f2Hz)
                            hypot(offset.x - (padPx + pt.x * innerW), offset.y - (padPx + pt.y * innerH))
                        } ?: Float.MAX_VALUE

                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (closest != null && hitDist <= hitRadiusPx) {
                            onSelectVowel(closest)
                        } else {
                            val nx = ((offset.x - padPx) / innerW).coerceIn(0f, 1f)
                            val ny = ((offset.y - padPx) / innerH).coerceIn(0f, 1f)
                            val (f1, f2) = AcousticMapper.trapezoidToFormants(nx, ny)
                            onProbeFormants(f1, f2, true)
                        }
                    }
                }
                .pointerInput(padPx) {
                    detectDragGestures(
                        onDragEnd = {
                            val pt = AcousticMapper.formantsToTrapezoid(probeF1Hz, probeF2Hz)
                            val (f1, f2) = AcousticMapper.trapezoidToFormants(pt.x, pt.y)
                            onProbeFormants(f1, f2, true)
                        },
                    ) { change, _ ->
                        change.consume()
                        val innerW = (size.width - padPx * 2f).coerceAtLeast(1f)
                        val innerH = (size.height - padPx * 2f).coerceAtLeast(1f)
                        val nx = ((change.position.x - padPx) / innerW).coerceIn(0f, 1f)
                        val ny = ((change.position.y - padPx) / innerH).coerceIn(0f, 1f)
                        val (f1, f2) = AcousticMapper.trapezoidToFormants(nx, ny)
                        onProbeFormants(f1, f2, false)
                    }
                },
        ) {
            val innerW = (size.width - padPx * 2f).coerceAtLeast(1f)
            val innerH = (size.height - padPx * 2f).coerceAtLeast(1f)

            val drawCtx = TrapezoidDrawContext(
                pad = padPx,
                innerW = innerW,
                innerH = innerH,
                selectedRadius = selectedRadiusPx,
                defaultRadius = defaultRadiusPx,
                gridColor = gridColor,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                surfaceBg = surfaceBg,
                onSurface = onSurface,
                axisColor = onSurfaceVariant,
                textMeasurer = textMeasurer,
            )

            drawTrapezoidGrid(drawCtx)

            drawVowelNodes(
                ctx = drawCtx,
                vowels = vowels,
                selectedVowel = selectedVowel,
                isProbeCustom = isProbeCustom,
                rippleProgress = ripple.value,
            )

            if (isProbeCustom) {
                val pt = AcousticMapper.formantsToTrapezoid(probeF1Hz, probeF2Hz)
                val px = padPx + pt.x * innerW
                val py = padPx + pt.y * innerH
                drawCircle(
                    color = secondaryColor.copy(alpha = 0.22f),
                    radius = 22f + ripple.value * 16f,
                    center = Offset(px, py),
                )
                drawCircle(
                    color = secondaryColor,
                    radius = 8f,
                    center = Offset(px, py),
                )
            }
        }
    }
}

private data class TrapezoidDrawContext(
    val pad: Float,
    val innerW: Float,
    val innerH: Float,
    val selectedRadius: Float,
    val defaultRadius: Float,
    val gridColor: androidx.compose.ui.graphics.Color,
    val primaryColor: androidx.compose.ui.graphics.Color,
    val secondaryColor: androidx.compose.ui.graphics.Color,
    val surfaceBg: androidx.compose.ui.graphics.Color,
    val onSurface: androidx.compose.ui.graphics.Color,
    val axisColor: androidx.compose.ui.graphics.Color,
    val textMeasurer: TextMeasurer,
)

private fun DrawScope.drawTrapezoidGrid(ctx: TrapezoidDrawContext) {
    val pad = ctx.pad
    val innerW = ctx.innerW
    val innerH = ctx.innerH
    val gridColor = ctx.gridColor
    val axisColor = ctx.axisColor
    val textMeasurer = ctx.textMeasurer
    val topLeft = Offset(pad + AcousticMapper.leftEdgeXAtY(0f) * innerW, pad)
    val topRight = Offset(pad + AcousticMapper.rightEdgeXAtY(0f) * innerW, pad)
    val bottomRight = Offset(pad + AcousticMapper.rightEdgeXAtY(1f) * innerW, pad + innerH)
    val bottomLeft = Offset(pad + AcousticMapper.leftEdgeXAtY(1f) * innerW, pad + innerH)

    val quadPath = Path().apply {
        moveTo(topLeft.x, topLeft.y)
        lineTo(topRight.x, topRight.y)
        lineTo(bottomRight.x, bottomRight.y)
        lineTo(bottomLeft.x, bottomLeft.y)
        close()
    }
    drawPath(path = quadPath, color = axisColor.copy(alpha = 0.55f), style = Stroke(width = 2.4f))

    listOf(0.33f, 0.66f).forEach { y ->
        val lx = pad + AcousticMapper.leftEdgeXAtY(y) * innerW
        val rx = pad + AcousticMapper.rightEdgeXAtY(y) * innerW
        val py = pad + y * innerH
        drawLine(
            color = gridColor,
            start = Offset(lx, py),
            end = Offset(rx, py),
            strokeWidth = 1.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
        )
    }

    val topCentral = Offset((topLeft.x + topRight.x) / 2f, pad)
    val botCentral = Offset((bottomLeft.x + bottomRight.x) / 2f, pad + innerH)
    drawLine(
        color = gridColor,
        start = topCentral,
        end = botCentral,
        strokeWidth = 1.5f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
    )

    val axisStyle = TextStyle(color = axisColor, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    val f2RightMeasured = textMeasurer.measure("F2 650 Hz", axisStyle)
    val f1BotMeasured = textMeasurer.measure("F1 860", axisStyle)
    drawText(textMeasurer, "F2 2450 Hz", topLeft = Offset(pad, 2.dp.toPx()), style = axisStyle)
    drawText(
        textLayoutResult = f2RightMeasured,
        topLeft = Offset(size.width - pad - f2RightMeasured.size.width, 2.dp.toPx()),
    )
    drawText(textMeasurer, "F1 230", topLeft = Offset(4.dp.toPx(), pad - 6.dp.toPx()), style = axisStyle)
    drawText(
        textLayoutResult = f1BotMeasured,
        topLeft = Offset(4.dp.toPx(), pad + innerH - f1BotMeasured.size.height),
    )
}

private fun DrawScope.drawVowelNodes(
    ctx: TrapezoidDrawContext,
    vowels: List<IpaVowel>,
    selectedVowel: IpaVowel,
    isProbeCustom: Boolean,
    rippleProgress: Float,
) {
    val pad = ctx.pad
    val innerW = ctx.innerW
    val innerH = ctx.innerH
    val primaryColor = ctx.primaryColor
    val secondaryColor = ctx.secondaryColor
    val surfaceBg = ctx.surfaceBg
    val onSurface = ctx.onSurface
    val textMeasurer = ctx.textMeasurer
    vowels.forEach { vowel ->
        val pt = AcousticMapper.formantsToTrapezoid(vowel.f1Hz, vowel.f2Hz)
        val cx = pad + pt.x * innerW
        val cy = pad + pt.y * innerH
        val isSelected = !isProbeCustom && vowel.id == selectedVowel.id

        if (isSelected && rippleProgress in 0.01f..0.99f) {
            drawCircle(
                color = primaryColor.copy(alpha = (1f - rippleProgress) * 0.45f),
                radius = 18f + rippleProgress * 32f,
                center = Offset(cx, cy),
                style = Stroke(width = 2.5f),
            )
        }

        val nodeColor = when {
            isSelected -> primaryColor
            vowel.rounded -> secondaryColor
            else -> onSurface
        }
        val radiusPx = if (isSelected) ctx.selectedRadius else ctx.defaultRadius
        drawCircle(
            color = if (isSelected) primaryColor else surfaceBg,
            radius = radiusPx,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = nodeColor,
            radius = radiusPx,
            center = Offset(cx, cy),
            style = Stroke(width = if (isSelected) 3.5f else 2f),
        )

        val measured = textMeasurer.measure(
            text = vowel.symbol,
            style = TextStyle(
                fontFamily = SourceSerif4Family,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = if (isSelected) surfaceBg else nodeColor,
            ),
        )
        drawText(
            textLayoutResult = measured,
            topLeft = Offset(cx - measured.size.width / 2f, cy - measured.size.height / 2f),
        )
    }
}

@Composable
fun ShadowingWaveformCanvas(
    referenceEnvelope: List<Float>,
    userEnvelope: List<Float>?,
    loopStartFraction: Float,
    loopEndFraction: Float,
    playbackProgress: Float,
    onUpdateLoopBounds: (start: Float, end: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val surfaceBg = MaterialTheme.colorScheme.surfaceContainerLow
    val outline = MaterialTheme.colorScheme.outlineVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(surfaceBg)
            .border(1.dp, outline, RoundedCornerShape(18.dp))
            .testTag("shadowing_waveform_canvas")
            .semantics {
                contentDescription = "Dual-track AB loop shadowing waveform scrubber"
            },
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(loopStartFraction, loopEndFraction) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val fx = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        val distA = kotlin.math.abs(fx - loopStartFraction)
                        val distB = kotlin.math.abs(fx - loopEndFraction)
                        if (distA <= distB) {
                            onUpdateLoopBounds(fx, loopEndFraction)
                        } else {
                            onUpdateLoopBounds(loopStartFraction, fx)
                        }
                    }
                }
                .pointerInput(loopStartFraction, loopEndFraction) {
                    detectTapGestures { offset ->
                        val fx = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        val distA = kotlin.math.abs(fx - loopStartFraction)
                        val distB = kotlin.math.abs(fx - loopEndFraction)
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (distA <= distB) {
                            onUpdateLoopBounds(fx, loopEndFraction)
                        } else {
                            onUpdateLoopBounds(loopStartFraction, fx)
                        }
                    }
                },
        ) {
            val w = size.width
            val h = size.height
            val midY = h / 2f

            // Highlight AB loop zone
            val ax = loopStartFraction * w
            val bx = loopEndFraction * w
            drawRect(
                color = primaryColor.copy(alpha = 0.08f),
                topLeft = Offset(ax, 0f),
                size = Size((bx - ax).coerceAtLeast(2f), h),
            )

            // Center track divider
            drawLine(
                color = outline,
                start = Offset(0f, midY),
                end = Offset(w, midY),
                strokeWidth = 1.5f,
            )

            // Top track: Reference envelope
            drawWaveformBars(
                envelope = referenceEnvelope,
                trackTop = 14f,
                trackHeight = midY - 22f,
                color = primaryColor,
            )

            // Bottom track: User envelope or empty guide
            if (userEnvelope != null) {
                drawWaveformBars(
                    envelope = userEnvelope,
                    trackTop = midY + 8f,
                    trackHeight = midY - 22f,
                    color = secondaryColor,
                )
            } else {
                drawLine(
                    color = secondaryColor.copy(alpha = 0.4f),
                    start = Offset(16f, midY + (h - midY) / 2f),
                    end = Offset(w - 16f, midY + (h - midY) / 2f),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                )
            }

            // A and B handles
            drawLoopMarker(x = ax, height = h, color = primaryColor)
            drawLoopMarker(x = bx, height = h, color = tertiaryColor)

            // Live playhead needle
            if (playbackProgress > 0f) {
                val px = playbackProgress.coerceIn(0f, 1f) * w
                drawLine(
                    color = secondaryColor,
                    start = Offset(px, 4f),
                    end = Offset(px, h - 4f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

private fun DrawScope.drawWaveformBars(
    envelope: List<Float>,
    trackTop: Float,
    trackHeight: Float,
    color: androidx.compose.ui.graphics.Color,
) {
    if (envelope.isEmpty()) return
    val padX = 12f
    val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
    val step = usableW / envelope.size
    val barW = (step * 0.58f).coerceAtLeast(3f)
    val centerY = trackTop + trackHeight / 2f

    envelope.forEachIndexed { idx, amp ->
        val barH = (amp.coerceIn(0.08f, 1f) * trackHeight * 0.92f).coerceAtLeast(4f)
        val x = padX + idx * step
        drawRoundRect(
            color = color.copy(alpha = 0.85f),
            topLeft = Offset(x, centerY - barH / 2f),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(3f, 3f),
        )
    }
}

private fun DrawScope.drawLoopMarker(
    x: Float,
    height: Float,
    color: androidx.compose.ui.graphics.Color,
) {
    drawLine(
        color = color,
        start = Offset(x, 0f),
        end = Offset(x, height),
        strokeWidth = 3f,
    )
    drawCircle(
        color = color,
        radius = 8f,
        center = Offset(x, 12f),
    )
}
