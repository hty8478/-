package com.duonihongo.app

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class NudgeReceiver : BroadcastReceiver() {
    companion object {
        const val PREFS_NAME = "duonihongo_prefs"
        const val KEY_LAST_STUDIED = "last_studied_date"
        const val KEY_LAST_NOTIFIED_SLOT = "last_notified_slot"
        const val CHANNEL_ID = "duonihongo_nudge_channel"

        fun scheduleDailyReminder(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, NudgeReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context, 2001, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Fire every hour on the hour; onReceive filters for 19:00 ~ 23:00
            val cal = Calendar.getInstance().apply {
                add(Calendar.HOUR_OF_DAY, 1)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                cal.timeInMillis,
                AlarmManager.INTERVAL_HOUR,
                pendingIntent
            )
        }

        fun showSystemNotification(context: Context, title: String, body: String) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "키츠네 쌤 학습 독촉 알림",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "저녁 7시~11시 사이 매시간 학습 독촉 알림을 보냅니다."
                }
                manager.createNotificationChannel(channel)
            }

            if (Build.VERSION.SDK_INT >= 33) {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED
                ) {
                    return
                }
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context, 0, launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                android.app.Notification.Builder(context, CHANNEL_ID)
            } else {
                @Suppress("DEPRECATION")
                android.app.Notification.Builder(context)
            }

            val largeIcon = try {
                BitmapFactory.decodeResource(context.resources, context.applicationInfo.icon)
            } catch (e: Exception) {
                null
            }

            builder
                .setSmallIcon(context.applicationInfo.icon)
                .setContentTitle(title)
                .setContentText(body)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)

            if (largeIcon != null) {
                builder.setLargeIcon(largeIcon)
            }

            manager.notify(1001, builder.build())
        }
    }

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            scheduleDailyReminder(context)
            return
        }

        val nowCal = Calendar.getInstance()
        val hour = nowCal.get(Calendar.HOUR_OF_DAY)

        // Only send between 19:00 (7 PM) and 23:00 (11 PM); resets automatically next day
        if (hour < 19 || hour > 23) return

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastStudied = prefs.getString(KEY_LAST_STUDIED, "") ?: ""
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        if (lastStudied == today) return

        val slotKey = "$today-$hour"
        if (prefs.getString(KEY_LAST_NOTIFIED_SLOT, "") == slotKey) return

        val hourlyMessages = listOf(
            "🦊 [오후 7시] 오늘 아직 0문제!" to "키츠네 쌤이 기다려요. 1문제만 가볍게 풀어볼까요?",
            "😤 [오후 8시] 흥! 하루 1문제 약속 잊으셨죠?" to "볼이 빵빵해졌어요! 지금 바로 일본어 하나만 풀어요.",
            "🥺 [오후 9시] 제발 1문제만 풀고 가세요..." to "키츠네 쌤이 초롱초롱한 눈으로 기다리고 있어요!",
            "💦 [오후 10시] 연속 학습 기록이 끊기기 직전!" to "자기 전에 1분만 투자하면 오늘 목표 달성!",
            "😭 [오후 11시] 키츠네 쌤이 결국 울고 있어요!" to "오늘의 마지막 알림! 어서 들어와서 달래주세요!"
        )

        val stageIdx = (hour - 19).coerceIn(0, hourlyMessages.lastIndex)
        val (title, body) = hourlyMessages[stageIdx]

        prefs.edit().putString(KEY_LAST_NOTIFIED_SLOT, slotKey).apply()
        showSystemNotification(context, title, body)
    }
}
