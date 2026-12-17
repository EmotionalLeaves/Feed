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
 * Keeps the feed catalog current in the background: every few hours, on Wi-Fi, it applies the
 * latest delta (or downloads the whole catalog when this phone's copy is too old for the delta).
 */
@HiltWorker
class CatalogWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val catalog: CatalogRepository,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = if (catalog.refresh()) Result.success() else Result.retry()

    companion object {
        private const val NAME = "catalog"

        fun schedule(context: Context) {
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<CatalogWorker>(6, TimeUnit.HOURS)
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.UNMETERED).build())
                    .build(),
            )
        }
    }
}
