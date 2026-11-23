package dev.mor.app.ui

import android.Manifest
import dev.mor.app.widget.MorWidgetReceiver
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.Lifecycle
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.DisposableEffect
import android.content.ComponentName
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import dev.mor.app.LaunchState
import dev.mor.app.R
import dev.mor.app.data.AppVm
import dev.mor.app.data.Insights
import dev.mor.app.data.Notif
import dev.mor.app.data.Profile
import dev.mor.app.data.friendlyErr
import dev.mor.app.data.relevantSlot
import dev.mor.app.ui.home.KcalRing
import dev.mor.app.ui.home.dock.DockMetrics
import dev.mor.app.ui.home.dock.DockSize
import dev.mor.app.ui.home.dock.MorDock
import dev.mor.app.ui.home.dock.dockMetrics
import dev.mor.app.ui.home.dock.dockSizeFor
import dev.mor.app.ui.home.water.WaterLayout
import dev.mor.app.ui.home.water.WaterTracker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Phase 2 Home (integration kit MASTER-PROMPT Part A) + overlays:
 * trends sheet (Part C), notifications sheet, and the full-screen Profile
 * (Part B) circle-revealing from the avatar. The Add-meal M1 sheet stays in
 * Home.kt (AddSheet). Kit screens use the approved preview stacks (Part F):
 * sans = system default family, serif = FontFamily.Serif.
 */

// ---------- Part F tokens (app.html :root) ----------

val H2Teal = Color(0xFF0F5560)
val H2Ink = Color(0xFF0B3A42)
val H2Ink2 = Color(0xFF2C4549)
val H2Muted = Color(0xFF4A5C5E)
val H2Mute2 = Color(0xFF6B6A5A)
val H2Gold = Color(0xFFE0A22E)
val H2GoldPlus = Color(0xFFF1C565)
val H2Water = Color(0xFFD6ECF1)
val H2WaterInk = Color(0xFF0B4A60)
val H2WaterIcon = Color(0xFF0B5A73)
val H2WaterSeg = Color(0xFF3A8EA0)
val H2Cream = Color(0xFFF6EFDC)
val H2Cream2 = Color(0xFFFFFAF0)
val H2Cream3 = Color(0xFFFBF5E6)
val H2Mint = Color(0xFFE4F0EE)
val H2Badge = Color(0xFFB5321D)
val H2Line = Color(0x240F5560)      // rgba(15,85,96,.14)
val H2Hair = Color(0x1A0F5560)      // rgba(15,85,96,.1)
val H2Border = Color(0x330F5560)    // rgba(15,85,96,.2)
val H2Track = Color(0x120F5560)     // rgba(15,85,96,.07)
val H2IconBtnBg = Color(0xD9FFFCF3) // rgba(255,252,243,.85)
val H2BubbleBg = Color(0xF0FFFCF3)  // rgba(255,252,243,.94)
val H2TrackerBg = Color(0xE0FBF6E6) // rgba(251,246,230,.88)
val H2WeekBg = Color(0xE6FBF6E6)    // rgba(251,246,230,.9)
val H2WaterBorder = Color(0xFF8CC3D1)
val H2WaterEmpty = Color(0x333A8EA0) // rgba(58,142,160,.2)
val H2QaBg = Color(0xFFFFF8E6)
val H2GoalLbl = Color(0xFFA37419)
val H2DetailBg = Color(0x24E0A22E)  // rgba(224,162,46,.14)
val H2Danger = Color(0xFF9A2A20)
val H2Ease = CubicBezierEasing(0.2f, 0.75f, 0.2f, 1f)
val H2OutCubic = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f)
val H2RevealEase = CubicBezierEasing(0.3f, 1.08f, 0.4f, 1f)

private val h2NumberFormat = java.text.NumberFormat.getIntegerInstance(Locale("en", "IN"))

/** 1,900-style grouping exactly as the preview renders it (en-IN). */
fun h2fmt(n: Double): String = h2NumberFormat.format(kotlin.math.round(n).toLong())

@Composable
private fun h2ScreenW(): Int {
    val cfg = LocalConfiguration.current
    return cfg.screenWidthDp.takeIf { it > 0 } ?: 360
}

/** Press scale 0.94 (Part F) driven off the caller's interaction source. */
@Composable
private fun h2PressScale(inter: MutableInteractionSource): Float {
    val pressed by inter.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.94f else 1f,
        spring(dampingRatio = 0.6f, stiffness = 900f),
        label = "h2press",
    )
    return scale
}

@Composable
internal fun H2Grab() {
    Box(
        Modifier
            .padding(top = 10.dp, bottom = 4.dp)
            .size(40.dp, 4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Color(0x400F5560)),
    )
}

// ---------- Part A: HOME ----------

