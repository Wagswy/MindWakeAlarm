package com.mindwake.alarm.data

import android.content.Context
import com.mindwake.alarm.model.AlarmItem
import com.mindwake.alarm.model.ChallengeDifficulty
import com.mindwake.alarm.model.ChallengeType
import org.json.JSONArray
import org.json.JSONObject

class AlarmRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadAlarms(): List<AlarmItem> {
        val raw = prefs.getString(KEY_ALARMS, null) ?: return defaultSeedAlarms()
        return try {
            val array = JSONArray(raw)
            val result = mutableListOf<AlarmItem>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val daysArr = obj.optJSONArray("repeatDays") ?: JSONArray()
                val days = mutableSetOf<Int>()
                for (j in 0 until daysArr.length()) {
                    days.add(daysArr.getInt(j))
                }
                result.add(
                    AlarmItem(
                        id = obj.getInt("id"),
                        hour = obj.getInt("hour"),
                        minute = obj.getInt("minute"),
                        label = obj.optString("label", "Alarm"),
                        isEnabled = obj.optBoolean("isEnabled", true),
                        repeatDays = days,
                        challengeType = runCatching {
                            ChallengeType.valueOf(obj.optString("challengeType", "MATH"))
                        }.getOrDefault(ChallengeType.MATH),
                        difficulty = runCatching {
                            ChallengeDifficulty.valueOf(obj.optString("difficulty", "MEDIUM"))
                        }.getOrDefault(ChallengeDifficulty.MEDIUM),
                        challengeCount = obj.optInt("challengeCount", 1).coerceIn(1, 3),
                        vibrate = obj.optBoolean("vibrate", true)
                    )
                )
            }
            result.sortedWith(compareBy<AlarmItem> { it.hour }.thenBy { it.minute })
        } catch (_: Exception) {
            defaultSeedAlarms()
        }
    }

    fun saveAlarms(alarms: List<AlarmItem>) {
        val array = JSONArray()
        alarms.forEach { alarm ->
            val obj = JSONObject().apply {
                put("id", alarm.id)
                put("hour", alarm.hour)
                put("minute", alarm.minute)
                put("label", alarm.label)
                put("isEnabled", alarm.isEnabled)
                put("repeatDays", JSONArray(alarm.repeatDays.sorted()))
                put("challengeType", alarm.challengeType.name)
                put("difficulty", alarm.difficulty.name)
                put("challengeCount", alarm.challengeCount)
                put("vibrate", alarm.vibrate)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_ALARMS, array.toString()).apply()
    }

    fun nextId(current: List<AlarmItem>): Int {
        return (current.maxOfOrNull { it.id } ?: 100) + 1
    }

    private fun defaultSeedAlarms(): List<AlarmItem> {
        val defaults = listOf(
            AlarmItem(
                id = 101,
                hour = 7,
                minute = 0,
                label = "Morning Workout",
                isEnabled = false,
                repeatDays = setOf(1, 2, 3, 4, 5),
                challengeType = ChallengeType.MATH,
                difficulty = ChallengeDifficulty.MEDIUM,
                challengeCount = 1,
                vibrate = true
            ),
            AlarmItem(
                id = 102,
                hour = 8,
                minute = 30,
                label = "Weekend Coffee",
                isEnabled = false,
                repeatDays = setOf(6, 7),
                challengeType = ChallengeType.WORD,
                difficulty = ChallengeDifficulty.EASY,
                challengeCount = 1,
                vibrate = true
            )
        )
        saveAlarms(defaults)
        return defaults
    }

    companion object {
        private const val PREFS_NAME = "mindwake_alarm_prefs"
        private const val KEY_ALARMS = "alarms_json"
    }
}
