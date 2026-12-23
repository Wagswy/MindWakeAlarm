package com.mindwake.alarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mindwake.alarm.data.AlarmRepository

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                val repo = AlarmRepository(context)
                val scheduler = AlarmScheduler(context)
                repo.loadAlarms()
                    .filter { it.isEnabled }
                    .forEach { scheduler.schedule(it) }
            }
        }
    }
}
