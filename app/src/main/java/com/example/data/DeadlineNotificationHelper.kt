package com.example.data

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.Scheme
import com.example.model.TrackedSchemeDoc
import java.util.concurrent.TimeUnit
import kotlin.math.abs

data class DeadlineReminderTrigger(
    val schemeId: String,
    val requestCode: Int,
    val triggerAtMillis: Long,
    val daysBeforeDeadline: Int,
    val title: String,
    val body: String
)

object DeadlineNotificationHelper {
    const val CHANNEL_ID = "deservers_deadline_alerts"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Scholarship Deadline Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Automatic 7-day and 1-day reminders before tracked scholarship deadlines."
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun computeReminderTriggers(
        scheme: Scheme,
        nowMillis: Long = System.currentTimeMillis()
    ): List<DeadlineReminderTrigger> {
        val window = SchemeDeadlineHelper.computeDeadline(scheme, nowMillis)
        val offsetsDays = listOf(7, 1)
        val baseHash = abs(scheme.id.hashCode()) % 100000
        return offsetsDays.mapIndexedNotNull { index, daysBefore ->
            val candidateMillis = window.targetEpochMs - TimeUnit.DAYS.toMillis(daysBefore.toLong())
            if (candidateMillis <= nowMillis + TimeUnit.MINUTES.toMillis(1)) {
                null
            } else {
                val label = if (daysBefore == 1) "Closes Tomorrow" else "7 Days Left"
                DeadlineReminderTrigger(
                    schemeId = scheme.id,
                    requestCode = baseHash * 10 + index,
                    triggerAtMillis = candidateMillis,
                    daysBeforeDeadline = daysBefore,
                    title = "$label: ${scheme.shortName}",
                    body = "${scheme.portalName} (${window.detailLabel}). Keep your e-Attestation & RD PDFs ready."
                )
            }
        }
    }

    fun scheduleRemindersForTrackedSchemes(
        context: Context,
        trackedSchemes: List<TrackedSchemeDoc>
    ): Int {
        ensureNotificationChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return 0
        var scheduledCount = 0
        val now = System.currentTimeMillis()

        trackedSchemes.forEach { tracked ->
            val scheme = SchemeCatalog.getSchemeById(tracked.schemeId) ?: return@forEach
            val triggers = computeReminderTriggers(scheme, now)
            triggers.forEach { trigger ->
                val intent = Intent(context, DeadlineReminderReceiver::class.java).apply {
                    putExtra(EXTRA_TITLE, trigger.title)
                    putExtra(EXTRA_BODY, trigger.body)
                    putExtra(EXTRA_NOTIFICATION_ID, trigger.requestCode)
                }
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    trigger.requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    trigger.triggerAtMillis,
                    pendingIntent
                )
                scheduledCount++
            }
        }
        return scheduledCount
    }

    fun cancelRemindersForScheme(context: Context, schemeId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val baseHash = abs(schemeId.hashCode()) % 100000
        for (index in 0..1) {
            val requestCode = baseHash * 10 + index
            val intent = Intent(context, DeadlineReminderReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
    }

    fun cancelAllTrackedReminders(context: Context, trackedSchemes: List<TrackedSchemeDoc>) {
        trackedSchemes.forEach { cancelRemindersForScheme(context, it.schemeId) }
    }

    fun showDeadlineNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureNotificationChannel(context)
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun sendPreviewNotification(context: Context, trackedSchemes: List<TrackedSchemeDoc>): Boolean {
        val firstScheme = trackedSchemes.firstNotNullOfOrNull { SchemeCatalog.getSchemeById(it.schemeId) }
        val title = if (firstScheme != null) {
            "Alerts Active: ${firstScheme.shortName}"
        } else {
            "Deservers Deadline Alerts Enabled"
        }
        val body = if (firstScheme != null) {
            val window = SchemeDeadlineHelper.computeDeadline(firstScheme)
            "You'll get 7-day & 1-day alerts for ${trackedSchemes.size} tracked scheme(s). Next window: ${window.detailLabel}"
        } else {
            "Automatic 7-day and 1-day local notifications are enabled for schemes you bookmark."
        }
        return showDeadlineNotification(context, 9001, title, body)
    }
}

class DeadlineReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(DeadlineNotificationHelper.EXTRA_TITLE)
            ?: "Scholarship Deadline Reminder"
        val body = intent.getStringExtra(DeadlineNotificationHelper.EXTRA_BODY)
            ?: "Check your tracked scholarship checklist in Deservers before the portal window closes."
        val notificationId = intent.getIntExtra(DeadlineNotificationHelper.EXTRA_NOTIFICATION_ID, 8001)
        DeadlineNotificationHelper.showDeadlineNotification(context, notificationId, title, body)
    }
}
