package com.ryogaotake.kindlefocusassist

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppMonitorAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val handler = Handler(Looper.getMainLooper())
    private var currentForegroundPackage: String? = null
    private lateinit var repository: SettingsRepository

    private var latestState = SettingsRepository.AppState(
        readingMode = false,
        lastSeenKindleAt = 0L,
        detourUntil = 0L,
        detourPackage = null,
        lastPromptAt = 0L,
        promptedOnceInSession = false,
        blockedPackages = emptySet(),
        promptFrequency = PromptFrequency.EVERY_TIME,
        lastForegroundPackage = null
    )

    private val readingModeOffRunnable = Runnable {
        val state = latestState
        val now = System.currentTimeMillis()
        if (currentForegroundPackage == KindleLauncher.KINDLE_PACKAGE) return@Runnable
        if (isDetourActive(state, now)) return@Runnable
        if (state.readingMode && now - state.lastSeenKindleAt >= READING_MODE_GRACE_MS) {
            latestState = state.copy(readingMode = false)
            serviceScope.launch {
                repository.updateReadingMode(false)
            }
        }
    }

    override fun onServiceConnected() {
        repository = SettingsRepository(this)
        serviceScope.launch {
            repository.stateFlow.collect { state ->
                latestState = state
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return
        if (packageName == this.packageName) return

        val previousPackage = currentForegroundPackage
        currentForegroundPackage = packageName
        val now = System.currentTimeMillis()
        var state = latestState

        state = state.copy(lastForegroundPackage = packageName)
        latestState = state
        serviceScope.launch {
            repository.updateLastForegroundPackage(packageName)
        }

        if (previousPackage == KindleLauncher.KINDLE_PACKAGE &&
            packageName != KindleLauncher.KINDLE_PACKAGE
        ) {
            state = state.copy(lastSeenKindleAt = now)
            latestState = state
            serviceScope.launch {
                repository.updateLastSeenKindleAt(now)
            }
        }

        if (packageName == KindleLauncher.KINDLE_PACKAGE) {
            handler.removeCallbacks(readingModeOffRunnable)
            latestState = state.copy(
                readingMode = true,
                lastSeenKindleAt = now,
                promptedOnceInSession = false
            )
            serviceScope.launch {
                repository.updateReadingMode(true)
                repository.updateLastSeenKindleAt(now)
                repository.updatePromptedOnceInSession(false)
                repository.clearDetour()
            }
            DetourAlarmScheduler.cancel(this)
            DetourAlarmScheduler.cancelDebug(this)
            return
        }

        if (!state.readingMode) return

        if (!isDetourActive(state, now)) {
            scheduleReadingModeOffCheck(state.lastSeenKindleAt)
        }

        if (shouldPrompt(state, packageName, now)) {
            latestState = state.copy(lastPromptAt = now, promptedOnceInSession = true)
            serviceScope.launch {
                repository.updateLastPromptAt(now)
                repository.updatePromptedOnceInSession(true)
            }
            startPromptActivity(packageName)
        }
    }

    override fun onInterrupt() = Unit

    private fun scheduleReadingModeOffCheck(lastSeenKindleAt: Long) {
        handler.removeCallbacks(readingModeOffRunnable)
        val triggerAt = lastSeenKindleAt + READING_MODE_GRACE_MS
        val delay = (triggerAt - System.currentTimeMillis()).coerceAtLeast(0L)
        handler.postDelayed(readingModeOffRunnable, delay)
    }

    private fun isDetourActive(state: SettingsRepository.AppState, now: Long): Boolean {
        return state.detourUntil > now
    }

    private fun shouldPrompt(
        state: SettingsRepository.AppState,
        packageName: String,
        now: Long
    ): Boolean {
        if (packageName !in state.blockedPackages) return false
        if (isDetourActive(state, now) && packageName == state.detourPackage) return false
        return when (state.promptFrequency) {
            PromptFrequency.EVERY_TIME -> true
            PromptFrequency.ONCE_PER_SESSION -> !state.promptedOnceInSession
            PromptFrequency.INTERVAL_10,
            PromptFrequency.INTERVAL_30,
            PromptFrequency.INTERVAL_60 -> {
                val interval = state.promptFrequency.intervalMillis() ?: return true
                now - state.lastPromptAt >= interval
            }
        }
    }

    private fun startPromptActivity(packageName: String) {
        val intent = PromptActivity.newIntent(this, packageName)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    companion object {
        private const val READING_MODE_GRACE_MS = 30_000L
    }
}
