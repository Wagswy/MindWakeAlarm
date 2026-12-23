package com.mindwake.alarm.ui.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindwake.alarm.model.AlarmItem
import com.mindwake.alarm.model.ChallengeDifficulty
import com.mindwake.alarm.model.ChallengeType
import com.mindwake.alarm.ui.theme.MindWakeColors
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmEditorScreen(
    existingAlarm: AlarmItem?,
    onBack: () -> Unit,
    onSave: (
        editingId: Int?,
        hour: Int,
        minute: Int,
        label: String,
        repeatDays: Set<Int>,
        challengeType: ChallengeType,
        difficulty: ChallengeDifficulty,
        challengeCount: Int,
        vibrate: Boolean
    ) -> Unit
) {
    val defaultTime = remember { LocalTime.now().plusMinutes(5) }
    val timePickerState = rememberTimePickerState(
        initialHour = existingAlarm?.hour ?: defaultTime.hour,
        initialMinute = existingAlarm?.minute ?: defaultTime.minute,
        is24Hour = false
    )

    var label by remember { mutableStateOf(existingAlarm?.label ?: "Morning Alarm") }
    var repeatDays by remember { mutableStateOf(existingAlarm?.repeatDays ?: emptySet()) }
    var challengeType by remember { mutableStateOf(existingAlarm?.challengeType ?: ChallengeType.MATH) }
    var difficulty by remember { mutableStateOf(existingAlarm?.difficulty ?: ChallengeDifficulty.MEDIUM) }
    var challengeCount by remember { mutableIntStateOf(existingAlarm?.challengeCount ?: 1) }
    var vibrate by remember { mutableStateOf(existingAlarm?.vibrate ?: true) }

    Scaffold(
        containerColor = MindWakeColors.MidnightBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (existingAlarm == null) "New Alarm" else "Edit Alarm",
                        style = MaterialTheme.typography.titleLarge,
                        color = MindWakeColors.TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MindWakeColors.TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MindWakeColors.MidnightBg
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Time Input Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MindWakeColors.CardSurface,
                border = BorderStroke(1.dp, MindWakeColors.BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    TimeInput(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            timeSelectorSelectedContainerColor = Color(0xFF3A1D12),
                            timeSelectorUnselectedContainerColor = MindWakeColors.CardSurfaceElevated,
                            timeSelectorSelectedContentColor = MindWakeColors.SunriseGold,
                            timeSelectorUnselectedContentColor = MindWakeColors.TextPrimary,
                            periodSelectorSelectedContainerColor = MindWakeColors.SunriseCoral,
                            periodSelectorUnselectedContainerColor = MindWakeColors.CardSurfaceElevated,
                            periodSelectorSelectedContentColor = Color(0xFF140A04),
                            periodSelectorUnselectedContentColor = MindWakeColors.TextSecondary,
                            periodSelectorBorderColor = MindWakeColors.BorderSubtle
                        )
                    )
                }
            }

            // Label Input
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("Alarm Label") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MindWakeColors.SunriseCoral,
                    unfocusedBorderColor = MindWakeColors.BorderSubtle,
                    focusedContainerColor = MindWakeColors.CardSurface,
                    unfocusedContainerColor = MindWakeColors.CardSurface,
                    focusedTextColor = MindWakeColors.TextPrimary,
                    unfocusedTextColor = MindWakeColors.TextPrimary,
                    focusedLabelColor = MindWakeColors.SunriseGold,
                    unfocusedLabelColor = MindWakeColors.TextSecondary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Repeat Days Selector
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "REPEAT DAYS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MindWakeColors.TextMuted
                )
                val days = listOf(
                    1 to "M", 2 to "T", 3 to "W", 4 to "T",
                    5 to "F", 6 to "S", 7 to "S"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    days.forEach { (dayNum, shortName) ->
                        val selected = repeatDays.contains(dayNum)
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MindWakeColors.SunriseCoral
                                    else MindWakeColors.CardSurface
                                )
                                .clickable {
                                    repeatDays = if (selected) repeatDays - dayNum else repeatDays + dayNum
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = shortName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color(0xFF140A04) else MindWakeColors.TextSecondary
                            )
                        }
                    }
                }
            }

            // Wake-Up Challenge Selector
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "WAKE-UP CHALLENGE TO DISMISS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MindWakeColors.TextMuted
                )

                ChallengeType.entries.forEach { option ->
                    val isSelected = challengeType == option
                    val icon = when (option) {
                        ChallengeType.MATH -> Icons.Rounded.Calculate
                        ChallengeType.WORD -> Icons.Rounded.Keyboard
                        ChallengeType.RANDOM -> Icons.Rounded.Shuffle
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) Color(0xFF281B18) else MindWakeColors.CardSurface,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MindWakeColors.SunriseCoral else MindWakeColors.BorderSubtle
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { challengeType = option }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) MindWakeColors.SunriseGold else MindWakeColors.TextSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MindWakeColors.TextPrimary
                                )
                                Text(
                                    text = option.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MindWakeColors.TextSecondary
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = MindWakeColors.SunriseCoral
                                )
                            }
                        }
                    }
                }
            }

            // Difficulty & Rounds
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "DIFFICULTY",
                    style = MaterialTheme.typography.labelMedium,
                    color = MindWakeColors.TextMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ChallengeDifficulty.entries.forEach { diff ->
                        val selected = difficulty == diff
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MindWakeColors.ElectricIndigo else MindWakeColors.CardSurface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MindWakeColors.ElectricIndigo else MindWakeColors.BorderSubtle
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { difficulty = diff }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = diff.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else MindWakeColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Number of Challenges
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "PROBLEMS TO SOLVE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MindWakeColors.TextMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(1, 2, 3).forEach { count ->
                        val selected = challengeCount == count
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) Color(0xFF3A1D12) else MindWakeColors.CardSurface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MindWakeColors.SunriseCoral else MindWakeColors.BorderSubtle
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { challengeCount = count }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$count ${if (count == 1) "Round" else "Rounds"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MindWakeColors.SunriseGold else MindWakeColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Vibration Toggle
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MindWakeColors.CardSurface,
                border = BorderStroke(1.dp, MindWakeColors.BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Vibrate",
                            style = MaterialTheme.typography.titleMedium,
                            color = MindWakeColors.TextPrimary
                        )
                        Text(
                            text = "Pulse vibration while ringing",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MindWakeColors.TextSecondary
                        )
                    }
                    Switch(
                        checked = vibrate,
                        onCheckedChange = { vibrate = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF140A04),
                            checkedTrackColor = MindWakeColors.SunriseCoral
                        )
                    )
                }
            }

            // Save Button
            Button(
                onClick = {
                    onSave(
                        existingAlarm?.id,
                        timePickerState.hour,
                        timePickerState.minute,
                        label,
                        repeatDays,
                        challengeType,
                        difficulty,
                        challengeCount,
                        vibrate
                    )
                },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MindWakeColors.SunriseCoral,
                    contentColor = Color(0xFF140A04)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "Save Alarm",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
