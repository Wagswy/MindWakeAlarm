package com.mindwake.alarm.model

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale

enum class ChallengeType(val displayName: String, val subtitle: String) {
    MATH("Math Problem", "Solve an arithmetic equation"),
    WORD("Retype Word", "Type a random word accurately"),
    RANDOM("Surprise Mix", "Randomly pick Math or Word")
}

enum class ChallengeDifficulty(val displayName: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard")
}

data class AlarmItem(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val label: String = "Morning Alarm",
    val isEnabled: Boolean = true,
    val repeatDays: Set<Int> = emptySet(), // java.time.DayOfWeek values: 1 (Mon) .. 7 (Sun)
    val challengeType: ChallengeType = ChallengeType.MATH,
    val difficulty: ChallengeDifficulty = ChallengeDifficulty.MEDIUM,
    val challengeCount: Int = 1,
    val vibrate: Boolean = true
) {
    fun formattedTime12Hour(): Pair<String, String> {
        val period = if (hour < 12) "AM" else "PM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return String.format(Locale.getDefault(), "%02d:%02d", displayHour, minute) to period
    }

    fun nextTriggerMillis(now: LocalDateTime = LocalDateTime.now()): Long {
        val targetTime = LocalTime.of(hour, minute)
        var candidate = now.withHour(targetTime.hour).withMinute(targetTime.minute)
            .withSecond(0).withNano(0)

        if (repeatDays.isEmpty()) {
            if (!candidate.isAfter(now)) {
                candidate = candidate.plusDays(1)
            }
        } else {
            for (offset in 0..7) {
                val check = candidate.plusDays(offset.toLong())
                val dayVal = check.dayOfWeek.value
                if (repeatDays.contains(dayVal) && check.isAfter(now)) {
                    candidate = check
                    break
                }
            }
        }
        return candidate.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    fun repeatSummary(): String {
        if (repeatDays.isEmpty()) return "Once"
        if (repeatDays.size == 7) return "Every day"
        val weekdays = setOf(
            DayOfWeek.MONDAY.value,
            DayOfWeek.TUESDAY.value,
            DayOfWeek.WEDNESDAY.value,
            DayOfWeek.THURSDAY.value,
            DayOfWeek.FRIDAY.value
        )
        val weekends = setOf(DayOfWeek.SATURDAY.value, DayOfWeek.SUNDAY.value)
        if (repeatDays == weekdays) return "Weekdays"
        if (repeatDays == weekends) return "Weekends"

        val labels = mapOf(
            1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu",
            5 to "Fri", 6 to "Sat", 7 to "Sun"
        )
        return repeatDays.sorted().mapNotNull { labels[it] }.joinToString(", ")
    }
}
