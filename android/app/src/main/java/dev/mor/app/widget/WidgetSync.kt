package dev.mor.app.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import dev.mor.app.data.Home
import dev.mor.app.data.Profile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** DECISIONS B5 + v2.1 #1. The only place that writes the widget snapshot. */
object WidgetSync {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Synchronous save with fallback to the previous snapshot's onboarded / mealTimes. */
    fun saveSnapshot(ctx: Context, home: Home, profile: Profile?) {
        val prev = WidgetCache.load(ctx)
        WidgetCache.save(
            ctx, home, profile,
            fallbackOnboarded = prev?.onboarded ?: false,
            fallbackMealTimes = prev?.mealTimes,
        )
    }

    /** App path: save, then redraw in the background. */
    fun push(appContext: Context, home: Home?, profile: Profile?) {
        if (home == null) return
        saveSnapshot(appContext, home, profile)
        scope.launch { runCatching { MorWidget().updateAll(appContext) } }
    }
}
