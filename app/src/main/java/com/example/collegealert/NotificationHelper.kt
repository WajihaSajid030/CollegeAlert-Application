package com.example.collegealert

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.collegealert.data.Assignment
import com.example.collegealert.data.Event
import java.util.concurrent.TimeUnit

/**
 * The app's one integration: local reminder notifications (WorkManager + notifications).
 * - Event reminder: 1 hour before the event (immediately if the event is less than 1 hour away).
 * - Assignment reminder: 8:00 AM on the due date (immediately if that time has already passed today).
 * If the notification permission is denied nothing crashes: data is still saved, reminders just don't show.
 */
object NotificationHelper {

    const val CHANNEL_ID = "college_alert_reminders"
    private const val ONE_HOUR = 60L * 60L * 1000L
    private const val EIGHT_HOURS = 8L * 60L * 60L * 1000L
    private const val ONE_DAY = 24L * 60L * 60L * 1000L

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "College reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Reminders for events and assignment deadlines" }
            val nm = context.getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }

    /** True when the user has allowed notifications (permission on Android 13+ and not blocked in settings). */
    fun canNotify(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun show(context: Context, notifId: Int, title: String, text: String) {
        if (!canNotify(context)) return
        createChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context, notifId, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        } catch (e: SecurityException) {
            // Permission was revoked in the meantime - ignore, never crash.
        }
    }

    // ---------- scheduling ----------

    fun scheduleEvent(context: Context, event: Event) {
        val name = "event_${event.id}"
        if (event.dateTime < System.currentTimeMillis()) {
            cancel(context, name)
            return
        }
        schedule(
            context, name,
            triggerAt = event.dateTime - ONE_HOUR,
            title = "Upcoming: ${event.title}",
            text = "${event.category} at ${event.location}",
            notifId = event.id.toInt()
        )
    }

    fun cancelEvent(context: Context, eventId: Long) = cancel(context, "event_$eventId")

    fun scheduleAssignment(context: Context, a: Assignment) {
        val name = "assignment_${a.id}"
        if (a.isDone || a.dueDate + ONE_DAY < System.currentTimeMillis()) {
            cancel(context, name)
            return
        }
        schedule(
            context, name,
            triggerAt = a.dueDate + EIGHT_HOURS,
            title = "Assignment due today: ${a.title}",
            text = "Subject: ${a.subject}",
            notifId = 1_000_000 + a.id.toInt()
        )
    }

    fun cancelAssignment(context: Context, assignmentId: Long) = cancel(context, "assignment_$assignmentId")

    private fun schedule(
        context: Context, workName: String, triggerAt: Long,
        title: String, text: String, notifId: Int
    ) {
        val delay = maxOf(0L, triggerAt - System.currentTimeMillis())
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf("title" to title, "text" to text, "notifId" to notifId))
            .build()
        WorkManager.getInstance(context.applicationContext)
            .enqueueUniqueWork(workName, ExistingWorkPolicy.REPLACE, request)
    }

    private fun cancel(context: Context, workName: String) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(workName)
    }
}
