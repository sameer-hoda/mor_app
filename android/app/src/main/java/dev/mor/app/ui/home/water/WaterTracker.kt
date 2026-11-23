package dev.mor.app.ui.home.water

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.mor.app.R
import dev.mor.app.ui.H2Muted
import dev.mor.app.ui.H2Teal
import dev.mor.app.ui.MorInter
import dev.mor.app.ui.home.dock.DockMetrics
import dev.mor.app.ui.home.dock.DockSize
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private val WaterTitle = Color(0xFF2F5D62)
private val WaterCountInk = Color(0xFF4A5A5C)
private val WaterFooter = Color(0xFF5B6B6D)
private val WaterEmpty = Color(0xFFD9E0D6)
private val WaterRim = Color(0xFFC3CCC1)
private val WaterTop = Color(0xFF74B9D1)
private val WaterBottom = Color(0xFF3F8DA9)
private val WaterDrop = Color(0xFF4E9BB8)
private val WaterAdd = Color(0xFF2F5D62)

private val mlFormat = NumberFormat.getIntegerInstance(Locale("en", "IN"))

enum class WaterLayout { Default, TodayCard }

@Composable
fun WaterTracker(
    count: Int,
    goal: Int,
    mlPerGlass: Int,
    metrics: DockMetrics,
    layout: WaterLayout = WaterLayout.Default,
    reduced: Boolean,
    onAdd: suspend () -> Int?,
    onFailure: () -> Unit,
) {
    val today = layout == WaterLayout.TodayCard
    val goalSafe = goal.coerceAtLeast(1)
    val title = stringResource(R.string.home_water)
    val addDescription = stringResource(R.string.home_cd_add_water)
    var shown by remember { mutableIntStateOf(count.coerceIn(0, goalSafe)) }
    var busy by remember { mutableStateOf(false) }
    val levels = remember(goalSafe) {
        List(goalSafe) { Animatable(if (it < shown) 0.86f else 0f) }
    }
    val pops = remember(goalSafe) { List(goalSafe) { Animatable(1f) } }
    val dropProgress = remember { Animatable(0f) }
    var dropIndex by remember { mutableIntStateOf(-1) }
    val countBump = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val waveTransition = rememberInfiniteTransition(label = "waterWave")
    val wavePhase by waveTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_600, easing = LinearEasing)),
        label = "wave",
    )

    LaunchedEffect(count, goalSafe) {
        if (!busy) {
            shown = count.coerceIn(0, goalSafe)
            levels.forEachIndexed { i, level ->
                level.snapTo(if (i < shown) 0.86f else 0f)
            }
        }
    }

    fun startAdd() {
        if (busy || shown >= goalSafe) return
        busy = true
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        val old = shown
        val target = old
        scope.launch {
            dropIndex = target
            dropProgress.snapTo(0f)
            launch {
                dropProgress.animateTo(
                    1f,
                    tween(420, easing = CubicBezierEasing(0.55f, 0f, 1f, 0.6f)),
                )
                dropIndex = -1
            }
            delay(400)
            launch {
                levels[target].animateTo(
                    0.86f,
                    spring(dampingRatio = 0.6f, stiffness = 380f),
                )
            }
            launch {
                pops[target].animateTo(1.12f, tween(220))
                pops[target].animateTo(1f, tween(230))
            }
            delay(800)
            shown = (old + 1).coerceAtMost(goalSafe)
            countBump.snapTo(1f)
            launch {
                countBump.animateTo(1.45f, tween(250))
                countBump.animateTo(1f, tween(250))
            }
            val saved = onAdd()
            if (saved != null) {
                shown = saved.coerceIn(0, goalSafe)
                levels.forEachIndexed { i, level ->
                    level.snapTo(if (i < shown) 0.86f else 0f)
                }
            } else {
                shown = old
                levels[target].animateTo(0f, tween(300))
                onFailure()
            }
            busy = false
        }
    }

    val canAdd = !busy && shown < goalSafe
    val countText = if (today) {
        val raw = stringResource(R.string.home_water_count_slash, shown, goalSafe)
        val cut = raw.indexOf('/').let { if (it < 0) raw.length else it }
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFF2C7590))) {
                append(raw.substring(0, cut))
            }
            append(raw.substring(cut))
        }
    } else {
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = WaterTitle)) {
                append(shown.toString())
            }
            append(
                if (metrics.showMlInCount) {
                    " of $goalSafe · ${mlFormat.format(shown * mlPerGlass)} ml"
                } else {
                    " of $goalSafe glasses"
                },
            )
        }
    }
    val footer = if (shown >= goalSafe) {
        "Goal met — nicely done"
    } else {
        "${mlFormat.format(shown * mlPerGlass)} ml today"
    }
    val waterDescription = stringResource(R.string.home_cd_water, shown, goalSafe)

    if (today) {
        Column(
            Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {
                    contentDescription = waterDescription
                    customActions = listOf(
                        CustomAccessibilityAction(addDescription) {
                            if (canAdd) { startAdd(); true } else false
                        },
                    )
                },
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        title, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                        color = WaterTitle, fontFamily = MorInter,
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        countText, fontSize = 18.sp,
                        color = Color(0xFF2C7590), fontFamily = MorInter,
                        modifier = Modifier.graphicsLayer {
                            scaleX = countBump.value
                            scaleY = countBump.value
                        },
                    )
                }
                Spacer(Modifier.weight(1f))
                AddWaterPill(
                    enabled = canAdd,
                    atGoal = shown >= goalSafe,
                    description = addDescription,
                    onClick = { startAdd() },
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth().height(44.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                repeat(goalSafe) { index ->
                    Box(
                        Modifier.weight(1f).height(44.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Canvas(
                            Modifier.fillMaxSize().graphicsLayer {
                                scaleX = pops[index].value
                                scaleY = pops[index].value
                            },
                        ) {
                            drawGlass(
                                level = levels[index].value,
                                wavePhase = if (reduced) 0f else wavePhase,
                                rim = if (metrics.size == DockSize.Narrow) 2.dp else 3.dp,
                                crest = metrics.waveCrest,
                            )
                        }
                        if (dropIndex == index) {
                            val p = dropProgress.value
                            val y = -34f + 54f * p
                            val alpha = when {
                                p < 0.15f -> p / 0.15f
                                p > 0.85f -> (1f - p) / 0.15f
                                else -> 1f
                            }
                            Box(
                                Modifier
                                    .offset(y = y.dp)
                                    .size(9.dp, 12.dp)
                                    .graphicsLayer { this.alpha = alpha }
                                    .background(WaterDrop, RoundedCornerShape(50)),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                footer, fontSize = 13.sp, color = WaterFooter, fontFamily = MorInter,
            )
        }
    } else {
        val padSide = metrics.waterSide
        val padTop = metrics.waterTop
        val padBottom = metrics.waterBottom
        val rowHeight = 48.dp
        val rowGap = Arrangement.spacedBy(metrics.glassGap)
        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = padSide, end = padSide, top = padTop, bottom = padBottom)
                .semantics(mergeDescendants = true) {
                    contentDescription = waterDescription
                    customActions = listOf(
                        CustomAccessibilityAction(addDescription) {
                            if (canAdd) { startAdd(); true } else false
                        },
                    )
                },
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Text(
                    title, fontSize = metrics.waterTitle, fontWeight = FontWeight.Bold,
                    color = WaterTitle, fontFamily = MorInter,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    countText, fontSize = metrics.waterCount, color = WaterCountInk,
                    fontFamily = MorInter, maxLines = 1,
                    modifier = Modifier.graphicsLayer {
                        scaleX = countBump.value
                        scaleY = countBump.value
                    },
                )
            }
            Spacer(Modifier.height(metrics.waterHeaderGap))
            Row(
                Modifier.fillMaxWidth().height(rowHeight),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = rowGap,
            ) {
                repeat(goalSafe) { index ->
                    Box(
                        Modifier.width(metrics.glassW).height(metrics.glassH),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Canvas(
                            Modifier.fillMaxSize().graphicsLayer {
                                scaleX = pops[index].value
                                scaleY = pops[index].value
                            },
                        ) {
                            drawGlass(
                                level = levels[index].value,
                                wavePhase = if (reduced) 0f else wavePhase,
                                rim = if (metrics.size == DockSize.Narrow) 2.dp else 3.dp,
                                crest = metrics.waveCrest,
                            )
                        }
                        if (dropIndex == index) {
                            val p = dropProgress.value
                            val y = -34f + 54f * p
                            val alpha = when {
                                p < 0.15f -> p / 0.15f
                                p > 0.85f -> (1f - p) / 0.15f
                                else -> 1f
                            }
                            Box(
                                Modifier
                                    .offset(y = y.dp)
                                    .size(9.dp, 12.dp)
                                    .graphicsLayer { this.alpha = alpha }
                                    .background(WaterDrop, RoundedCornerShape(50)),
                            )
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                AddWaterButton(
                    addW = metrics.addW,
                    addH = metrics.addH,
                    addRadius = metrics.addRadius,
                    alpha = if (shown >= goalSafe) 0.35f else 1f,
                    enabled = canAdd,
                    contentDescription = addDescription,
                    onClick = { startAdd() },
                )
            }
            if (metrics.showFooter) {
                Spacer(Modifier.height(14.dp))
                Text(
                    footer, fontSize = 13.sp, color = WaterFooter, fontFamily = MorInter,
                )
            }
        }
    }
}

@Composable
private fun AddWaterPill(
    enabled: Boolean,
    atGoal: Boolean,
    description: String,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by androidx.compose.animation.core.animateFloatAsState(
        if (pressed) 0.94f else 1f,
        androidx.compose.animation.core.tween(120),
        label = "waterPillPress",
    )
    Box(
        Modifier
            .height(40.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .alpha(if (atGoal) 0.35f else 1f)
            .clip(RoundedCornerShape(20.dp))
            .background(WaterAdd)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { contentDescription = description }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(R.drawable.ic_add), null,
                tint = Color(0xFFF8F4E9), modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                stringResource(R.string.home_add_water), fontFamily = MorInter,
                fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                color = Color(0xFFF8F4E9), maxLines = 1,
            )
        }
    }
}

@Composable
private fun AddWaterButton(
    addW: Dp,
    addH: Dp,
    addRadius: Dp,
    alpha: Float,
    enabled: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .size(48.dp)
            .alpha(alpha)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(addW, addH)
                .drawBehind {
                    drawRoundRect(
                        color = WaterAdd,
                        topLeft = Offset.Zero,
                        size = size,
                        cornerRadius = CornerRadius(addRadius.toPx()),
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(
                                floatArrayOf(4.dp.toPx(), 4.dp.toPx()),
                            ),
                        ),
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_dock_plus),
                contentDescription = null,
                tint = WaterAdd,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

private fun DrawScope.drawGlass(
    level: Float,
    wavePhase: Float,
    rim: androidx.compose.ui.unit.Dp,
    crest: androidx.compose.ui.unit.Dp,
) {
    val w = size.width
    val h = size.height
    val shape = Path().apply {
        moveTo(0f, 0f)
        lineTo(w, 0f)
        lineTo(w * 0.85f, h)
        lineTo(w * 0.15f, h)
        close()
    }
    clipPath(shape) {
        drawRect(WaterEmpty)
        if (level > 0f) {
            val waterTop = h * (1f - level)
            val crestPx = crest.toPx()
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(WaterTop, WaterBottom),
                    startY = waterTop,
                    endY = h,
                ),
                topLeft = Offset(0f, waterTop + crestPx / 2f),
                size = Size(w, h - waterTop - crestPx / 2f),
            )
            val wave = Path()
            val startX = -w + wavePhase * w
            wave.moveTo(startX, waterTop)
            var x = startX
            while (x < w * 2f) {
                wave.quadraticBezierTo(x + w / 4f, waterTop - crestPx / 2f, x + w / 2f, waterTop)
                wave.quadraticBezierTo(x + 3f * w / 4f, waterTop + crestPx / 2f, x + w, waterTop)
                x += w
            }
            wave.lineTo(x, waterTop + crestPx)
            wave.lineTo(startX, waterTop + crestPx)
            wave.close()
            drawPath(wave, WaterTop)
        }
        drawRect(
            color = WaterRim,
            topLeft = Offset.Zero,
            size = Size(w, rim.toPx()),
        )
    }
}
