package com.example.collectiontracker.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.collectiontracker.CollectionTrackerApp

/** The background task. WorkManager creates and runs it, even if the app is closed or the phone was restarted */
class WeeklySummaryWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        // Same repository the screens use, taken from the AppContainer
        val repository = (applicationContext as CollectionTrackerApp).container.itemRepository

        return try {
            val count = repository.getItemCount()
            val total = repository.getTotalValue()
            SummaryNotification.show(applicationContext, count, total)
            Result.success()
        } catch (e: Exception) {
            // Temporary problem - try again later
            if (runAttemptCount < MAX_RETRIES) Result.retry() else Result.failure()
        }
    }

    companion object {
        private const val MAX_RETRIES = 3
    }
}