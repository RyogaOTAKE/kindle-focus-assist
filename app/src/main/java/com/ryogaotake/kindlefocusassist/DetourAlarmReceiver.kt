package com.ryogaotake.kindlefocusassist

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DetourAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action
        val repository = SettingsRepository(context)
        val pendingResult = goAsync()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        scope.launch {
            try {
                val state = repository.stateFlow.first()
                val isKindleForeground = state.lastForegroundPackage == KindleLauncher.KINDLE_PACKAGE
                when (action) {
                    ACTION_OPEN_KINDLE -> {
                        NotificationUtils.cancelAll(context)
                        KindleLauncher.openKindle(context)
                    }
                    ACTION_EXTEND_DETOUR -> {
                        NotificationUtils.cancelAll(context)
                        val now = System.currentTimeMillis()
                        val newUntil = now + EXTEND_MINUTES * 60 * 1000L
                        repository.setDetour(newUntil, state.detourPackage)
                        DetourAlarmScheduler.schedule(context, newUntil)
                    }
                    ACTION_DEBUG_NOTIFY -> {
                        if (!isKindleForeground) {
                            NotificationUtils.ensureChannel(context)
                            val noopIntent = PendingIntent.getBroadcast(
                                context,
                                REQUEST_NOOP,
                                Intent(context, DetourAlarmReceiver::class.java).setAction(ACTION_NOOP),
                                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                            )
                            NotificationUtils.notifyDebug(context, noopIntent)
                        }
                    }
                    ACTION_NOOP -> {
                        NotificationUtils.cancelAll(context)
                        // No-op: keep the current foreground app when notification is tapped.
                    }
                    else -> {
                        if (!isKindleForeground) {
                            NotificationUtils.ensureChannel(context)
                            val openIntent = PendingIntent.getBroadcast(
                                context,
                                REQUEST_OPEN_KINDLE,
                                Intent(context, DetourAlarmReceiver::class.java).setAction(ACTION_OPEN_KINDLE),
                                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                            )
                            val extendIntent = PendingIntent.getBroadcast(
                                context,
                                REQUEST_EXTEND,
                                Intent(context, DetourAlarmReceiver::class.java).setAction(ACTION_EXTEND_DETOUR),
                                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                            )
                            NotificationUtils.notifyDetourEnded(context, openIntent, openIntent, extendIntent)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_OPEN_KINDLE = "com.ryogaotake.kindlefocusassist.action.OPEN_KINDLE"
        const val ACTION_EXTEND_DETOUR = "com.ryogaotake.kindlefocusassist.action.EXTEND_DETOUR"
        const val ACTION_DEBUG_NOTIFY = "com.ryogaotake.kindlefocusassist.action.DEBUG_NOTIFY"
        const val ACTION_NOOP = "com.ryogaotake.kindlefocusassist.action.NOOP"
        private const val REQUEST_OPEN_KINDLE = 3001
        private const val REQUEST_EXTEND = 3002
        private const val REQUEST_NOOP = 3003
        private const val EXTEND_MINUTES = 2L
    }
}
