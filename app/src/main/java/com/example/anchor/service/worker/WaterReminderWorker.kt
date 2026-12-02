package com.example.anchor.service.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.anchor.util.NotificationHelper
import com.example.anchor.util.ReminderSettings
import java.util.Calendar

class WaterReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val startHour = ReminderSettings.startHour(applicationContext)
        val endHour = ReminderSettings.endHour(applicationContext)

        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        val insideRange = currentHour in startHour until endHour
        val allowed = NotificationHelper.hasPermission(applicationContext)

        if (insideRange && allowed) {
            NotificationHelper.waterRminderNotification(applicationContext)
        }

        return Result.success()
    }
}
