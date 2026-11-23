package dev.mor.app.ui

// Mor · Home background: day only. The 23 Nov handoff removes the time-of-day
// switch and every night token from the app.

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import java.time.LocalTime

val DayBackgroundBrush = Brush.verticalGradient(
    0.00f to Color(0xFFF8F5EE),
    0.55f to Color(0xFFF3E8CF),
    1.00f to Color(0xFFF1E9D6),
)

/** Colours for everything that sits directly on the background (not inside a card). */
data class HomeOnBackground(
    val dayLabel: Color,
    val greeting: Color,
    val lightStatusBarIcons: Boolean,
)

val DayOnBackground = HomeOnBackground(
    dayLabel = Color(0xFFA37419),
    greeting = Color(0xFF142027),
    lightStatusBarIcons = false,
)

/** Greeting by time of day; the theme does not change. */
fun greetingFor(now: LocalTime = LocalTime.now()): String = when {
    now >= LocalTime.of(5, 0) && now < LocalTime.of(12, 0) -> "Good morning"
    now >= LocalTime.of(12, 0) && now < LocalTime.of(17, 0) -> "Good afternoon"
    else -> "Good evening"
}

@Composable
fun HomeBackground(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().background(DayBackgroundBrush))
}