@Composable
fun HomeScreen2(nav: NavController, vm: AppVm) {
    val home by vm.home.collectAsState()
    val profile by vm.profile.collectAsState()
    LaunchedEffect(Unit) {
        vm.refreshProfile()
        vm.refreshHome()
    }
    LaunchedEffect(home, profile) {
        if (home != null && profile != null) LaunchState.destinationReady.value = true
    }

    var trendsOpen by remember { mutableStateOf(false) }
    var notesOpen by remember { mutableStateOf(false) }
    var profileOpen by remember { mutableStateOf(false) }
    var avatarCenter by remember { mutableStateOf(Offset(297f, 58f)) }
    val scope = rememberCoroutineScope()

    if (home == null || profile == null) {
        Box(Modifier.fillMaxSize().background(H2Cream), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = H2Teal)
        }
        return
    }
    val h = home!!
    val p = profile!!
    val nowHour = java.time.LocalTime.now().hour
    val behindWater = nowHour in 14..20 && h.water < h.water_goal
    val neeluAnim = when {
        h.state == "night" -> "sleep"
        h.kcal_eaten <= 0.0 -> "hungry"
        h.kcal_eaten > h.kcal_target -> "think"
        h.state == "goal" -> "dance"
        else -> "wave"
    }
    val slot = relevantSlot(p.meal_times)
    val reduced = rememberReducedMotion()
    val pendingRoute by LaunchState.pendingRoute.collectAsState()
    LaunchedEffect(pendingRoute) {
        val route = pendingRoute ?: return@LaunchedEffect
        if (route.startsWith("camera?")) nav.navigate(route)
        LaunchState.pendingRoute.value = null
    }

    var weekFlags by remember { mutableStateOf<List<Boolean?>?>(null) }
    LaunchedEffect(h.streak, h.date) {
        scope.launch(Dispatchers.IO) {
            val flags: List<Boolean?>? = try {
                val s = vm.api().streak()
                val byDate = s.days.associateBy { it.date }
                val monday = LocalDate.now()
                    .with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                (0..6).map { i -> byDate[monday.plusDays(i.toLong()).toString()]?.lit }
            } catch (_: Exception) { null }
            withContext(Dispatchers.Main) { weekFlags = flags }
        }
    }

    MorScreen(dark = false, background = { HomeBackground() }) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val dockSize = dockSizeFor(maxWidth.value.roundToInt(), maxHeight.value.roundToInt())
            val dock = dockMetrics(dockSize)
            val dockClearance = dock.totalHeight - dock.dockTop + 16.dp
            Column(Modifier.fillMaxSize()) {
                H1Header(
                    h = h,
                    onProfile = { profileOpen = true },
                    onNotes = { notesOpen = true },
                    onAvatar = { avatarCenter = it },
                )
                BoxWithConstraints(
                    Modifier.weight(1f).fillMaxWidth().padding(bottom = dockClearance)
                ) {
                    val viewportHeight = maxHeight
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = viewportHeight),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            TodayCard(h, neeluAnim, behindWater, dock, vm)
                            Column {
                                NotificationNudgeRow()
                                QuietStreak(h, weekFlags) { trendsOpen = true }
                            }
                        }
                    }
                }
            }

            MorDock(
                size = dockSize,
                animate = !reduced,
                onCamera = {
                    ScanState.next = false
                    nav.navigate("camera?slot=$slot")
                },
                onVoice = { nav.navigate("nextlog?slot=$slot&mode=voice") },
                onGallery = {
                    ScanState.next = false
                    nav.navigate("camera?slot=$slot&gallery=1")
                },
                onType = { nav.navigate("nextlog?slot=$slot&mode=text") },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        if (trendsOpen) TrendsSheet(h, vm) { trendsOpen = false }
        if (notesOpen) NotesSheet(nav, vm) { notesOpen = false }
        ProfileOverlay(profileOpen, avatarCenter, nav, vm, h, p) { profileOpen = false }
    }
}

private fun moodLine(h: dev.mor.app.data.Home): Int? = when {
    h.kcal_eaten <= 0.0 -> null
    h.kcal_eaten > h.kcal_target -> R.string.home_mood_over
    else -> R.string.home_mood_on_track
}

@Composable
private fun H1Header(
    h: dev.mor.app.data.Home,
    onProfile: () -> Unit,
    onNotes: () -> Unit,
    onAvatar: (Offset) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    LocalDate.now().dayOfWeek
                        .getDisplayName(java.time.format.TextStyle.FULL, Locale.ENGLISH).uppercase(),
                    fontSize = 11.sp,
                    letterSpacing = 1.76.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFA37419),
                    fontFamily = MorInter,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    greetingFor(),
                    fontSize = 27.sp,
                    lineHeight = 31.sp,
                    color = Color(0xFF142027),
                    fontFamily = Newsreader,
                )
                moodLine(h)?.let { mood ->
                    Spacer(Modifier.height(2.dp))
                    Text(
                        stringResource(mood),
                        fontSize = 15.sp,
                        fontStyle = FontStyle.Italic,
                        color = Color(0xFF142027).copy(alpha = 0.78f),
                        fontFamily = Newsreader,
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                H1CircleButton(
                    R.drawable.ic_person_line,
                    stringResource(R.string.home_cd_profile),
                    onProfile,
                    onAvatar,
                )
                Box {
                    H1CircleButton(
                        R.drawable.ic_bell,
                        if (h.unread > 0) "Notifications, ${h.unread} unread"
                        else stringResource(R.string.home_cd_notifications),
                        onNotes,
                        null,
                    )
                    if (h.unread > 0) UnreadBadge(h.unread, Modifier.align(Alignment.TopEnd))
                }
            }
        }
    }
}

@Composable
private fun H1CircleButton(
    icon: Int,
    description: String,
    onClick: () -> Unit,
    onPosition: ((Offset) -> Unit)?,
) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .border(1.5.dp, Color(0x40142027), CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description }
            .then(
                if (onPosition != null) {
                    Modifier.onGloballyPositioned { onPosition(it.boundsInRoot().center) }
                } else Modifier,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(icon), null,
            tint = Color(0xFF142027),
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun TodayCard(
    h: dev.mor.app.data.Home,
    neeluAnim: String,
    behindWater: Boolean,
    metrics: DockMetrics,
    vm: AppVm,
) {
    val reduced = rememberReducedMotion()
    val over = h.kcal_eaten > h.kcal_target
    val big = if (over) h.kcal_eaten - h.kcal_target else h.kcal_left
    val bigSize = if (LocalConfiguration.current.fontScale > 1.15f) 40.sp else 46.sp
    val shape = RoundedCornerShape(28.dp)

    Box(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 18.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .shadow(
                    8.dp,
                    shape,
                    ambientColor = Color(0x146E501E),
                    spotColor = Color(0x146E501E),
                )
                .background(Color(0xFFFFFBF3), shape)
                .border(1.dp, Color(0xFFE8DCC6), shape)
                .padding(20.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                KcalRing(h.kcal_eaten, h.kcal_target) {
                    HomeNeelu(
                        68.dp,
                        waddle = behindWater,
                        sleepy = neeluAnim == "sleep",
                        modifier = Modifier.offset(y = 2.dp),
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        h2fmt(big),
                        fontSize = bigSize,
                        lineHeight = (bigSize.value * 0.95f).sp,
                        letterSpacing = (-0.01f * bigSize.value).sp,
                        fontWeight = FontWeight.Medium,
                        color = if (over) Color(0xFF8A3F1F) else Color(0xFF12363C),
                        fontFamily = Newsreader,
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        stringResource(if (over) R.string.home_kcal_over else R.string.home_kcal_left),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF2F5D62),
                        fontFamily = MorInter,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (h.kcal_eaten <= 0.0) {
                            stringResource(R.string.home_nothing_logged)
                        } else {
                            stringResource(
                                R.string.home_eaten_of,
                                h2fmt(h.kcal_eaten),
                                h2fmt(h.kcal_target),
                            )
                        },
                        fontSize = 13.sp,
                        color = Color(0xFF6B5E4E),
                        fontFamily = MorInter,
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            H1Divider()
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                MacroColumn(
                    R.string.home_macro_protein,
                    h.macros.eaten.protein_g,
                    h.macros.goal.protein_g,
                    Color(0xFF3E5F8A),
                    Modifier.weight(1f),
                )
                MacroColumn(
                    R.string.home_macro_carbs,
                    h.macros.eaten.carbs_g,
                    h.macros.goal.carbs_g,
                    Color(0xFFC9A227),
                    Modifier.weight(1f),
                )
                MacroColumn(
                    R.string.home_macro_fat,
                    h.macros.eaten.fat_g,
                    h.macros.goal.fat_g,
                    Color(0xFF1D6F64),
                    Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(18.dp))
            H1Divider()
            Spacer(Modifier.height(18.dp))
            WaterTracker(
                count = h.water,
                goal = h.water_goal,
                mlPerGlass = 250,
                metrics = metrics,
                layout = WaterLayout.TodayCard,
                reduced = reduced,
                onAdd = {
                    try {
                        val j = vm.api().water(mapOf("delta" to 1))
                        vm.refreshHome()
                        j.glasses
                    } catch (e: Exception) {
                        null
                    }
                },
                onFailure = { vm.showSnack("Couldn't save water. Try again.", true) },
            )
        }
    }
}

@Composable
private fun H1Divider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE4DBC8)))
}

