package com.ryogaotake.kindlefocusassist

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

object DetourAlarmScheduler {
    private const val REQUEST_CODE_DETOUR = 4001
    private const val REQUEST_CODE_DEBUG = 4002
    private const val TAG = "DetourAlarmScheduler"

    fun schedule(context: Context, triggerAtMillis: Long) {
        scheduleInternal(context, triggerAtMillis, REQUEST_CODE_DETOUR, null)
    }

    fun scheduleDebug(context: Context, triggerAtMillis: Long) {
        scheduleInternal(context, triggerAtMillis, REQUEST_CODE_DEBUG, DetourAlarmReceiver.ACTION_DEBUG_NOTIFY)
    }

    private fun scheduleInternal(
        context: Context,
        triggerAtMillis: Long,
        requestCode: Int,
        action: String?
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DetourAlarmReceiver::class.java).apply {
            if (action != null) {
                this.action = action
            }
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            Log.w(TAG, "Exact alarm not permitted. Falling back to inexact alarm.", e)
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DetourAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_DETOUR,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun cancelDebug(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DetourAlarmReceiver::class.java).apply {
            action = DetourAlarmReceiver.ACTION_DEBUG_NOTIFY
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_DEBUG,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
