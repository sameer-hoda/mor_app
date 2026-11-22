package dev.mor.app.ui.home.dock

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Size class is chosen from the Home window, never from the physical device. */
enum class DockSize { Regular, Compact, Narrow }

fun dockSizeFor(widthDp: Int, heightDp: Int): DockSize = when {
    widthDp < 360 -> DockSize.Narrow
    heightDp < 820 || widthDp < 380 -> DockSize.Compact
    else -> DockSize.Regular
}

data class DockMetrics(
    val size: DockSize,
    val dockTop: Dp,
    val dockSide: Dp,
    val dockBottom: Dp,
    val tileHeight: Dp,
    val tileRadius: Dp,
    val tileGap: Dp,
    val iconMic: Dp,
    val iconGallery: Dp,
    val iconKeyboard: Dp,
    val tilesToCta: Dp,
    val ctaHeight: Dp,
    val ctaLip: Dp,
    val ctaRadius: Dp,
    val ctaPadStart: Dp,
    val ctaPadEnd: Dp,
    val ctaGap: Dp,
    val ctaPress: Dp,
    val stackW: Dp,
    val stackH: Dp,
    val printW: Dp,
    val printH: Dp,
    val printOffsetX: Dp,
    val printOffsetY: Dp,
    val printRadius: Dp,
    val printWellRadius: Dp,
    val labelSize: TextUnit,
    val shutterSize: Dp,
    val showShutter: Boolean,
    val waterTop: Dp,
    val waterSide: Dp,
    val waterBottom: Dp,
    val waterTitle: TextUnit,
    val waterCount: TextUnit,
    val waterHeaderGap: Dp,
    val glassW: Dp,
    val glassH: Dp,
    val glassGap: Dp,
    val addW: Dp,
    val addH: Dp,
    val addRadius: Dp,
    val waveCrest: Dp,
    val showFooter: Boolean,
    val showMlInCount: Boolean,
) {
    /** Dock content height, excluding the navigation-bar inset. */
    val totalHeight: Dp
        get() = dockTop + tileHeight + 3.dp + tilesToCta + ctaHeight + ctaLip + dockBottom

    val stackScale: Float
        get() = printW.value / 56f
}