@Composable
private fun MacroColumn(
    label: Int,
    eaten: Double,
    goal: Double,
    color: Color,
    modifier: Modifier,
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            stringResource(label),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
            fontFamily = MorInter,
        )
        Spacer(Modifier.height(4.dp))
        val raw = stringResource(R.string.home_macro_value, eaten.roundToInt(), goal.roundToInt())
        val cut = raw.indexOf(" / ").let { if (it < 0) raw.length else it }
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFF1F1A14))) {
                    append(raw.substring(0, cut))
                }
                append(raw.substring(cut))
            },
            fontSize = 14.sp,
            color = Color(0xFF5B5246),
            fontFamily = MorInter,
        )
        Spacer(Modifier.height(7.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFFE7DFCC)),
        ) {
            val fraction = if (goal > 0.0) (eaten / goal).coerceIn(0.0, 1.0).toFloat() else 0f
            Box(
                Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .background(color),
            )
        }
    }
}

@Composable
private fun QuietStreak(
    h: dev.mor.app.data.Home,
    weekFlags: List<Boolean?>?,
    onOpen: () -> Unit,
) {
    val todayIdx = (LocalDate.now().dayOfWeek.value + 6) % 7
    val loggedToday = h.meals.values.any { it.logged }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 16.dp)
            .clickable(onClick = onOpen),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            pluralStringResource(R.plurals.home_streak_days, h.streak, h.streak),
            fontSize = 13.sp,
            color = Color(0xFF142027),
            fontFamily = MorInter,
        )
        Spacer(Modifier.weight(1f))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            (0..6).forEach { i ->
                val flag = weekFlags?.getOrNull(i)
                val today = i == todayIdx
                val done = if (today && flag == null) loggedToday else flag == true
                Box(
                    Modifier.size(if (today) 10.dp else 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        done -> Box(
                            Modifier.fillMaxSize().clip(CircleShape).background(Color(0xFF0F5560)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_tick), null,
                                tint = Color.White, modifier = Modifier.size(if (today) 11.dp else 8.dp),
                            )
                        }
                        today -> Box(Modifier.fillMaxSize().border(1.5.dp, Color(0xFFA37419), CircleShape))
                        else -> Box(Modifier.fillMaxSize().clip(CircleShape).background(Color(0x4D142027)))
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Text(
            stringResource(R.string.home_trends),
            fontSize = 13.sp,
            color = Color(0xFF0F5560),
            fontFamily = MorInter,
        )
    }
}

/**
 * 07-plan-ready-flow item 5 — the only place reminders get offered after the
 * "Remind you at mealtimes?" screen was removed. Shows after the first logged
 * meal while reminders are off. Turn on asks for POST_NOTIFICATIONS on API 33+
 * and then enables them (denied → a note with a link to system Settings);
 * Not now hides the card for 3 days, and it never comes back after 2 dismissals.
 */
