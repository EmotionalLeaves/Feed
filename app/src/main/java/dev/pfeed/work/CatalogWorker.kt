package dev.pfeed.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dev.pfeed.data.catalog.CatalogRepository
import java.util.concurrent.TimeUnit

/**
 * Keeps the feed catalog current in the background: every hour it applies the chain of small updates
 * since this phone's version (on any connection), or downloads the whole catalog when the phone is
 * older than the chain (only on an unmetered one).
 */
@HiltWorker
class CatalogWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val catalog: CatalogRepository,
    private val settings: dev.pfeed.data.settings.SettingsRepository,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Deltas are small, so any connection; a whole new catalog only when it isn't metered.
        val cm = applicationContext.getSystemService(android.net.ConnectivityManager::class.java)
        val unmetered = cm?.isActiveNetworkMetered == false
        // Data saver on mobile data: no background updates there (opening the app still updates).
        val s = runCatching { settings.get() }.getOrNull()
        if (!unmetered && s != null && (s.dataSaver || s.dataSaverOnMobile)) return Result.success()
        return if (catalog.refresh(allowFull = unmetered)) Result.success() else Result.retry()
    }

    companion object {
        private const val NAME = "catalog"

        fun schedule(context: Context) {
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                PeriodicWorkRequestBuilder<CatalogWorker>(1, TimeUnit.HOURS)
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                    .build(),
            )
        }
    }
}
