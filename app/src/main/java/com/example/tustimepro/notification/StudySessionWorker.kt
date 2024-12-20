package com.example.tustimepro.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class StudySessionWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val title = inputData.getString("title") ?: "Study Session"
        val message = inputData.getString("message") ?: "Notification"

        val notificationHelper = NotificationHelper(applicationContext)
        notificationHelper.showNotification(title, message, 1)

        return Result.success()
    }
}