@Composable
private fun ReminderNudgeCard(vm: AppVm, p: dev.mor.app.data.Profile) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("mor", Context.MODE_PRIVATE) }
    var gone by remember { mutableStateOf(false) }
    var denied by remember { mutableStateOf(false) }
    val eligible = remember {
        prefs.getInt("v2_rcard_count", 0) < 2 &&
            System.currentTimeMillis() >= prefs.getLong("v2_rcard_hidden_until", 0L)
    }
    val perm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            vm.saveProfile(mapOf("reminders_on" to true))
            gone = true
        } else {
            denied = true
        }
    }

    fun dismiss() {
        prefs.edit()
            .putInt("v2_rcard_count", prefs.getInt("v2_rcard_count", 0) + 1)
            .putLong("v2_rcard_hidden_until", System.currentTimeMillis() + 3L * 24 * 60 * 60 * 1000)
            .apply()
        gone = true
    }

    fun turnOn() {
        val hasIt = ContextCompat.checkSelfPermission(
            ctx, Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (hasIt || Build.VERSION.SDK_INT < 33) {
            vm.saveProfile(mapOf("reminders_on" to true))
            gone = true
        } else {
            perm.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    if (gone || !eligible) return

    val times = p.meal_times.orEmpty().values.sorted()
    val body = "We'll remind you at " + when (times.size) {
        0 -> "your meal times"
        1 -> times[0]
        2 -> "${times[0]} and ${times[1]}"
        else -> times.dropLast(1).joinToString(", ") + " and " + times.last()
    } + "."

    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 10.dp)
            .clip(RoundedCornerShape(MorShape.Card))
            .background(MorColor.Card)
            .border(1.dp, MorColor.CardBorder, RoundedCornerShape(MorShape.Card))
            .padding(14.dp, 13.dp),
    ) {
        if (denied) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NeeluBitmap("thinking", Modifier.size(30.dp), contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text(
                    "Notifications are off for Mor. You can turn them on in Settings.",
                    fontSize = 13.sp, lineHeight = 18.sp, color = H2Ink,
                    fontFamily = FontFamily.Default,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "Settings", fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    color = H2Teal, fontFamily = FontFamily.Default,
                    modifier = Modifier
                        .clickable {
                            ctx.startActivity(
                                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                    .putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName),
                            )
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                )
                Text(
                    "Got it", fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    color = H2Mute2, fontFamily = FontFamily.Default,
                    modifier = Modifier
                        .clickable { dismiss() }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                )
            }
        } else {
            Column {
                Row {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Want a nudge at your meal times?",
                            fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                            color = H2Ink, fontFamily = FontFamily.Default,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            body, fontSize = 12.5.sp, lineHeight = 17.sp,
                            color = H2Mute2, fontFamily = FontFamily.Default,
                        )
                    }
                    NeeluBitmap("wave", Modifier.size(30.dp), contentDescription = null)
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MorColor.Maroon)
                            .clickable {
                                MorSound.ensure(ctx)
                                MorSound.select(0)
                                turnOn()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "Turn on", fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                            color = MorColor.CreamText, fontFamily = FontFamily.Default,
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(
                        "Not now", fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        color = H2Mute2, fontFamily = FontFamily.Default,
                        modifier = Modifier
                            .clickable {
                                MorSound.ensure(ctx)
                                MorSound.select(1)
                                dismiss()
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}
/** Red badge, 20 tall, overhanging the bell circle, never clipped (A2). */
@Composable
private fun UnreadBadge(count: Int, modifier: Modifier) {
    Box(
        modifier
            .offset(x = 4.dp, y = (-5).dp)
            .height(20.dp)
            .widthIn(min = 20.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFB0473B))
            .border(2.dp, Color(0xFFF8F5EE), RoundedCornerShape(10.dp))
            .padding(horizontal = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            if (count > 9) "9+" else "$count",
            fontSize = 11.5.sp, fontWeight = FontWeight.Bold,
            color = Color.White, fontFamily = FontFamily.Default, maxLines = 1,
        )
    }
}

/**
 * Item 18 (proposed starting behaviours, open to adjustment): the perched
 * peacock from the pack artwork sits directly on the UI - no frame - with a
 * slow breathing bob and a soft contact shadow. Behind on water by afternoon
 * she waddles (a small tilt+bob per step); late evening with nothing logged
 * she settles. Whole-artwork motion only: an articulated walk rig is an art
 * task and is not claimed here.
 */
@Composable
private fun HomeNeelu(
    size: androidx.compose.ui.unit.Dp,
    waddle: Boolean,
    sleepy: Boolean,
    modifier: Modifier = Modifier,
) {
    val reduced = rememberReducedMotion()
    val inf = rememberInfiniteTransition(label = "homeNeelu")
    val phase by inf.animateFloat(
        0f, 1f,
        infiniteRepeatable(
            tween(if (sleepy) 4200 else 2800, easing = H2OutCubic),
            androidx.compose.animation.core.RepeatMode.Reverse,
        ),
        label = "bob",
    )
    val tilt by inf.animateFloat(
        -3f, 3f,
        infiniteRepeatable(tween(520, easing = LinearEasing), androidx.compose.animation.core.RepeatMode.Reverse),
        label = "tilt",
    )
    val shadow by inf.animateFloat(
        0.12f, 0.18f,
        infiniteRepeatable(tween(2800, easing = H2OutCubic), androidx.compose.animation.core.RepeatMode.Reverse),
        label = "shadow",
    )
    val bobY = if (reduced) 0f else if (sleepy) -1.5f * phase else -3f * phase
    Box(modifier.size(size), contentAlignment = Alignment.BottomCenter) {
        Canvas(
            Modifier.align(Alignment.BottomCenter)
                .size(width = size * 0.62f, height = 9.dp)
                .offset(y = 2.dp),
        ) {
            drawOval(Color(0x33140C08).copy(alpha = if (reduced) 0.15f else shadow))
        }
        Image(
            painterResource(R.drawable.neelu_cut), "Neelu",
            Modifier.fillMaxSize().graphicsLayer {
                translationY = bobY.dp.toPx()
                rotationZ = if (waddle && !reduced) tilt else 0f
                alpha = if (sleepy) 0.85f else 1f
            },
            contentScale = ContentScale.Fit,
        )
    }
}

/** Section 5.1 (D5 A): permanent notification nudge row above the streak. */
@Composable
private fun NotificationNudgeRow() {
    val ctx = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val prefs = remember { ctx.getSharedPreferences("mor", Context.MODE_PRIVATE) }
    var version by remember { mutableIntStateOf(0) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) version++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val granted = version.let {
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }
    if (granted) return

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { version++ }

    fun openSettings() {
        runCatching {
            ctx.startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName),
            )
        }
    }

    fun turnOn() {
        val asked = prefs.getBoolean("perm_asked_notif", false)
        val act = ctx as? android.app.Activity
        if (asked && act != null &&
            !androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(
                act, Manifest.permission.POST_NOTIFICATIONS,
            )
        ) {
            openSettings()
        } else {
            prefs.edit().putBoolean("perm_asked_notif", true).apply()
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(top = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFBF7EE))
            .border(1.dp, Color(0xFFE3D9C6), RoundedCornerShape(16.dp))
            .padding(start = 16.dp, end = 14.dp, top = 14.dp, bottom = 14.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Meal nudges are off. Turn on, button"
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFD8B75A)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(R.drawable.ic_bell_off), null,
                tint = Color(0xFF2A2712), modifier = Modifier.size(18.dp),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                "Meal nudges are off", fontFamily = MorInter, fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold, color = Color(0xFF292C29),
            )
            Spacer(Modifier.height(3.dp))
            Text(
                "Turn on so Neelu can remind you to log.",
                fontFamily = MorInter, fontSize = 14.sp, lineHeight = 19.sp,
                color = Color(0xFF53564E),
            )
        }
        Box(
            Modifier
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF2F5D62))
                .clickable(onClick = ::turnOn)
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "Turn on", fontFamily = MorInter, fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold, color = Color(0xFFF8F4E9),
            )
        }
    }
}

/**
 * Issues 14/16/17 (settled): Home mock C. One quiet rotating permission row,
 * placed just above the weekly streak card, in this order: notifications,
 * camera, microphone, rate. Wording is the build's proposal (not approved).
 * A denied permission moves on for the session and may return next launch.
 */
