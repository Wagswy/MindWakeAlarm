package com.mindwake.alarm.viewmodel

import android.app.Application
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import com.mindwake.alarm.alarm.AlarmForegroundService
import com.mindwake.alarm.alarm.AlarmScheduler
import com.mindwake.alarm.data.AlarmRepository
import com.mindwake.alarm.model.AlarmItem
import com.mindwake.alarm.model.ChallengeDifficulty
import com.mindwake.alarm.model.ChallengeType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AlarmViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AlarmRepository(application)
    private val scheduler = AlarmScheduler(application)

    private val _alarms = MutableStateFlow(repository.loadAlarms())
    val alarms: StateFlow<List<AlarmItem>> = _alarms.asStateFlow()

    fun refresh() {
        _alarms.value = repository.loadAlarms()
    }

    fun canScheduleExactAlarms(): Boolean = scheduler.canScheduleExactAlarms()

    fun toggleAlarm(id: Int, enabled: Boolean) {
        val updated = _alarms.value.map { alarm ->
            if (alarm.id == id) {
                val copy = alarm.copy(isEnabled = enabled)
                if (enabled) scheduler.schedule(copy) else scheduler.cancel(copy.id)
                copy
            } else {
                alarm
            }
        }
        persist(updated)
    }

    fun saveAlarm(
        editingId: Int?,
        hour: Int,
        minute: Int,
        label: String,
        repeatDays: Set<Int>,
        challengeType: ChallengeType,
        difficulty: ChallengeDifficulty,
        challengeCount: Int,
        vibrate: Boolean
    ) {
        val current = _alarms.value.toMutableList()
        val id = editingId ?: repository.nextId(current)
        val newAlarm = AlarmItem(
            id = id,
            hour = hour,
            minute = minute,
            label = label.trim().ifEmpty { "Wake Up" },
            isEnabled = true,
            repeatDays = repeatDays,
            challengeType = challengeType,
            difficulty = difficulty,
            challengeCount = challengeCount.coerceIn(1, 3),
            vibrate = vibrate
        )

        val existingIndex = current.indexOfFirst { it.id == id }
        if (existingIndex >= 0) {
            current[existingIndex] = newAlarm
        } else {
            current.add(newAlarm)
        }

        scheduler.schedule(newAlarm)
        persist(current.sortedWith(compareBy<AlarmItem> { it.hour }.thenBy { it.minute }))
    }

    fun deleteAlarm(id: Int) {
        scheduler.cancel(id)
        val updated = _alarms.value.filterNot { it.id == id }
        persist(updated)
    }

    fun triggerTestAlarm(alarm: AlarmItem) {
        val ctx = getApplication<Application>()
        val intent = Intent(ctx, AlarmForegroundService::class.java).apply {
            action = AlarmForegroundService.ACTION_START
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, -1)
            putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, "${alarm.label} (Preview)")
            putExtra(AlarmScheduler.EXTRA_CHALLENGE_TYPE, alarm.challengeType.name)
            putExtra(AlarmScheduler.EXTRA_DIFFICULTY, alarm.difficulty.name)
            putExtra(AlarmScheduler.EXTRA_CHALLENGE_COUNT, alarm.challengeCount)
            putExtra(AlarmScheduler.EXTRA_VIBRATE, alarm.vibrate)
        }
        ContextCompat.startForegroundService(ctx, intent)
    }

    private fun persist(list: List<AlarmItem>) {
        repository.saveAlarms(list)
        _alarms.value = list
    }
}
