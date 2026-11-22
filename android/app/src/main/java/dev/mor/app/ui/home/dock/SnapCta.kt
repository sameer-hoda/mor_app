package dev.mor.app.ui.home.dock

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.mor.app.R
import dev.mor.app.ui.MorInter
import kotlin.math.roundToInt

@Composable
fun SnapCta(
    metrics: DockMetrics,
    colors: MorDockColors,
    animate: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val travel by animateDpAsState(
        if (pressed) metrics.ctaPress else 0.dp,
        tween(120),
        label = "ctaPress",
    )
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(pressed) {
        if (pressed) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    val shape = RoundedCornerShape(metrics.ctaRadius)

    val sheenTransition = rememberInfiniteTransition(label = "ctaSheen")
    val sheen by sheenTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6_000, easing = LinearEasing)),
        label = "sheen",
    )

    Box(Modifier.fillMaxWidth().height(metrics.ctaHeight + metrics.ctaLip)) {
        // Solid lip + drop shadow, fixed; the body moves down when pressed.
        Box(
            Modifier
                .fillMaxWidth()
                .height(metrics.ctaHeight)
                .offset(y = metrics.ctaLip)
                .shadow(
                    elevation = if (pressed) 8.dp else 16.dp,
                    shape = shape,
                    ambientColor = colors.ctaShadow,
                    spotColor = colors.ctaShadow,
                )
                .background(Color(0xFFA6822C), shape),
        )

        Row(
            Modifier
                .fillMaxWidth()
                .height(metrics.ctaHeight)
                .offset { IntOffset(0, travel.roundToPx()) }
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFFF5DE8D),
                            Color(0xFFE8C866),
                            Color(0xFFD6B24F),
                        ),
                        startY = 0f,
                        endY = Float.POSITIVE_INFINITY,
                    ),
                )
                .border(1.dp, colors.ctaEdge, shape)
                .drawWithContent {
                    drawContent()
                    // Gloss across the top half.
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color(0x80FFFFFF), Color(0x00FFFFFF)),
                            startY = 3.dp.toPx(),
                            endY = size.height * 0.46f,
                        ),
                        topLeft = Offset(8.dp.toPx(), 3.dp.toPx()),
                        size = Size(size.width - 16.dp.toPx(), size.height * 0.46f),
                    )
                    // Moving sheen, still for 70% of the six-second loop.
                    if (animate) {
                        val p = sheen
                        val t = ((p - 0.70f) / 0.22f).coerceIn(0f, 1f)
                        val x = (-1.2f + 2.4f * t) * size.width
                        drawRect(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, Color(0x61FFFFFF), Color.Transparent),
                                startX = x,
                                endX = x + size.width * 0.35f,
                            ),
                            topLeft = Offset(0f, 0f),
                            size = size,
                        )
                    }
                    // Inner top highlight and bottom shade.
                    drawLine(
                        Color(0xB3FFFFFF),
                        Offset(0f, 1.5.dp.toPx()),
                        Offset(size.width, 1.5.dp.toPx()),
                        strokeWidth = 1.5.dp.toPx(),
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color.Transparent, Color(0x478C6214)),
                            startY = size.height * 0.58f,
                            endY = size.height,
                        ),
                        topLeft = Offset(0f, size.height * 0.58f),
                        size = Size(size.width, size.height * 0.42f),
                    )
                }
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                )
                .semantics { contentDescription = "Snap your plate, open camera" }
                .padding(start = metrics.ctaPadStart, end = metrics.ctaPadEnd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PhotoStack(metrics, animate)
            Spacer(Modifier.width(metrics.ctaGap))
            Text(
                text = "Snap your plate",
                color = Color(0xFF2A1D23),
                fontFamily = MorInter,
                fontWeight = FontWeight.Bold,
                fontSize = metrics.labelSize,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                style = TextStyle(
                    shadow = Shadow(Color(0x66FFFFFF), Offset(0f, 1f), 1f),
                ),
            )
            Spacer(Modifier.weight(1f))
            if (metrics.showShutter) {
                Icon(
                    painter = painterResource(R.drawable.ic_dock_shutter),
                    contentDescription = null,
                    tint = Color(0x612A1D23),
                    modifier = Modifier.size(metrics.shutterSize),
                )
            }
        }
    }
}