@Composable
private fun PermissionRow(
    vm: AppVm,
    p: dev.mor.app.data.Profile,
    litDays14: Int?,
) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("mor", Context.MODE_PRIVATE) }
    val lifecycleOwner = LocalLifecycleOwner.current
    var version by remember { mutableIntStateOf(0) }
    var rateDone by remember { mutableStateOf(prefs.getBoolean("perm_row_done_rate", false)) }
    var skip by remember { mutableStateOf(setOf<String>()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) version++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun granted(perm: String) = ContextCompat.checkSelfPermission(ctx, perm) ==
        PackageManager.PERMISSION_GRANTED

    val now = System.currentTimeMillis()
    val widgetSnooze = prefs.getLong("prompt_widget_snooze_until", 0L)
    val widgetDismiss = prefs.getInt("prompt_widget_dismiss_count", 0)
    val rateSnooze = prefs.getLong("prompt_rate_snooze_until", 0L)
    val appWidgetManager = remember { AppWidgetManager.getInstance(ctx) }
    val widgetProvider = remember { ComponentName(ctx, MorWidgetReceiver::class.java) }
    val widgetSupported = Build.VERSION.SDK_INT >= 26 && appWidgetManager.isRequestPinAppWidgetSupported()
    val widgetPlaced = Build.VERSION.SDK_INT >= 26 &&
        appWidgetManager.getAppWidgetIds(widgetProvider).isNotEmpty()

    val notifNeeded = version.let {
        Build.VERSION.SDK_INT >= 33 && !granted(Manifest.permission.POST_NOTIFICATIONS)
    }
    val camNeeded = version.let { !granted(Manifest.permission.CAMERA) }
    val micNeeded = version.let { !granted(Manifest.permission.RECORD_AUDIO) }
    val widgetNeeded = widgetSupported && !widgetPlaced &&
        litDays14 != null && litDays14 >= 3 &&
        widgetDismiss < 2 && now >= widgetSnooze
    val rateNeeded = !rateDone && now >= rateSnooze

    val state = when {
        notifNeeded && "notif" !in skip -> "notif"
        camNeeded && "camera" !in skip -> "camera"
        micNeeded && "mic" !in skip -> "mic"
        widgetNeeded && "widget" !in skip -> "widget"
        rateNeeded && "rate" !in skip -> "rate"
        else -> null
    } ?: return

    val titleRes: Int
    val subRes: Int
    val actionRes: Int
    val iconRes: Int
    when (state) {
        "notif" -> {
            titleRes = R.string.prompt_notif_title
            subRes = R.string.prompt_notif_sub
            actionRes = R.string.prompt_allow
            iconRes = R.drawable.ic_bell
        }
        "camera" -> {
            titleRes = R.string.prompt_camera_title
            subRes = R.string.prompt_camera_sub
            actionRes = R.string.prompt_allow
            iconRes = R.drawable.ic_scan_camera
        }
        "mic" -> {
            titleRes = R.string.prompt_mic_title
            subRes = R.string.prompt_mic_sub
            actionRes = R.string.prompt_allow
            iconRes = R.drawable.ic_mic
        }
        "widget" -> {
            titleRes = R.string.prompt_widget_title
            subRes = R.string.prompt_widget_sub
            actionRes = R.string.prompt_add
            iconRes = R.drawable.ic_prompt_widget
        }
        else -> {
            titleRes = R.string.prompt_rate_title
            subRes = R.string.prompt_rate_sub
            actionRes = R.string.prompt_rate
            iconRes = R.drawable.ic_prompt_star
        }
    }

    fun openSettings() {
        runCatching {
            ctx.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(android.net.Uri.parse("package:${ctx.packageName}")),
            )
        }
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { ok ->
        version++
        if (!ok) skip = skip + "notif"
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { ok ->
        version++
        if (!ok) skip = skip + "camera"
    }
    val micLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { ok ->
        version++
        if (!ok) skip = skip + "mic"
    }

    fun ask(perm: String, key: String) {
        val asked = prefs.getBoolean("perm_asked_$key", false)
        val act = ctx as? android.app.Activity
        if (asked && act != null &&
            !androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(act, perm)
        ) {
            openSettings()
        } else {
            prefs.edit().putBoolean("perm_asked_$key", true).apply()
            when (key) {
                "notif" -> notifLauncher.launch(perm)
                "camera" -> cameraLauncher.launch(perm)
                "mic" -> micLauncher.launch(perm)
            }
        }
    }

    fun openRate() {
        rateDone = true
        prefs.edit().putBoolean("perm_row_done_rate", true).apply()
        runCatching {
            ctx.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    android.net.Uri.parse("market://details?id=${ctx.packageName}"),
                ),
            )
        }.onFailure {
            runCatching {
                ctx.startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        android.net.Uri.parse(
                            "https://play.google.com/store/apps/details?id=${ctx.packageName}",
                        ),
                    ),
                )
            }
        }
    }

    fun snoozeWidget() {
        prefs.edit()
            .putLong("prompt_widget_snooze_until", now + 7L * 24 * 60 * 60 * 1000)
            .putInt("prompt_widget_dismiss_count", widgetDismiss + 1)
            .apply()
        version++
    }

    fun snoozeRate() {
        prefs.edit()
            .putLong("prompt_rate_snooze_until", now + 14L * 24 * 60 * 60 * 1000)
            .apply()
        version++
    }

    val action: () -> Unit = {
        when (state) {
            "notif" -> ask(Manifest.permission.POST_NOTIFICATIONS, "notif")
            "camera" -> ask(Manifest.permission.CAMERA, "camera")
            "mic" -> ask(Manifest.permission.RECORD_AUDIO, "mic")
            "widget" -> if (Build.VERSION.SDK_INT >= 26) {
                appWidgetManager.requestPinAppWidget(widgetProvider, null, null)
            }
            else -> openRate()
        }
    }
    val dismiss: (() -> Unit)? = when (state) {
        "widget" -> { { snoozeWidget() } }
        "rate" -> { { snoozeRate() } }
        else -> null
    }

    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(58.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xBFFFFBF3))
            .border(1.dp, Color(0xFFE3D5BC), RoundedCornerShape(18.dp))
            .padding(start = 12.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(34.dp).clip(CircleShape).background(Color(0xFFF3E3B5)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(iconRes), null,
                tint = Color(0xFF8A6A1C),
                modifier = Modifier.size(18.dp),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(titleRes),
                fontFamily = MorInter,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1F1A14),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(1.dp))
            Text(
                stringResource(subRes),
                fontFamily = MorInter,
                fontSize = 12.sp,
                color = Color(0xFF1F1A14).copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            Modifier
                .height(32.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF7A1D16))
                .clickable(onClick = action)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                stringResource(actionRes),
                fontFamily = MorInter,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFF6E6),
            )
        }
        dismiss?.let { onDismiss ->
            Box(
                Modifier.size(48.dp).clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(R.drawable.ic_close_x),
                    contentDescription = stringResource(R.string.prompt_dismiss),
                    tint = Color(0xFF1F1A14).copy(alpha = 0.55f),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

// ---------- Part C: TRENDS SHEET ----------

private val WEEK_LETTERS = listOf("M", "T", "W", "T", "F", "S", "S")

private data class TrendDay(
    val date: LocalDate,
    val kcal: Double,
    val water: Int,
    val waterGoal: Int,
    val foods: List<Pair<String, Int>>,
    val logged: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrendsSheet(h: dev.mor.app.data.Home, vm: AppVm, onClose: () -> Unit) {
    var days by remember { mutableStateOf<List<TrendDay>?>(null) }
    var selected by remember { mutableIntStateOf(6) }
    var showAll by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val today = LocalDate.now()
    val goal = h.kcal_target.coerceAtLeast(1.0)

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val loaded = (0..6).map { i ->
                val date = today.minusDays((6 - i).toLong())
                val home = runCatching { vm.api().home(date.toString()) }.getOrNull()
                val foods = home?.meals?.values.orEmpty().flatMap { meal ->
                    val items = meal.items.orEmpty()
                    if (items.isNotEmpty()) {
                        items.map { it.name to it.kcal.roundToInt() }
                    } else {
                        listOfNotNull(meal.name?.let { it to meal.kcal.roundToInt() })
                    }
                }.filter { it.first.isNotBlank() }
                TrendDay(
                    date = date,
                    kcal = home?.kcal_eaten ?: 0.0,
                    water = home?.water ?: 0,
                    waterGoal = home?.water_goal ?: 8,
                    foods = foods,
                    logged = home != null && (home.kcal_eaten > 0.0 || foods.isNotEmpty()),
                )
            }
            withContext(Dispatchers.Main) { days = loaded }
        }
    }

    LaunchedEffect(showAll) {
        if (showAll) runCatching { sheetState.expand() }
    }

    ModalBottomSheet(
        onDismissRequest = onClose, containerColor = H2Cream2,
        dragHandle = { H2Grab() }, sheetState = sheetState,
    ) {
        Column(
            Modifier.navigationBarsPadding().padding(start = 18.dp, end = 18.dp, bottom = 20.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    if (showAll) "All 7 days" else "Last 7 days",
                    fontSize = 26.sp, color = H2Ink, fontFamily = FontFamily.Serif,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "${h.streak} day streak", fontSize = 12.5.sp, color = H2Ink2,
                    fontFamily = FontFamily.Default,
                )
            }
            Spacer(Modifier.height(10.dp))

            val data = days
            if (data == null) {
                Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = H2Teal)
                }
            } else if (showAll) {
                AllDaysList(data, onBack = { showAll = false })
            } else {
                val max = maxOf(goal * 1.15, data.maxOfOrNull { it.kcal } ?: 0.0)
                WeekBars(data, goal, max, selected) { selected = it }
                Spacer(Modifier.height(8.dp))
                DayFoodPanel(data[selected])
                Spacer(Modifier.height(8.dp))
                Text(
                    "See all 7 days as a list ›", fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold, color = H2Teal,
                    fontFamily = FontFamily.Default,
                    modifier = Modifier.clickable { showAll = true }.padding(vertical = 4.dp),
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCell(h2fmt(data.map { it.kcal }.average()), "avg kcal", Modifier.weight(1f))
                    StatCell("%.1f".format(data.map { it.water.toDouble() }.average()), "avg glasses", Modifier.weight(1f))
                    StatCell("${h.streak}", "day streak", Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(14.dp))
            Box(
                Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(25.dp))
                    .border(1.5.dp, Color(0x590F5560), RoundedCornerShape(25.dp))
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Close", fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                    color = H2Teal, fontFamily = FontFamily.Default,
                )
            }
        }
    }
}

