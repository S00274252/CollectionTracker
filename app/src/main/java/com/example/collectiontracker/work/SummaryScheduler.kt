package com.example.collectiontracker.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit

/** Schedules the weekly summary */
interface SummaryScheduler {
    fun scheduleWeekly()
    fun cancel()
    /** Runs the worker once, right now */
    fun runNow()
    /** When the next weekly run is due */
    val nextRunTime: Flow<Long?>
}

/** Hour of the day the summary is sent */
private const val SUMMARY_HOUR = 18

/** How long from [nowMillis] until the next Sunday at 18:00 */
fun millisUntilNextSundayEvening(
    nowMillis: Long,
    timeZone: TimeZone = TimeZone.getDefault()
): Long {
    val now = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
    val target = (now.clone() as Calendar).apply {
        set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        set(Calendar.HOUR_OF_DAY, SUMMARY_HOUR)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    // If that moment is already past or now move to next week
    while (!target.after(now)) {
        target.add(Calendar.WEEK_OF_YEAR, 1)
    }
    return target.timeInMillis - nowMillis
}

/** Real scheduler using WorkManager */
class WorkManagerSummaryScheduler(context: Context) : SummaryScheduler {

    private val workManager = WorkManager.getInstance(context)

    override fun scheduleWeekly() {
        // Don't run on a nearly flat battery
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        // every 7 days, first run next Sunday at 18:00
        val request = PeriodicWorkRequestBuilder<WeeklySummaryWorker>(7, TimeUnit.DAYS)
            .setInitialDelay(
                millisUntilNextSundayEvening(System.currentTimeMillis()),
                TimeUnit.MILLISECONDS
            )
            .setConstraints(constraints)
            .build()

        // switching the setting on twice never creates two schedules.
        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    override fun cancel() {
        workManager.cancelUniqueWork(UNIQUE_WORK_NAME)
    }

    override fun runNow() {
        workManager.enqueue(OneTimeWorkRequestBuilder<WeeklySummaryWorker>().build())
    }

    /** updates when work is scheduled or cancelled */
    override val nextRunTime: Flow<Long?> =
        workManager.getWorkInfosForUniqueWorkFlow(UNIQUE_WORK_NAME).map { infos ->
            infos.firstOrNull { it.state == WorkInfo.State.ENQUEUED }
                ?.nextScheduleTimeMillis
                ?.takeIf { it != Long.MAX_VALUE }   // MAX_VALUE means not known
        }

    companion object {
        const val UNIQUE_WORK_NAME = "weekly_summary"
    }
}