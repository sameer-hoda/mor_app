package dev.mor.app.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.*
import dev.mor.app.data.ServerStore
import dev.mor.app.data.buildApi
import java.util.concurrent.TimeUnit

/** Spec 03 §4 (2)-(4), v2.1. */
class WidgetRefreshWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val ctx = applicationContext
        val midnight = tags.contains(TAG_MIDNIGHT)
        val fetched = runCatching {
            val api = buildApi(ServerStore(ctx).apiBase)
            val home = api.home()
            val profile = runCatching { api.profile() }.getOrNull()
            WidgetSync.saveSnapshot(ctx, home, profile)
        }.isSuccess
        runCatching { MorWidget().updateAll(ctx) }
        scheduleMidnight(ctx)
        return when {
            fetched -> Result.success()
            midnight -> Result.success()
            else -> Result.retry()
        }
    }

    companion object {
        const val TAG_MIDNIGHT = "mor_widget_midnight"
        private val net = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED).build()

        fun schedulePeriodic(ctx: Context) = WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(
            "mor_widget_refresh",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<WidgetRefreshWorker>(60, TimeUnit.MINUTES)
                .setConstraints(net).build(),
        )

        fun refreshNow(ctx: Context) = WorkManager.getInstance(ctx).enqueueUniqueWork(
            "mor_widget_refresh_now",
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<WidgetRefreshWorker>().setConstraints(net).build(),
        )

        /** Intentionally no network constraint: redraw offline so a stale date becomes Empty. */
        fun scheduleMidnight(ctx: Context) {
            val now = java.time.LocalDateTime.now()
            val next = now.toLocalDate().plusDays(1).atTime(0, 1)
            val delay = java.time.Duration.between(now, next).toMillis()
            WorkManager.getInstance(ctx).enqueueUniqueWork(
                "mor_widget_midnight_${next.toLocalDate()}",
                ExistingWorkPolicy.KEEP,
                OneTimeWorkRequestBuilder<WidgetRefreshWorker>()
                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                    .addTag(TAG_MIDNIGHT).build(),
            )
        }

        fun cancel(ctx: Context) {
            WorkManager.getInstance(ctx).cancelUniqueWork("mor_widget_refresh")
            WorkManager.getInstance(ctx).cancelAllWorkByTag(TAG_MIDNIGHT)
        }
    }
}