@Composable
private fun WeekBars(
    days: List<TrendDay>,
    goal: Double,
    max: Double,
    selected: Int,
    onSelected: (Int) -> Unit,
) {
    val goalY = (1f - (goal / max).toFloat().coerceIn(0f, 1f)) * 118f
    Column {
        Box(Modifier.fillMaxWidth().height(132.dp)) {
            Box(
                Modifier.fillMaxWidth().height(118.dp).drawBehind {
                    drawLine(
                        Color(0x800F5560),
                        Offset(0f, goalY.dp.toPx()),
                        Offset(size.width, goalY.dp.toPx()),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())),
                    )
                },
            )
            Text(
                h2fmt(goal), fontSize = 10.5.sp, color = H2Teal,
                fontFamily = FontFamily.Default,
                modifier = Modifier.align(Alignment.TopEnd).offset(y = (goalY - 13f).dp),
            )
            Row(
                Modifier.fillMaxWidth().height(118.dp).align(Alignment.BottomCenter),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                days.forEachIndexed { i, day ->
                    val frac = if (day.logged && day.kcal > 0.0) {
                        (day.kcal / max).toFloat().coerceIn(0.06f, 1f)
                    } else 0f
                    val isSelected = i == selected
                    Column(
                        Modifier.weight(1f).fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        if (frac > 0f) {
                            Box(
                                Modifier
                                    .fillMaxWidth(0.55f)
                                    .fillMaxHeight(frac)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                                    .background(if (day.date == LocalDate.now()) Color(0xFFE0A22E) else Color(0xFF3A8EA0))
                                    .alpha(if (day.date == LocalDate.now() || isSelected) 1f else 0.45f)
                                    .then(
                                        if (isSelected) Modifier.border(
                                            2.dp, Color(0xFF0F5560),
                                            RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 2.dp, bottomEnd = 2.dp),
                                        ) else Modifier,
                                    )
                                    .clickable { onSelected(i) },
                            )
                        } else {
                            Box(
                                Modifier.fillMaxWidth(0.55f).height(6.dp)
                                    .border(
                                        1.5.dp, Color(0x4D0F5560),
                                        RoundedCornerShape(2.dp),
                                    )
                                    .clickable { onSelected(i) },
                            )
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            days.forEachIndexed { i, day ->
                val isToday = day.date == LocalDate.now()
                Text(
                    if (isToday) "Today" else day.date.dayOfWeek
                        .getDisplayName(java.time.format.TextStyle.SHORT, Locale.ENGLISH),
                    fontSize = 11.sp,
                    fontWeight = if (isToday || i == selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isToday) Color(0xFFE0A22E) else H2Muted,
                    fontFamily = FontFamily.Default,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun DayFoodPanel(day: TrendDay) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF3F7F4)).padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${day.date.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale.ENGLISH)} ${day.date.dayOfMonth} ${day.date.month.getDisplayName(java.time.format.TextStyle.SHORT, Locale.ENGLISH)}",
                fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = H2Ink,
                fontFamily = FontFamily.Default, modifier = Modifier.weight(1f),
            )
            Text(
                "${h2fmt(day.kcal)} kcal · ${day.water} of ${day.waterGoal} glasses",
                fontSize = 11.5.sp, color = H2Ink2, fontFamily = FontFamily.Default,
            )
        }
        Spacer(Modifier.height(4.dp))
        if (!day.logged || day.foods.isEmpty()) {
            Text(
                "Nothing logged", fontSize = 13.sp, color = H2Muted,
                fontFamily = FontFamily.Default,
            )
        } else {
            day.foods.forEach { (name, kcal) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                    Text(name, fontSize = 13.sp, color = H2Ink2, fontFamily = FontFamily.Default, modifier = Modifier.weight(1f))
                    Text(h2fmt(kcal.toDouble()), fontSize = 13.sp, color = H2Ink, fontFamily = FontFamily.Default)
                }
            }
        }
    }
}

