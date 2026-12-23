package com.mindwake.alarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.mindwake.alarm.data.AlarmRepository

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getIntExtra(AlarmScheduler.EXTRA_ALARM_ID, -1)
        val label = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL) ?: "Wake Up!"
        val challengeType = intent.getStringExtra(AlarmScheduler.EXTRA_CHALLENGE_TYPE) ?: "MATH"
        val difficulty = intent.getStringExtra(AlarmScheduler.EXTRA_DIFFICULTY) ?: "MEDIUM"
        val challengeCount = intent.getIntExtra(AlarmScheduler.EXTRA_CHALLENGE_COUNT, 1)
        val vibrate = intent.getBooleanExtra(AlarmScheduler.EXTRA_VIBRATE, true)

        // Reschedule repeating alarms or disable one-time alarms
        if (alarmId != -1) {
            val repo = AlarmRepository(context)
            val scheduler = AlarmScheduler(context)
            val alarms = repo.loadAlarms().toMutableList()
            val index = alarms.indexOfFirst { it.id == alarmId }
            if (index != -1) {
                val item = alarms[index]
                if (item.repeatDays.isEmpty()) {
                    alarms[index] = item.copy(isEnabled = false)
                    repo.saveAlarms(alarms)
                } else {
                    scheduler.schedule(item)
                }
            }
        }

        val serviceIntent = Intent(context, AlarmForegroundService::class.java).apply {
            action = AlarmForegroundService.ACTION_START
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, label)
            putExtra(AlarmScheduler.EXTRA_CHALLENGE_TYPE, challengeType)
            putExtra(AlarmScheduler.EXTRA_DIFFICULTY, difficulty)
            putExtra(AlarmScheduler.EXTRA_CHALLENGE_COUNT, challengeCount)
            putExtra(AlarmScheduler.EXTRA_VIBRATE, vibrate)
        }
        ContextCompat.startForegroundService(context, serviceIntent)
    }
}
