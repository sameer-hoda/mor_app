package dev.mor.app.ui.home.dock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import dev.mor.app.R

@Composable
fun MorDock(
    night: Boolean,
    size: DockSize,
    animate: Boolean,
    onCamera: () -> Unit,
    onVoice: () -> Unit,
    onGallery: () -> Unit,
    onType: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val metrics = dockMetrics(size)
    val colors = morDockColors(night)
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val visible = lifecycleState.isAtLeast(Lifecycle.State.RESUMED)

    Box(modifier.fillMaxWidth()) {
        // Fade scrim above the dock so scrolling content disappears under it.
        Box(
            Modifier
                .fillMaxWidth()
                .height(24.dp)
                .align(Alignment.TopCenter)
                .offset(y = (-24).dp)
                .background(
                    Brush.verticalGradient(
                        listOf(colors.surface.copy(alpha = 0f), colors.surface),
                    ),
                ),
        )
        Column(
            Modifier
                .fillMaxWidth()
                .background(colors.surface)
                .navigationBarsPadding()
                .padding(
                    start = metrics.dockSide,
                    end = metrics.dockSide,
                    top = metrics.dockTop,
                    bottom = metrics.dockBottom,
                ),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(metrics.tileGap),
            ) {
                LogTile(
                    icon = painterResource(R.drawable.ic_dock_voice),
                    contentDescription = "Log by voice",
                    iconSize = metrics.iconMic,
                    gradientTop = colors.voiceTop,
                    gradientBottom = colors.voiceBottom,
                    iconTint = colors.voiceIcon,
                    metrics = metrics,
                    colors = colors,
                    onClick = onVoice,
                )
                LogTile(
                    icon = painterResource(R.drawable.ic_dock_gallery),
                    contentDescription = "Add a photo from gallery",
                    iconSize = metrics.iconGallery,
                    gradientTop = colors.galleryTop,
                    gradientBottom = colors.galleryBottom,
                    iconTint = colors.galleryIcon,
                    metrics = metrics,
                    colors = colors,
                    onClick = onGallery,
                )
                LogTile(
                    icon = painterResource(R.drawable.ic_dock_keyboard),
                    contentDescription = "Type what you ate",
                    iconSize = metrics.iconKeyboard,
                    gradientTop = colors.typeTop,
                    gradientBottom = colors.typeBottom,
                    iconTint = colors.typeIcon,
                    metrics = metrics,
                    colors = colors,
                    onClick = onType,
                )
            }
            Spacer(Modifier.height(metrics.tilesToCta))
            SnapCta(
                metrics = metrics,
                colors = colors,
                animate = animate && visible,
                onClick = onCamera,
            )
        }
    }
}
