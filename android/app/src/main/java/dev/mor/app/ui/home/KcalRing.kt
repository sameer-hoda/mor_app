package dev.mor.app.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** Spec 01 §4.1: 108dp ring, 8dp stroke; no arc at 0; full clay ring when over. */
@Composable
fun KcalRing(
    eaten: Double,
    target: Double,
    content: @Composable BoxScope.() -> Unit,
) {
    val over = eaten > target
    val goal = if (target <= 0.0) 0f else (eaten / target).toFloat().coerceIn(0f, 1f)
    val fraction by animateFloatAsState(
        goal,
        tween(600, easing = FastOutSlowInEasing),
        label = "kcalRing",
    )
    Box(Modifier.size(108.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val sw = 8.dp.toPx()
            val inset = sw / 2
            val arcSize = androidx.compose.ui.geometry.Size(size.width - sw, size.height - sw)
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            drawArc(
                color = Color(0xFFE7DFCC),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(sw),
            )
            if (fraction > 0f) {
                drawArc(
                    color = if (over) Color(0xFFB8643A) else Color(0xFF2F5D62),
                    startAngle = -90f,
                    sweepAngle = 360f * fraction,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(sw, cap = StrokeCap.Round),
                )
            }
        }
        Box(Modifier.offset(y = 2.dp), content = content)
    }
}
