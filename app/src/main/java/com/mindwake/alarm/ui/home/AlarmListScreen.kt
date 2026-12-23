package com.mindwake.alarm.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindwake.alarm.model.AlarmItem
import com.mindwake.alarm.model.ChallengeType
import com.mindwake.alarm.ui.theme.MindWakeColors
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun AlarmListScreen(
    alarms: List<AlarmItem>,
    onAddClick: () -> Unit,
    onEditClick: (AlarmItem) -> Unit,
    onToggleAlarm: (Int, Boolean) -> Unit,
    onDeleteAlarm: (Int) -> Unit,
    onTestAlarm: (AlarmItem) -> Unit
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000L)
        }
    }

    val nextAlarmCountdown = remember(alarms, now) {
        val nextMillis = alarms
            .filter { it.isEnabled }
            .minOfOrNull { it.nextTriggerMillis(now) }
            ?: return@remember null
        val nextTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(nextMillis), ZoneId.systemDefault())
        val diff = Duration.between(now, nextTime)
        val hours = diff.toHours()
        val minutes = diff.toMinutes() % 60
        when {
            hours > 0 -> "Next alarm in ${hours}h ${minutes}m"
            minutes > 0 -> "Next alarm in ${minutes}m"
            else -> "Next alarm in < 1m"
        }
    }

    Scaffold(
        containerColor = MindWakeColors.MidnightBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                shape = CircleShape,
                containerColor = MindWakeColors.SunriseCoral,
                contentColor = Color(0xFF140A04),
                modifier = Modifier.size(62.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add Alarm",
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LiveClockHero(now = now, nextCountdown = nextAlarmCountdown)
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "YOUR ALARMS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MindWakeColors.TextMuted
                    )
                    Text(
                        text = "${alarms.count { it.isEnabled }} active",
                        style = MaterialTheme.typography.labelMedium,
                        color = MindWakeColors.SunriseGold
                    )
                }
            }

            if (alarms.isEmpty()) {
                item {
                    EmptyAlarmState(onAddClick = onAddClick)
                }
            } else {
                items(alarms, key = { it.id }) { alarm ->
                    AlarmCard(
                        alarm = alarm,
                        onClick = { onEditClick(alarm) },
                        onToggle = { enabled -> onToggleAlarm(alarm.id, enabled) },
                        onDelete = { onDeleteAlarm(alarm.id) },
                        onTest = { onTestAlarm(alarm) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveClockHero(
    now: LocalDateTime,
    nextCountdown: String?
) {
    val timeFormatter = remember { DateTimeFormatter.ofPattern("hh:mm", Locale.getDefault()) }
    val secFormatter = remember { DateTimeFormatter.ofPattern(":ss a", Locale.getDefault()) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault()) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1A233A),
                        Color(0xFF121829),
                        Color(0xFF1E1A2B)
                    )
                )
            )
            .padding(horizontal = 24.dp, vertical = 26.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Alarm,
                    contentDescription = null,
                    tint = MindWakeColors.SunriseCoral,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "MINDWAKE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MindWakeColors.SunriseCoral,
                    letterSpacing = 1.6.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = now.format(timeFormatter),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MindWakeColors.TextPrimary
                )
                Text(
                    text = now.format(secFormatter),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MindWakeColors.TextSecondary,
                    modifier = Modifier.padding(start = 6.dp, bottom = 9.dp)
                )
            }

            Text(
                text = now.format(dateFormatter),
                style = MaterialTheme.typography.bodyMedium,
                color = MindWakeColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = if (nextCountdown != null) Color(0xFF2D1E1B) else Color(0xFF1D263B),
                border = BorderStroke(
                    1.dp,
                    if (nextCountdown != null) MindWakeColors.SunriseCoral.copy(alpha = 0.45f)
                    else MindWakeColors.BorderSubtle
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = if (nextCountdown != null) MindWakeColors.SunriseGold else MindWakeColors.TextMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = nextCountdown ?: "No upcoming alarms",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (nextCountdown != null) MindWakeColors.SunriseGold else MindWakeColors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun AlarmCard(
    alarm: AlarmItem,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onTest: () -> Unit
) {
    val (timeText, period) = alarm.formattedTime12Hour()
    val borderColor by animateColorAsState(
        targetValue = if (alarm.isEnabled) MindWakeColors.SunriseCoral.copy(alpha = 0.5f)
        else MindWakeColors.BorderSubtle,
        label = "cardBorder"
    )
    val timeColor by animateColorAsState(
        targetValue = if (alarm.isEnabled) MindWakeColors.TextPrimary else MindWakeColors.TextMuted,
        label = "timeColor"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MindWakeColors.CardSurface),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = alarm.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (alarm.isEnabled) MindWakeColors.TextPrimary else MindWakeColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = timeText,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = timeColor,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFeatureSettings = "tnum"
                            )
                        )
                        Text(
                            text = period,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (alarm.isEnabled) MindWakeColors.SunriseGold else MindWakeColors.TextMuted,
                            modifier = Modifier.padding(start = 6.dp, bottom = 5.dp)
                        )
                    }
                }

                Switch(
                    checked = alarm.isEnabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF140A04),
                        checkedTrackColor = MindWakeColors.SunriseCoral,
                        uncheckedThumbColor = MindWakeColors.TextSecondary,
                        uncheckedTrackColor = MindWakeColors.CardSurfaceElevated,
                        uncheckedBorderColor = MindWakeColors.BorderSubtle
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChallengeBadge(alarm = alarm)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MindWakeColors.CardSurfaceElevated
                    ) {
                        Text(
                            text = alarm.repeatSummary(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MindWakeColors.TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onTest, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Preview Alarm",
                            tint = MindWakeColors.SunriseGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete Alarm",
                            tint = MindWakeColors.TextMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChallengeBadge(alarm: AlarmItem) {
    val (icon, tint, bg) = when (alarm.challengeType) {
        ChallengeType.MATH -> Triple(
            Icons.Rounded.Calculate,
            Color(0xFFA5B4FC),
            Color(0xFF1E224A)
        )
        ChallengeType.WORD -> Triple(
            Icons.Rounded.Keyboard,
            Color(0xFF6EE7B7),
            Color(0xFF102E28)
        )
        ChallengeType.RANDOM -> Triple(
            Icons.Rounded.Shuffle,
            MindWakeColors.SunriseGold,
            Color(0xFF332314)
        )
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "${alarm.challengeType.displayName.split(" ").first()} · ${alarm.difficulty.displayName}",
                style = MaterialTheme.typography.labelMedium,
                color = tint
            )
        }
    }
}

@Composable
private fun EmptyAlarmState(onAddClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAddClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MindWakeColors.CardSurface),
        border = BorderStroke(1.dp, MindWakeColors.BorderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.Alarm,
                contentDescription = null,
                tint = MindWakeColors.SunriseCoral,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No alarms yet",
                style = MaterialTheme.typography.titleLarge,
                color = MindWakeColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tap + to create a smart alarm with a Math or Word wake-up challenge.",
                style = MaterialTheme.typography.bodyMedium,
                color = MindWakeColors.TextSecondary
            )
        }
    }
}
