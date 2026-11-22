package dev.mor.app.ui.home.dock

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import dev.mor.app.R

private data class Pose(
    val x: Float,
    val y: Float,
    val rot: Float,
    val alpha: Float,
    val z: Float,
)

private val TRACK = listOf(
    0.00f to Pose(0f, 0f, -6f, 1f, 3f),
    0.27f to Pose(0f, 0f, -6f, 1f, 3f),
    0.33f to Pose(-18f, -14f, -22f, 0f, 3f),
    0.34f to Pose(18f, 3f, 13f, 0f, 1f),
    0.40f to Pose(18f, 3f, 13f, 1f, 1f),
    0.60f to Pose(18f, 3f, 13f, 1f, 1f),
    0.66f to Pose(9f, 1f, 4f, 1f, 2f),
    0.94f to Pose(9f, 1f, 4f, 1f, 2f),
    1.00f to Pose(0f, 0f, -6f, 1f, 3f),
)

private val PHASE = floatArrayOf(0f, 2f / 3f, 1f / 3f)
private val STATIC = listOf(TRACK[0].second, TRACK[6].second, TRACK[4].second)

private fun poseAt(p: Float): Pose {
    val i = TRACK.indexOfLast { it.first <= p }.coerceIn(0, TRACK.lastIndex - 1)
    val (t0, a) = TRACK[i]
    val (t1, b) = TRACK[i + 1]
    val f = FastOutSlowInEasing.transform(((p - t0) / (t1 - t0)).coerceIn(0f, 1f))
    return Pose(
        lerp(a.x, b.x, f),
        lerp(a.y, b.y, f),
        lerp(a.rot, b.rot, f),
        lerp(a.alpha, b.alpha, f),
        if (f < 0.5f) a.z else b.z,
    )
}

private val DISHES = listOf(
    R.drawable.dish_thali,
    R.drawable.dish_roti_dal,
    R.drawable.dish_idli_sambar,
)

@Composable
fun PhotoStack(
    metrics: DockMetrics,
    animate: Boolean,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "photoStack")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9_000, easing = LinearEasing)),
        label = "photoProgress",
    )
    val scale = metrics.stackScale
    Box(modifier.size(metrics.stackW, metrics.stackH)) {
        DISHES.forEachIndexed { i, res ->
            val pose = if (animate) poseAt((progress + PHASE[i]) % 1f) else STATIC[i]
            Print(
                res = res,
                metrics = metrics,
                scale = scale,
                modifier = Modifier
                    .offset(metrics.printOffsetX, metrics.printOffsetY)
                    .zIndex(pose.z)
                    .graphicsLayer {
                        translationX = pose.x * scale * density
                        translationY = pose.y * scale * density
                        rotationZ = pose.rot
                        alpha = pose.alpha
                    },
            )
        }
    }
}

@Composable
private fun Print(
    res: Int,
    metrics: DockMetrics,
    scale: Float,
    modifier: Modifier,
) {
    val paper = RoundedCornerShape(metrics.printRadius)
    Box(
        modifier
            .size(metrics.printW, metrics.printH)
            .shadow(3.dp, paper)
            .background(Color(0xFFFFFDF7), paper)
            .border(1.dp, Color(0x26905A0F), paper)
            .padding(
                start = (5f * scale).dp,
                end = (5f * scale).dp,
                top = (5f * scale).dp,
                bottom = (13f * scale).dp,
            ),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(metrics.printWellRadius))
                .background(Color(0xFFF6EEDC)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(res),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(0.86f),
            )
        }
    }
}