@Composable
private fun AllDaysList(days: List<TrendDay>, onBack: () -> Unit) {
    Text(
        "‹ Back to chart", fontSize = 13.sp, color = H2Teal,
        fontFamily = FontFamily.Default, modifier = Modifier.clickable(onClick = onBack).padding(vertical = 4.dp),
    )
    Spacer(Modifier.height(4.dp))
    days.reversed().forEach { day ->
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${day.date.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale.ENGLISH)} · ${h2fmt(day.kcal)} kcal",
                fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = H2Ink,
                fontFamily = FontFamily.Default,
            )
        }
        if (day.foods.isEmpty()) {
            Text("Nothing logged", fontSize = 12.5.sp, color = H2Muted, fontFamily = FontFamily.Default)
        } else {
            day.foods.forEach { (name, kcal) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                    Text(name, fontSize = 13.sp, color = H2Ink2, fontFamily = FontFamily.Default, modifier = Modifier.weight(1f))
                    Text(h2fmt(kcal.toDouble()), fontSize = 13.sp, color = H2Ink, fontFamily = FontFamily.Default)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x1F0F5560)))
    }
}

@Composable
private fun StatCell(value: String, label: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 24.sp, color = H2Ink, fontFamily = FontFamily.Serif)
        Text(label, fontSize = 11.sp, color = H2Muted, fontFamily = FontFamily.Default)
    }
}

// ---------- NOTIFICATIONS SHEET ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesSheet(nav: NavController, vm: AppVm, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<Notif>?>(null) }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            items = try { vm.api().notifications().items } catch (_: Exception) { emptyList() }
        }
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onClose, containerColor = H2Cream2,
        dragHandle = { H2Grab() }, sheetState = sheetState,
    ) {
        Column(Modifier.navigationBarsPadding().padding(start = 18.dp, end = 18.dp, bottom = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Notifications", fontSize = 24.sp, color = H2Ink,
                    fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f),
                )
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0x140F5560))
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_close_x), null,
                        tint = H2Ink, modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            val list = items
            if (list == null) {
                Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = H2Teal)
                }
            } else if (list.isEmpty()) {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Neelu("sleep", 120.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "All caught up", fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                        color = H2Ink, fontFamily = FontFamily.Default,
                    )
                    Text(
                        "No new reminders. Neelu is napping.", fontSize = 13.sp,
                        color = H2Muted, fontFamily = FontFamily.Default,
                    )
                }
            } else {
                Column {
                    list.forEach { n ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    scope.launch(Dispatchers.IO) {
                                        try { vm.api().markRead(mapOf("id" to n.id)) } catch (_: Exception) { }
                                        vm.refreshHome()
                                        withContext(Dispatchers.Main) {
                                            onClose()
                                            nav.navigate(when (n.type) {
                                                "badge" -> "challenges"
                                                "missed_meal" -> "add"
                                                else -> "home"
                                            })
                                        }
                                    }
                                }
                                .padding(vertical = 14.dp)
                                .drawBehind {
                                    drawLine(
                                        H2Hair, Offset(0f, size.height),
                                        Offset(size.width, size.height), strokeWidth = 1.dp.toPx(),
                                    )
                                },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier.size(38.dp).clip(CircleShape).background(H2Mint),
                                contentAlignment = Alignment.Center,
                            ) {
                                val (res, w, hgt) = notifIcon(n.type)
                                Icon(
                                    painterResource(res), null, tint = H2Teal,
                                    modifier = Modifier.size(width = w, height = hgt),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        n.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                                        color = H2Ink, fontFamily = FontFamily.Default,
                                    )
                                    if (!n.read) {
                                        Spacer(Modifier.width(8.dp))
                                        Box(Modifier.size(8.dp).clip(CircleShape).background(H2Badge))
                                    }
                                }
                                Text(
                                    n.body, fontSize = 13.sp, color = H2Ink2,
                                    fontFamily = FontFamily.Default,
                                )
                                Text(
                                    timeAgo(n.created_at), fontSize = 12.sp, color = H2Muted,
                                    fontFamily = FontFamily.Default,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun notifIcon(type: String): Triple<Int, androidx.compose.ui.unit.Dp, androidx.compose.ui.unit.Dp> =
    when (type) {
        "water" -> Triple(R.drawable.ic_glass_water, 15.dp, 19.dp)
        "streak" -> Triple(R.drawable.ic_tick, 18.dp, 18.dp)
        else -> Triple(R.drawable.ic_bell, 18.dp, 18.dp)
    }

// ---------- Part B: PROFILE (circle reveal from the avatar) ----------

/** Grows an oval from the avatar button until it covers the screen (B2). */
private class CircleReveal(
    private val center: Offset,
    private val frac: Float,
    private val maxR: Float,
) : Shape {
    override fun createOutline(size: Size, direction: LayoutDirection, density: Density): Outline {
        val path = Path()
        if (frac > 0.002f) {
            val r = maxR * frac
            path.addOval(Rect(center - Offset(r, r), Size(r * 2f, r * 2f)))
        }
        return Outline.Generic(path)
    }
}

@Composable
fun ProfileOverlay(
    open: Boolean,
    origin: Offset,
    nav: NavController,
    vm: AppVm,
    h: dev.mor.app.data.Home,
    p: Profile,
    onClose: () -> Unit,
) {
    val reduced = rememberReducedMotion()
    val reveal = remember { Animatable(0f) }
    var closing by remember { mutableStateOf(false) }
    var maxR by remember { mutableStateOf(1f) }
    LaunchedEffect(open) {
        if (open) {
            closing = false
            if (reduced) reveal.snapTo(1f)
            else reveal.animateTo(1f, tween(600, easing = H2RevealEase))
        } else if (reveal.value > 0f) {
            closing = true
            if (reduced) reveal.snapTo(0f)
            else reveal.animateTo(0f, tween(600, easing = H2RevealEase))
            closing = false
        }
    }
    if (open || closing) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val density = LocalDensity.current
            val wPx = with(density) { maxWidth.toPx() }
            val hPx = with(density) { maxHeight.toPx() }
            LaunchedEffect(origin, wPx, hPx) {
                val dx = maxOf(origin.x, wPx - origin.x)
                val dy = maxOf(origin.y, hPx - origin.y)
                maxR = sqrt(dx * dx + dy * dy)
            }
            val shape = CircleReveal(origin, reveal.value, maxR)
            Box(
                Modifier
                    .fillMaxSize()
                    .then(if (reduced) Modifier.alpha(reveal.value) else Modifier.clip(shape)),
            ) {
                ProfileContent(nav, vm, h, p, onClose)
            }
        }
    }
}