fun dockMetrics(size: DockSize): DockMetrics = when (size) {
    DockSize.Regular -> DockMetrics(
        size = size,
        dockTop = 24.dp, dockSide = 24.dp, dockBottom = 30.dp,
        tileHeight = 88.dp, tileRadius = 24.dp, tileGap = 10.dp,
        iconMic = 52.dp, iconGallery = 54.dp, iconKeyboard = 58.dp,
        tilesToCta = 16.dp,
        ctaHeight = 96.dp, ctaLip = 6.dp, ctaRadius = 28.dp,
        ctaPadStart = 12.dp, ctaPadEnd = 20.dp, ctaGap = 16.dp, ctaPress = 5.dp,
        stackW = 84.dp, stackH = 72.dp, printW = 56.dp, printH = 64.dp,
        printOffsetX = 8.dp, printOffsetY = 4.dp,
        printRadius = 9.dp, printWellRadius = 5.dp,
        labelSize = 19.sp, shutterSize = 22.dp, showShutter = true,
        waterTop = 22.dp, waterSide = 24.dp, waterBottom = 20.dp,
        waterTitle = 18.sp, waterCount = 15.sp, waterHeaderGap = 18.dp,
        glassW = 27.dp, glassH = 40.dp, glassGap = 5.dp,
        addW = 36.dp, addH = 42.dp, addRadius = 10.dp, waveCrest = 6.dp,
        showFooter = true, showMlInCount = false,
    )
    DockSize.Compact -> DockMetrics(
        size = size,
        dockTop = 12.dp, dockSide = 20.dp, dockBottom = 16.dp,
        tileHeight = 64.dp, tileRadius = 20.dp, tileGap = 10.dp,
        iconMic = 40.dp, iconGallery = 40.dp, iconKeyboard = 44.dp,
        tilesToCta = 12.dp,
        ctaHeight = 76.dp, ctaLip = 5.dp, ctaRadius = 24.dp,
        ctaPadStart = 10.dp, ctaPadEnd = 16.dp, ctaGap = 12.dp, ctaPress = 4.dp,
        stackW = 70.dp, stackH = 62.dp, printW = 48.dp, printH = 55.dp,
        printOffsetX = 7.dp, printOffsetY = 3.dp,
        printRadius = 8.dp, printWellRadius = 4.dp,
        labelSize = 18.sp, shutterSize = 18.dp, showShutter = true,
        waterTop = 14.dp, waterSide = 20.dp, waterBottom = 14.dp,
        waterTitle = 16.sp, waterCount = 14.sp, waterHeaderGap = 12.dp,
        glassW = 25.dp, glassH = 36.dp, glassGap = 5.dp,
        addW = 32.dp, addH = 38.dp, addRadius = 9.dp, waveCrest = 5.dp,
        showFooter = false, showMlInCount = true,
    )
    DockSize.Narrow -> DockMetrics(
        size = size,
        dockTop = 10.dp, dockSide = 16.dp, dockBottom = 12.dp,
        tileHeight = 56.dp, tileRadius = 18.dp, tileGap = 8.dp,
        iconMic = 34.dp, iconGallery = 34.dp, iconKeyboard = 38.dp,
        tilesToCta = 10.dp,
        ctaHeight = 68.dp, ctaLip = 4.dp, ctaRadius = 22.dp,
        ctaPadStart = 8.dp, ctaPadEnd = 12.dp, ctaGap = 10.dp, ctaPress = 3.dp,
        stackW = 60.dp, stackH = 56.dp, printW = 44.dp, printH = 50.dp,
        printOffsetX = 6.dp, printOffsetY = 3.dp,
        printRadius = 7.dp, printWellRadius = 4.dp,
        labelSize = 17.sp, shutterSize = 0.dp, showShutter = false,
        waterTop = 12.dp, waterSide = 16.dp, waterBottom = 12.dp,
        waterTitle = 16.sp, waterCount = 13.sp, waterHeaderGap = 10.dp,
        glassW = 22.dp, glassH = 33.dp, glassGap = 4.dp,
        addW = 30.dp, addH = 36.dp, addRadius = 8.dp, waveCrest = 4.dp,
        showFooter = false, showMlInCount = true,
    )
}

/** Colours that differ between the existing day and night Home backgrounds. */
data class MorDockColors(
    val surface: Color,
    val voiceTop: Color,
    val voiceBottom: Color,
    val voiceIcon: Color,
    val galleryTop: Color,
    val galleryBottom: Color,
    val galleryIcon: Color,
    val typeTop: Color,
    val typeBottom: Color,
    val typeIcon: Color,
    val tileLip: Color,
    val tileHighlight: Color,
    val ctaShadow: Color,
    val ctaEdge: Color,
)

fun morDockColors(night: Boolean): MorDockColors = if (night) {
    MorDockColors(
        surface = Color(0xFF2E1F25),
        voiceTop = Color(0x426EB4CD), voiceBottom = Color(0x295FA8C2),
        voiceIcon = Color(0xFFA9DBEB),
        galleryTop = Color(0x3DECD075), galleryBottom = Color(0x24E3C567),
        galleryIcon = Color(0xFFF0D88F),
        typeTop = Color(0x42BEAFE8), typeBottom = Color(0x26B0A0DC),
        typeIcon = Color(0xFFD3C9F4),
        tileLip = Color(0x47000000),
        tileHighlight = Color(0x1AFFFFFF),
        ctaShadow = Color(0x6B000000),
        ctaEdge = Color(0x73785616),
    )
} else {
    MorDockColors(
        surface = Color(0xFFEFDFB8),
        voiceTop = Color(0xFFDCEBF1), voiceBottom = Color(0xFFCFE3EA),
        voiceIcon = Color(0xFF2E6F86),
        galleryTop = Color(0xFFF4E7C2), galleryBottom = Color(0xFFEBDBAE),
        galleryIcon = Color(0xFF7D5F14),
        typeTop = Color(0xFFE7E2F5), typeBottom = Color(0xFFDCD5EF),
        typeIcon = Color(0xFF57478F),
        tileLip = Color(0x29632D14),
        tileHighlight = Color(0x99FFFFFF),
        ctaShadow = Color(0x38503714),
        ctaEdge = Color(0x66785616),
    )
}
