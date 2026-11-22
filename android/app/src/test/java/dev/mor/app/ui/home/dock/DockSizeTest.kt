package dev.mor.app.ui.home.dock

import org.junit.Assert.assertEquals
import org.junit.Test

class DockSizeTest {
    @Test
    fun narrowWhenNarrowerThan360() {
        assertEquals(DockSize.Narrow, dockSizeFor(320, 640))
    }

    @Test
    fun compactWhenHeightIsShort() {
        assertEquals(DockSize.Compact, dockSizeFor(411, 731))
    }

    @Test
    fun compactIn360To379WidthBand() {
        assertEquals(DockSize.Compact, dockSizeFor(360, 900))
    }

    @Test
    fun regularOnTallWideHome() {
        assertEquals(DockSize.Regular, dockSizeFor(393, 852))
    }
}
