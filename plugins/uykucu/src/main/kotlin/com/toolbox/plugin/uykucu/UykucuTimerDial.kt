package com.toolbox.plugin.uykucu

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/** Dış halkada saat, iç halkada dakika seçilebilen saat uygulaması tarzı süre kadranı. */
@Composable
fun UykucuTimerDial(
    hours: Int,
    minutes: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val hourAngle by animateFloatAsState(hours.coerceIn(0, 23) * 15f, tween(260), label = "hour hand")
    val minuteAngle by animateFloatAsState(minutes.coerceIn(0, 59) * 6f, tween(260), label = "minute hand")
    val accent = Color(0xFFFF9A3D)
    val track = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    fun select(point: Offset, sizeWidth: Float, sizeHeight: Float) {
        val cx = sizeWidth / 2f
        val cy = sizeHeight / 2f
        val dx = point.x - cx
        val dy = point.y - cy
        val radius = hypot(dx, dy)
        val outerRadius = minOf(sizeWidth, sizeHeight) * 0.44f
        val innerRadius = outerRadius * 0.58f
        if (radius > outerRadius * 1.12f) return
        val degreesFromTop = (Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 450f) % 360f
        if (radius >= (outerRadius + innerRadius) / 2f) {
            onHourChange((degreesFromTop / 15f).roundToInt().mod(24))
        } else {
            onMinuteChange((degreesFromTop / 6f).roundToInt().mod(60))
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .pointerInput(hours, minutes) {
                detectTapGestures { select(it, size.width.toFloat(), size.height.toFloat()) }
            }
            .pointerInput(hours, minutes) {
                detectDragGestures { change, _ ->
                    change.consume()
                    select(change.position, size.width.toFloat(), size.height.toFloat())
                }
            }
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val center = Offset(cx, cy)
        val outer = size.minDimension * 0.44f
        val inner = outer * 0.58f
        val outerHand = outer * 0.60f
        val innerHand = inner * 0.63f
        val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = labelColor.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 13.sp.toPx()
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val selectedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent.toArgb()
            textAlign = Paint.Align.CENTER
            textSize = 14.sp.toPx()
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        drawCircle(track.copy(alpha = 0.48f), outer, center, style = Stroke(1.5.dp.toPx()))
        drawCircle(track.copy(alpha = 0.38f), inner, center, style = Stroke(1.dp.toPx()))

        // İç halka: dakika işaretleri ve beş dakikada bir rakam.
        for (minute in 0 until 60) {
            val angle = Math.toRadians((minute * 6 - 90).toDouble())
            val major = minute % 5 == 0
            val r0 = inner * if (major) 0.88f else 0.94f
            val r1 = inner * 1.02f
            drawLine(
                color = if (major) labelColor.copy(alpha = 0.72f) else track,
                start = Offset(cx + cos(angle).toFloat() * r0, cy + sin(angle).toFloat() * r0),
                end = Offset(cx + cos(angle).toFloat() * r1, cy + sin(angle).toFloat() * r1),
                strokeWidth = if (major) 1.5.dp.toPx() else 0.8.dp.toPx()
            )
            if (major) {
                val labelR = inner * 0.72f
                val x = cx + cos(angle).toFloat() * labelR
                val y = cy + sin(angle).toFloat() * labelR + basePaint.textSize * 0.34f
                val paint = if (minute == minutes / 5 * 5) selectedPaint else basePaint
                drawContext.canvas.nativeCanvas.drawText("%02d".format(minute), x, y, paint)
            }
        }

        // Dış halka 24 saatlik turdur; çift saatler işaretlenir, her saat dokunulabilir.
        for (hour in 0 until 24) {
            val angle = Math.toRadians((hour * 15 - 90).toDouble())
            val major = hour % 2 == 0
            val r0 = outer * if (major) 0.88f else 0.95f
            val r1 = outer * 1.02f
            drawLine(
                color = if (major) labelColor.copy(alpha = 0.72f) else track,
                start = Offset(cx + cos(angle).toFloat() * r0, cy + sin(angle).toFloat() * r0),
                end = Offset(cx + cos(angle).toFloat() * r1, cy + sin(angle).toFloat() * r1),
                strokeWidth = if (major) 1.5.dp.toPx() else 0.8.dp.toPx()
            )
            if (major) {
                val labelR = outer * 0.73f
                val x = cx + cos(angle).toFloat() * labelR
                val y = cy + sin(angle).toFloat() * labelR + basePaint.textSize * 0.34f
                val paint = if (hour == hours / 2 * 2) selectedPaint else basePaint
                drawContext.canvas.nativeCanvas.drawText("%02d".format(hour), x, y, paint)
            }
        }

        fun hand(angleDegrees: Float, length: Float, color: Color, width: Float) {
            val angle = Math.toRadians(angleDegrees.toDouble() - 90.0)
            val end = Offset(cx + cos(angle).toFloat() * length, cy + sin(angle).toFloat() * length)
            drawLine(color, center, end, strokeWidth = width, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawCircle(color, radius = 5.dp.toPx(), center = end)
        }
        hand(hourAngle, outerHand, accent.copy(alpha = 0.78f), 3.dp.toPx())
        hand(minuteAngle, innerHand, accent, 3.dp.toPx())
        drawCircle(accent, radius = 5.dp.toPx(), center = center)
    }
}
