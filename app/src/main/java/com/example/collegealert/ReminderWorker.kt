package com.example.collegealert

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.Worker
import androidx.work.WorkerParameters

/** Runs in the background at the scheduled time and shows the reminder notification. */
class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): ListenableWorker.Result {
        val title = inputData.getString("title") ?: return ListenableWorker.Result.failure()
        val text = inputData.getString("text") ?: ""
        val notifId = inputData.getInt("notifId", 0)
        NotificationHelper.show(applicationContext, notifId, title, text)
        return ListenableWorker.Result.success()
    }
}
