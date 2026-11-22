package dev.mor.app.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.mor.app.data.AppVm
import dev.mor.app.data.Home
import dev.mor.app.ui.H2Muted
import dev.mor.app.ui.H2Teal
import dev.mor.app.ui.MorInter
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val MacroProtein = Color(0xFF4D6D9A)
private val MacroCarbs = Color(0xFFB89730)
private val MacroFat = Color(0xFF347C70)
private val MacroTrack = Color(0xFFDCD8C6)
private val MacroPercent = Color(0xFF253E40)

@Composable
fun MacroDialRow(h: Home, vm: AppVm, reduced: Boolean) {
    val m = h.macros
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val gap = 6.dp
        val available = (maxWidth - gap * 2).value
        val dialWidth = minOf(104f, available / 3f).dp
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Top,
        ) {
            MacroDial("Protein", m.eaten.protein_g, m.goal.protein_g, MacroProtein, dialWidth, reduced, vm)
            MacroDial("Carbs", m.eaten.carbs_g, m.goal.carbs_g, MacroCarbs, dialWidth, reduced, vm)
            MacroDial("Fat", m.eaten.fat_g, m.goal.fat_g, MacroFat, dialWidth, reduced, vm)
        }
    }
}

@Composable
private fun MacroDial(
    label: String,
    eaten: Double,
    goal: Double,
    color: Color,
    width: Dp,
    reduced: Boolean,
    vm: AppVm,
) {
    val key = label
    val start = vm.macroPct[key] ?: 0f
    val target = if (goal > 0) (eaten / goal).coerceIn(0.0, 1.0).toFloat() else start
    val sweep = remember { Animatable(start) }
    val percent = remember { Animatable(start * 100f) }

    LaunchedEffect(target, goal, reduced) {
        if (goal <= 0) return@LaunchedEffect
        if (reduced) {
            sweep.snapTo(target)
            percent.snapTo(target * 100f)
            vm.macroPct[key] = target
            return@LaunchedEffect
        }
        sweep.animateTo(target, tween(900, easing = FastOutSlowInEasing))
        vm.macroPct[key] = target
    }
    LaunchedEffect(target, goal, reduced) {
        if (goal <= 0 || reduced) return@LaunchedEffect
        percent.animateTo(target * 100f, tween(900, easing = FastOutSlowInEasing))
    }

    val pct = minOf(100, percent.value.roundToInt())
    val description = "$label, $pct percent, ${eaten.roundToInt()} of ${goal.roundToInt()} grams"

    Column(
        Modifier
            .width(width)
            .semantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = H2Teal,
            fontFamily = MorInter,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Gauge(sweep.value, pct, color, width)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                eaten.roundToInt().toString(),
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                color = H2Teal,
                fontFamily = MorInter,
            )
            Text(
                " g",
                fontSize = 14.sp,
                color = H2Muted,
                fontFamily = MorInter,
            )
        }
        Text(
            "of ${goal.roundToInt()} g",
            fontSize = 13.sp,
            color = H2Muted,
            fontFamily = MorInter,
            maxLines = 1,
        )
    }
}

@Composable
private fun Gauge(progress: Float, percent: Int, color: Color, width: Dp) {
    val height = width * (58f / 100f)
    Box(Modifier.width(width).height(height)) {
        Canvas(Modifier.fillMaxSize()) {
            val sx = size.width / 100f
            val sy = size.height / 58f
            val stroke = 7f * sx
            val topLeft = Offset(12f * sx, 14f * sy)
            val arcSize = Size(76f * sx, 76f * sy)
            drawArc(
                color = MacroTrack,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            if (progress > 0f) {
                drawArc(
                    brush = Brush.horizontalGradient(
                        listOf(color.copy(alpha = 0.38f), color),
                        startX = 12f * sx,
                        endX = 88f * sx,
                    ),
                    startAngle = 180f,
                    sweepAngle = 180f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
            val angle = Math.toRadians((180f + 180f * progress).toDouble())
            val dotX = 50f * sx + 38f * sx * cos(angle).toFloat()
            val dotY = 52f * sy + 38f * sy * sin(angle).toFloat()
            drawCircle(color, radius = 3.6f * sx, center = Offset(dotX, dotY))
        }
        Text(
            "$percent%",
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 1.dp),
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = MacroPercent,
            fontFamily = MorInter,
            maxLines = 1,
        )
    }
}
