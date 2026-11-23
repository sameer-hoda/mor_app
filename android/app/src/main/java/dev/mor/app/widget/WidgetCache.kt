package dev.mor.app.widget

import android.content.Context
import com.google.gson.Gson
import dev.mor.app.data.Home
import dev.mor.app.data.Profile

/** Spec 03 §4. One JSON snapshot; the widget never calls the network while rendering. */
data class WidgetSnapshot(
    val date: String, val kcalTarget: Double, val kcalEaten: Double,
    val pE: Double, val pG: Double, val cE: Double, val cG: Double, val fE: Double, val fG: Double,
    val water: Int, val waterGoal: Int, val onboarded: Boolean,
    val mealTimes: Map<String, String>?, val savedAt: Long,
)

object WidgetCache {
    private const val PREFS = "mor_widget"
    private const val KEY = "snapshot"
    private val gson = Gson()

    fun save(
        ctx: Context,
        h: Home,
        p: Profile?,
        fallbackOnboarded: Boolean = false,
        fallbackMealTimes: Map<String, String>? = null,
    ) {
        val s = WidgetSnapshot(
            h.date, h.kcal_target, h.kcal_eaten,
            h.macros.eaten.protein_g, h.macros.goal.protein_g,
            h.macros.eaten.carbs_g, h.macros.goal.carbs_g,
            h.macros.eaten.fat_g, h.macros.goal.fat_g,
            h.water, h.water_goal,
            p?.let { it.onboarded == 1 } ?: fallbackOnboarded,
            p?.meal_times ?: fallbackMealTimes,
            System.currentTimeMillis(),
        )
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY, gson.toJson(s)).apply()
    }

    fun load(ctx: Context): WidgetSnapshot? =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
            ?.let { runCatching { gson.fromJson(it, WidgetSnapshot::class.java) }.getOrNull() }
}
