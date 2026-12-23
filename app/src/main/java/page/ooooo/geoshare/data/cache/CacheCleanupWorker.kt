package page.ooooo.geoshare.data.cache

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import page.ooooo.geoshare.data.database.CacheDao
import java.util.concurrent.TimeUnit
import kotlin.time.Clock

@HiltWorker
class CacheCleanupWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val cacheDao: CacheDao,
    private val clock: Clock,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        cacheDao.deleteExpired(clock.now().toEpochMilliseconds())
        return Result.success()
    }

    companion object {
        fun schedule(context: Context) {
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<CacheCleanupWorker>(1, TimeUnit.HOURS)
                    .setConstraints(
                        Constraints.Builder()
                            .setRequiresBatteryNotLow(true)
                            .build(),
                    )
                    .build(),
            )
        }

        private const val WORK_NAME = "cache_cleanup"
    }
}
