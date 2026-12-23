package com.mindwake.alarm

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.mindwake.alarm.model.AlarmItem
import com.mindwake.alarm.ui.editor.AlarmEditorScreen
import com.mindwake.alarm.ui.home.AlarmListScreen
import com.mindwake.alarm.ui.theme.MindWakeTheme
import com.mindwake.alarm.viewmodel.AlarmViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: AlarmViewModel by viewModels()

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Granted or denied; full-screen alarm still attempts launch */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestPermissionsIfNeeded()

        setContent {
            MindWakeTheme {
                val alarms by viewModel.alarms.collectAsState()
                var isEditing by remember { mutableStateOf(false) }
                var selectedAlarm by remember { mutableStateOf<AlarmItem?>(null) }

                if (isEditing) {
                    AlarmEditorScreen(
                        existingAlarm = selectedAlarm,
                        onBack = {
                            isEditing = false
                            selectedAlarm = null
                        },
                        onSave = { id, hour, minute, label, days, type, diff, count, vibrate ->
                            if (!viewModel.canScheduleExactAlarms() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = Uri.parse("package:$packageName")
                                }
                                runCatching { startActivity(intent) }
                            }
                            viewModel.saveAlarm(id, hour, minute, label, days, type, diff, count, vibrate)
                            isEditing = false
                            selectedAlarm = null
                        }
                    )
                } else {
                    AlarmListScreen(
                        alarms = alarms,
                        onAddClick = {
                            selectedAlarm = null
                            isEditing = true
                        },
                        onEditClick = { alarm ->
                            selectedAlarm = alarm
                            isEditing = true
                        },
                        onToggleAlarm = { id, enabled -> viewModel.toggleAlarm(id, enabled) },
                        onDeleteAlarm = { id -> viewModel.deleteAlarm(id) },
                        onTestAlarm = { alarm -> viewModel.triggerTestAlarm(alarm) }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }

    private fun requestPermissionsIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