@Composable
private fun ProfileContent(
    nav: NavController,
    vm: AppVm,
    h: dev.mor.app.data.Home,
    p: Profile,
    onClose: () -> Unit,
) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var confirmDelete by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(H2Cream3)
            .statusBarsPadding(),
    ) {
        // B3: back arrow left, title "Profile", no close X.
        Row(
            Modifier.fillMaxWidth().padding(16.dp, 14.dp, 16.dp, 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.ArrowBack, null, tint = H2Ink, modifier = Modifier.size(22.dp))
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    "Profile", fontSize = 21.sp, color = H2Ink,
                    fontFamily = FontFamily.Serif, fontWeight = FontWeight.Normal,
                )
            }
            Spacer(Modifier.width(42.dp))
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp)
                .navigationBarsPadding(),
        ) {
            // B4 header: 64 avatar, name, real goal line.
            Row(Modifier.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(64.dp).clip(CircleShape).background(H2Mint),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_person_line), null,
                        tint = H2Teal, modifier = Modifier.size(30.dp),
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        p.name ?: "You", fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                        color = H2Ink, fontFamily = FontFamily.Default,
                    )
                    Text(
                        profileGoalLine(p, h), fontSize = 13.sp, color = H2Muted,
                        fontFamily = FontFamily.Default,
                    )
                }
            }

            // B5: the app's existing profile items, grouped under headings.
            val plan = p.plan
            val kcal = plan?.kcal_target?.toDouble() ?: h.kcal_target
            PHeading("YOUR PLAN")
            // Issue 13: no Goal row when there is no weight change (Maintain /
            // Eat healthier), so no "73 → 73 kg" or stale target is shown.
            val hasGoalChange = p.target_weight_kg != null && p.weight_kg != null &&
                kotlin.math.abs(p.target_weight_kg!! - p.weight_kg!!) >= 0.05
            if (hasGoalChange) {
                PRow("Goal", value = "${fmtKg(p.weight_kg)} → ${fmtKg(p.target_weight_kg)} kg") {
                    nav.navigate("weight")
                }
            }
            PRow("Daily target", value = "${h2fmt(kcal)} kcal")
            PRow("Diet", value = dietDisplay(p.diet))

            PHeading("REMINDERS")
            PRow(
                "Reminders",
                value = if (p.reminders_on == 1) "${p.meal_times?.size ?: 0} on" else "Off",
            ) { nav.navigate("reminders") }

            PHeading("APP")
            PRow("Units", value = if (p.units == "kg-ft") "kg · ft" else p.units ?: "—")

            PHeading("ACCOUNT")
            PRow("Export my data", sub = "A copy of your meals and plan") {
                scope.launch(Dispatchers.IO) {
                    try {
                        val prof = vm.api().profile()
                        val insD = vm.api().insights()
                        val not = vm.api().notifications()
                        val json = com.google.gson.GsonBuilder().setPrettyPrinting().create()
                            .toJson(mapOf("profile" to prof, "insights" to insD, "notifications" to not))
                        withContext(Dispatchers.Main) {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_SUBJECT, "mor-data-export.json")
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            ctx.startActivity(Intent.createChooser(send, "Export Mor data"))
                            vm.showSnack("Data exported")
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            vm.showSnack("Export failed: ${friendlyErr(e)}", true)
                        }
                    }
                }
            }
            PRow("Delete my data", sub = "Removes your account and everything in it", danger = true) {
                confirmDelete = true
            }

            Text(
                "Mor v0.1 · android build", fontSize = 12.sp, color = H2Muted,
                fontFamily = FontFamily.Default, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 8.dp),
            )
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = H2Cream2,
            title = { Text("Delete ALL your data?", color = H2Ink, fontFamily = FontFamily.Default) },
            text = { Text("This cannot be undone.", color = H2Ink2, fontFamily = FontFamily.Default) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    scope.launch(Dispatchers.IO) {
                        try { vm.api().reset() } catch (_: Exception) { }
                        vm.macroPct.clear()
                        withContext(Dispatchers.Main) {
                            vm.showSnack("Data cleared")
                            V2Draft(ctx).clear()
                            vm.refreshProfile()
                            vm.refreshHome()
                            nav.navigate("v2") { popUpTo(0) }
                        }
                    }
                }) { Text("Delete", color = H2Danger, fontFamily = FontFamily.Default) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Keep", color = H2Teal, fontFamily = FontFamily.Default)
                }
            },
        )
    }
}

private fun fmtKg(v: Double?): String =
    if (v == null) "—"
    else if (v % 1.0 == 0.0) "${v.roundToInt()}" else "${(v * 10).roundToInt() / 10.0}"

private fun profileGoalLine(p: Profile, h: dev.mor.app.data.Home): String {
    val label = goalDisplay(p.goal)
    val kcal = p.plan?.kcal_target?.toDouble() ?: h.kcal_target
    return buildString {
        if (label.isNotBlank()) append("$label, ")
        append("${h2fmt(kcal)} kcal a day")
    }
}

@Composable
private fun PHeading(text: String) {
    Text(
        text, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold,
        letterSpacing = (11.5 * 0.14).sp, color = H2Muted,
        fontFamily = FontFamily.Default,
        modifier = Modifier.padding(top = 22.dp, bottom = 2.dp),
    )
}

@Composable
private fun PRow(
    title: String,
    sub: String? = null,
    value: String? = null,
    danger: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .drawBehind {
                drawLine(
                    H2Hair, Offset(0f, size.height), Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                color = if (danger) H2Badge else H2Ink, fontFamily = FontFamily.Default,
            )
            if (sub != null) {
                Text(
                    sub, fontSize = 12.5.sp, color = H2Muted, lineHeight = (12.5 * 1.35).sp,
                    fontFamily = FontFamily.Default,
                )
            }
        }
        if (value != null) {
            Text(value, fontSize = 14.sp, color = H2Ink2, fontFamily = FontFamily.Default)
            Spacer(Modifier.width(4.dp))
        }
        if (onClick != null) {
            Icon(painterResource(R.drawable.ic_chev), null, tint = H2Ink2, modifier = Modifier.size(14.dp))
        }
    }
}
