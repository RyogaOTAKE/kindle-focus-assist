package com.ryogaotake.kindlefocusassist

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.ryogaotake.kindlefocusassist.ui.theme.KindleFocusAssistTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KindleFocusAssistTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SettingsScreen()
                }
            }
        }
    }
}

private data class AppInfo(
    val packageName: String,
    val label: String
)

@Composable
private fun SettingsScreen() {
    val context = LocalContext.current
    val repository = remember { SettingsRepository(context) }
    val state by repository.stateFlow.collectAsState(
        initial = SettingsRepository.AppState(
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
    )
    val scope = rememberCoroutineScope()

    val apps by produceState(initialValue = emptyList<AppInfo>()) {
        value = loadLaunchableApps(context.packageManager, context.packageName)
    }

    var defaulted by remember { mutableStateOf(false) }
    LaunchedEffect(apps, state.blockedPackages) {
        if (!defaulted && apps.isNotEmpty() && state.blockedPackages.isEmpty()) {
            val defaults = setOf(
                "com.android.chrome",
                "com.google.android.gm",
                "com.google.android.youtube",
                "com.instagram.android",
                "com.instagram.barcelona"
            )
                .filter { pkg -> apps.any { it.packageName == pkg } }
                .toSet()
            if (defaults.isNotEmpty()) {
                repository.setBlockedPackages(defaults)
            }
            defaulted = true
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        Text(text = stringResource(id = R.string.settings_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Text(text = stringResource(id = R.string.settings_blocked_apps), style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                val allPackages = apps.map { it.packageName }.toSet()
                scope.launch { repository.setBlockedPackages(allPackages) }
            },
            enabled = apps.isNotEmpty()
        ) {
            Text(stringResource(id = R.string.settings_select_all_apps))
        }
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(apps) { app ->
                val checked = app.packageName in state.blockedPackages
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val updated = state.blockedPackages.toMutableSet().apply {
                                if (checked) remove(app.packageName) else add(app.packageName)
                            }
                            scope.launch { repository.setBlockedPackages(updated) }
                        }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { isChecked ->
                            val updated = state.blockedPackages.toMutableSet().apply {
                                if (isChecked) add(app.packageName) else remove(app.packageName)
                            }
                            scope.launch { repository.setBlockedPackages(updated) }
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = app.label, style = MaterialTheme.typography.bodyLarge)
                }
                HorizontalDivider()
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = stringResource(id = R.string.settings_frequency), style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        val frequencyOptions = listOf(
            PromptFrequency.EVERY_TIME to "毎回",
            PromptFrequency.ONCE_PER_SESSION to "読書中最初の1回のみ",
            PromptFrequency.INTERVAL_10 to "10分に1回",
            PromptFrequency.INTERVAL_30 to "30分に1回",
            PromptFrequency.INTERVAL_60 to "60分に1回"
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            frequencyOptions.forEach { (frequency, label) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            scope.launch { repository.setPromptFrequency(frequency) }
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = state.promptFrequency == frequency,
                        onClick = { scope.launch { repository.setPromptFrequency(frequency) } }
                    )
                    Text(text = label)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = stringResource(id = R.string.settings_accessibility_hint), style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = {
            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }) {
            Text(stringResource(id = R.string.settings_open_accessibility))
        }

        NotificationPermissionSection()
    }
}

@Composable
private fun NotificationPermissionSection() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var requestedOnce by remember { mutableStateOf(false) }

    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasPermission && !requestedOnce) {
            requestedOnce = true
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    if (!hasPermission) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(id = R.string.settings_notification_hint),
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
            Text(stringResource(id = R.string.settings_notification_permission))
        }
    }
}

private fun loadLaunchableApps(packageManager: PackageManager, selfPackage: String): List<AppInfo> {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val resolveInfos = packageManager.queryIntentActivities(intent, 0)
    return resolveInfos.mapNotNull { info ->
        val packageName = info.activityInfo.packageName
        if (packageName == selfPackage) return@mapNotNull null
        if (packageName == KindleLauncher.KINDLE_PACKAGE) return@mapNotNull null
        val label = info.loadLabel(packageManager)?.toString() ?: packageName
        AppInfo(packageName, label)
    }.sortedBy { it.label.lowercase() }
}
