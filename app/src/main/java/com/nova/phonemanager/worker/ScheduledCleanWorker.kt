package com.nova.phonemanager.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.nova.phonemanager.data.repository.StorageScannerRepository

class ScheduledCleanWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val scanner = StorageScannerRepository(applicationContext)
        scanner.clearAppCache()
        return Result.success()
    }
}
