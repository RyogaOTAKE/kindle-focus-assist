package com.ryogaotake.kindlefocusassist

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.ryogaotake.kindlefocusassist.BuildConfig
import com.ryogaotake.kindlefocusassist.ui.theme.KindleFocusAssistTheme
import kotlinx.coroutines.launch

class PromptActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val targetPackage = intent.getStringExtra(EXTRA_PACKAGE)
        val repository = SettingsRepository(this)

        setContent {
            KindleFocusAssistTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PromptScreen(
                        onDetourSelected = { durationMillis ->
                            lifecycleScope.launch {
                                val until = System.currentTimeMillis() + durationMillis
                                repository.setDetour(until, targetPackage)
                                DetourAlarmScheduler.schedule(this@PromptActivity, until)
                                if (BuildConfig.DEBUG) {
                                    DetourAlarmScheduler.scheduleDebug(
                                        this@PromptActivity,
                                        System.currentTimeMillis() + 10_000L
                                    )
                                }
                                finish()
                            }
                        },
                        onReturnToReading = {
                            lifecycleScope.launch {
                                repository.clearDetour()
                                DetourAlarmScheduler.cancel(this@PromptActivity)
                                KindleLauncher.openKindle(this@PromptActivity)
                                finish()
                            }
                        },
                        onNotBlocked = {
                            lifecycleScope.launch {
                                if (targetPackage != null) {
                                    repository.removeBlockedPackage(targetPackage)
                                }
                                finish()
                            }
                        },
                        onExitReadingMode = {
                            lifecycleScope.launch {
                                repository.updateReadingMode(false)
                                repository.updatePromptedOnceInSession(false)
                                repository.clearDetour()
                                DetourAlarmScheduler.cancel(this@PromptActivity)
                                DetourAlarmScheduler.cancelDebug(this@PromptActivity)
                                finish()
                            }
                        }
                    )
                }
            }
        }
    }

    companion object {
        private const val EXTRA_PACKAGE = "extra_package"

        fun newIntent(context: Context, packageName: String): Intent {
            return Intent(context, PromptActivity::class.java).putExtra(EXTRA_PACKAGE, packageName)
        }
    }
}

@Composable
private fun PromptScreen(
    onDetourSelected: (Long) -> Unit,
    onReturnToReading: () -> Unit,
    onNotBlocked: () -> Unit,
    onExitReadingMode: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(id = R.string.prompt_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(id = R.string.prompt_subtitle),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(24.dp))

        DetourButton(stringResource(id = R.string.prompt_detour_2)) { onDetourSelected(2 * 60 * 1000L) }
        DetourButton(stringResource(id = R.string.prompt_detour_5)) { onDetourSelected(5 * 60 * 1000L) }
        DetourButton(stringResource(id = R.string.prompt_detour_10)) { onDetourSelected(10 * 60 * 1000L) }
        if (BuildConfig.DEBUG) {
            DetourButton(stringResource(id = R.string.prompt_detour_10s)) { onDetourSelected(10 * 1000L) }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onReturnToReading, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(id = R.string.prompt_back_to_reading))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onExitReadingMode, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(id = R.string.prompt_exit_reading_mode))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onNotBlocked, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(id = R.string.prompt_not_blocked))
        }
    }
}

@Composable
private fun DetourButton(label: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(label)
    }
    Spacer(modifier = Modifier.height(12.dp))
}
