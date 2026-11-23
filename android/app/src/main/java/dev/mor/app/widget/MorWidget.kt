package dev.mor.app.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.unit.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.RowScope
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.ContentScale
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import dev.mor.app.MainActivity
import dev.mor.app.R
import dev.mor.app.data.relevantSlot
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

class MorWidget : GlanceAppWidget() {
    companion object {
        val COMPACT = DpSize(180.dp, 110.dp)
        val REGULAR = DpSize(250.dp, 110.dp)
        val EXPANDED = DpSize(250.dp, 180.dp)
    }

    override val sizeMode = SizeMode.Responsive(setOf(COMPACT, REGULAR, EXPANDED))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snap = WidgetCache.load(context)
        provideContent { Content(context, snap) }
    }

    @Composable
    private fun Content(ctx: Context, s: WidgetSnapshot?) {
        val size = LocalSize.current
        val expanded = size.height >= 180.dp
        val compact = !expanded && size.width < 250.dp
        val state = stateFor(s)
        val cameraRoute = "camera?slot=${relevantSlot(s?.mealTimes)}"

        Box(
            GlanceModifier.fillMaxSize()
                .background(ImageProvider(R.drawable.widget_w3_bg))
                .appWidgetBackground()
                .padding(14.dp)
                .clickable(open(ctx, "home")),
        ) {
            when {
                expanded -> Expanded(ctx, s, state, cameraRoute)
                compact -> Compact(ctx, s, state, cameraRoute)
                else -> Regular(ctx, s, state, cameraRoute)
            }
        }
    }

    private fun stateFor(s: WidgetSnapshot?): WidgetState {
        if (s == null) return WidgetState.NO_DATA
        if (!s.onboarded) return WidgetState.SIGNED_OUT
        if (s.date != LocalDate.now().toString() || s.kcalEaten <= 0.0) return WidgetState.EMPTY
        if (s.kcalEaten > s.kcalTarget) return WidgetState.OVER
        return WidgetState.NORMAL
    }

    private enum class WidgetState { NORMAL, EMPTY, OVER, SIGNED_OUT, NO_DATA }

    private fun title(ctx: Context, s: WidgetSnapshot?, state: WidgetState): String = when (state) {
        WidgetState.NO_DATA -> ctx.getString(R.string.widget_no_data_title)
        WidgetState.SIGNED_OUT -> ctx.getString(R.string.widget_signed_out_title)
        WidgetState.EMPTY -> fmt(s?.kcalTarget ?: 0.0)
        WidgetState.OVER -> ctx.getString(R.string.widget_over, fmt((s?.kcalEaten ?: 0.0) - (s?.kcalTarget ?: 0.0)))
        WidgetState.NORMAL -> fmt((s?.kcalTarget ?: 0.0) - (s?.kcalEaten ?: 0.0))
    }

    private fun unit(ctx: Context, s: WidgetSnapshot?, state: WidgetState): String = when (state) {
        WidgetState.NO_DATA -> ctx.getString(R.string.widget_no_data_sub)
        WidgetState.SIGNED_OUT -> ctx.getString(R.string.widget_signed_out_sub)
        WidgetState.EMPTY -> ctx.getString(R.string.widget_kcal_left_empty)
        WidgetState.OVER -> ctx.getString(
            R.string.widget_eaten_of,
            fmt(s?.kcalEaten ?: 0.0),
            fmt(s?.kcalTarget ?: 0.0),
        )
        WidgetState.NORMAL -> ctx.getString(R.string.widget_kcal_left)
    }

    private fun showDials(state: WidgetState): Boolean =
        state == WidgetState.NORMAL || state == WidgetState.EMPTY || state == WidgetState.OVER

    @Composable
    private fun Regular(ctx: Context, s: WidgetSnapshot?, state: WidgetState, cameraRoute: String) {
        Row(GlanceModifier.fillMaxSize()) {
            Column(GlanceModifier.defaultWeight().fillMaxHeight()) {
                KcalLine(ctx, s, state)
                Spacer(GlanceModifier.height(12.dp))
                if (showDials(state)) Dials(ctx, s)
            }
            SnapTile(ctx, cameraRoute)
        }
    }

    @Composable
    private fun Compact(ctx: Context, s: WidgetSnapshot?, state: WidgetState, cameraRoute: String) {
        Row(GlanceModifier.fillMaxSize()) {
            Column(GlanceModifier.defaultWeight().fillMaxHeight()) {
                KcalLine(ctx, s, state)
                Spacer(GlanceModifier.height(10.dp))
                if (showDials(state)) Dials(ctx, s, gap = 12)
            }
            SnapCircle(ctx, cameraRoute)
        }
    }

    @Composable
    private fun Expanded(ctx: Context, s: WidgetSnapshot?, state: WidgetState, cameraRoute: String) {
        Column(GlanceModifier.fillMaxSize()) {
            Row(GlanceModifier.fillMaxWidth().defaultWeight()) {
                Column(GlanceModifier.defaultWeight().fillMaxHeight()) {
                    KcalLine(ctx, s, state)
                    Spacer(GlanceModifier.height(12.dp))
                    if (showDials(state)) Dials(ctx, s)
                }
                SnapTile(ctx, cameraRoute)
            }
            if (showDials(state) && s != null) {
                Spacer(GlanceModifier.height(12.dp))
                Box(GlanceModifier.fillMaxWidth().height(1.dp).background(ColorProvider(Color(0xFFE4DBC8)))) {}
                Spacer(GlanceModifier.height(12.dp))
                WaterRow(ctx, s)
            }
        }
    }

    @Composable
    private fun KcalLine(ctx: Context, s: WidgetSnapshot?, state: WidgetState) {
        Column {
            Text(
                text = title(ctx, s, state),
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(Color(0xFF12363C)),
                    fontSize = 32.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Normal,
                ),
            )
            Spacer(GlanceModifier.height(3.dp))
            Text(
                text = unit(ctx, s, state),
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(Color(0xFF5B5246)),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Normal,
                ),
            )
        }
    }

    @Composable
    private fun Dials(ctx: Context, s: WidgetSnapshot?, gap: Int = 14) {
        val tracks = Color(0xFFE7DFCC).value.toInt()
        Row(GlanceModifier.fillMaxWidth()) {
            Dial(
                ctx,
                s?.pE ?: 0.0,
                s?.pG ?: 0.0,
                Color(0xFF3E5F8A),
                tracks,
                R.string.widget_macro_protein,
            )
            Spacer(GlanceModifier.width(gap.dp))
            Dial(
                ctx,
                s?.cE ?: 0.0,
                s?.cG ?: 0.0,
                Color(0xFFC9A227),
                tracks,
                R.string.widget_macro_carbs,
            )
            Spacer(GlanceModifier.width(gap.dp))
            Dial(
                ctx,
                s?.fE ?: 0.0,
                s?.fG ?: 0.0,
                Color(0xFF1D6F64),
                tracks,
                R.string.widget_macro_fat,
            )
        }
    }

    @Composable
    private fun RowScope.Dial(
        ctx: Context,
        eaten: Double,
        goal: Double,
        color: Color,
        track: Int,
        label: Int,
    ) {
        val fraction = if (goal > 0.0) (eaten / goal).coerceIn(0.0, 1.0).toFloat() else 0f
        Column(
            GlanceModifier.defaultWeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                provider = ImageProvider(WidgetBitmaps.dial(ctx, fraction, color.value.toInt(), track)),
                contentDescription = null,
                modifier = GlanceModifier.size(48.dp),
            )
            Spacer(GlanceModifier.height(3.dp))
            Text(
                text = ctx.getString(R.string.widget_macro_value, eaten.toInt(), goal.toInt()),
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(Color(0xFF5B5246)),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Normal,
                ),
            )
            Text(
                text = ctx.getString(label),
                maxLines = 1,
                style = TextStyle(
                    color = ColorProvider(color),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
        }
    }

    @Composable
    private fun SnapTile(ctx: Context, cameraRoute: String) {
        Box(
            GlanceModifier.width(96.dp).fillMaxHeight()
                .background(ImageProvider(R.drawable.widget_snap_bg))
                .clickable(open(ctx, cameraRoute)),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    provider = ImageProvider(R.drawable.widget_print_stack),
                    contentDescription = null,
                    modifier = GlanceModifier.size(62.dp, 58.dp),
                    contentScale = ContentScale.Fit,
                )
                Spacer(GlanceModifier.height(8.dp))
                Text(
                    text = ctx.getString(R.string.widget_snap),
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF2A1D23)),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
    }

    @Composable
    private fun SnapCircle(ctx: Context, cameraRoute: String) {
        Box(
            GlanceModifier.size(48.dp)
                .background(ImageProvider(R.drawable.widget_snap_circle_bg))
                .clickable(open(ctx, cameraRoute)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                provider = ImageProvider(R.drawable.ic_widget_camera),
                contentDescription = null,
                modifier = GlanceModifier.size(20.dp),
            )
        }
    }

    @Composable
    private fun WaterRow(ctx: Context, s: WidgetSnapshot) {
        Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = ctx.getString(R.string.widget_water, s.water, s.waterGoal),
                style = TextStyle(
                    color = ColorProvider(Color(0xFF2F5D62)),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(GlanceModifier.defaultWeight())
            Image(
                provider = ImageProvider(
                    WidgetBitmaps.glasses(
                        ctx,
                        s.water,
                        s.waterGoal,
                        Color(0xFFDCE2D8).value.toInt(),
                        Color(0xFFC7CFC4).value.toInt(),
                    ),
                ),
                contentDescription = null,
                modifier = GlanceModifier.height(25.dp),
            )
        }
    }

    private fun open(ctx: Context, route: String) = actionStartActivity(
        Intent(ctx, MainActivity::class.java)
            .putExtra("mor_route", route)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
    )

    private fun fmt(value: Double): String =
        NumberFormat.getIntegerInstance(Locale("en", "IN")).format(kotlin.math.round(value).toLong())
}
