package com.sliit.healsync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class WaterReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    // This is the method that will be called in the background.
    override suspend fun doWork(): Result {
        // Create an instance of the NotificationHelper
        val notificationHelper = NotificationHelper(applicationContext)

        // Show the notification
        notificationHelper.showNotification(
            "Time to Hydrate!",
            "Don't forget to drink a glass of water to stay healthy."
        )

        // Indicate that the work finished successfully
        return Result.success()
    }
}