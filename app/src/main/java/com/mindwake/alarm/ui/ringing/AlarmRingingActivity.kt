package com.mindwake.alarm.ui.ringing

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlarmOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindwake.alarm.alarm.AlarmForegroundService
import com.mindwake.alarm.alarm.AlarmScheduler
import com.mindwake.alarm.challenge.ChallengeGenerator
import com.mindwake.alarm.challenge.WakeChallenge
import com.mindwake.alarm.model.ChallengeDifficulty
import com.mindwake.alarm.model.ChallengeType
import com.mindwake.alarm.ui.theme.MindWakeColors
import com.mindwake.alarm.ui.theme.MindWakeTheme
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

class AlarmRingingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableLockScreenWake()

        val label = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL) ?: "Wake Up!"
        val challengeType = runCatching {
            ChallengeType.valueOf(intent.getStringExtra(AlarmScheduler.EXTRA_CHALLENGE_TYPE) ?: "MATH")
        }.getOrDefault(ChallengeType.MATH)
        val difficulty = runCatching {
            ChallengeDifficulty.valueOf(intent.getStringExtra(AlarmScheduler.EXTRA_DIFFICULTY) ?: "MEDIUM")
        }.getOrDefault(ChallengeDifficulty.MEDIUM)
        val totalRounds = intent.getIntExtra(AlarmScheduler.EXTRA_CHALLENGE_COUNT, 1).coerceIn(1, 3)

        setContent {
            MindWakeTheme {
                AlarmRingingScreen(
                    label = label,
                    challengeType = challengeType,
                    difficulty = difficulty,
                    totalRounds = totalRounds,
                    onSolvedAll = { dismissAlarm() }
                )
            }
        }
    }

    private fun enableLockScreenWake() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun dismissAlarm() {
        val stopIntent = Intent(this, AlarmForegroundService::class.java).apply {
            action = AlarmForegroundService.ACTION_STOP
        }
        startService(stopIntent)
        finish()
    }
}

@Composable
private fun AlarmRingingScreen(
    label: String,
    challengeType: ChallengeType,
    difficulty: ChallengeDifficulty,
    totalRounds: Int,
    onSolvedAll: () -> Unit
) {
    // Prevent accidental back press from bypassing the wake-up challenge
    BackHandler(enabled = true) {}

    val scope = rememberCoroutineScope()
    var currentRound by remember { mutableIntStateOf(1) }
    var challenge by remember {
        mutableStateOf(ChallengeGenerator.generate(challengeType, difficulty))
    }
    var answerInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val shakeOffset = remember { Animatable(0f) }
    val pulseTransition = rememberInfiniteTransition(label = "ringPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val currentTime = remember {
        LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a", Locale.getDefault()))
    }

    fun submitAnswer() {
        if (ChallengeGenerator.isCorrect(challenge, answerInput)) {
            errorMessage = null
            if (currentRound >= totalRounds) {
                onSolvedAll()
            } else {
                currentRound += 1
                answerInput = ""
                challenge = ChallengeGenerator.generate(challengeType, difficulty)
            }
        } else {
            errorMessage = "Not quite — try again!"
            scope.launch {
                listOf(-18f, 18f, -12f, 12f, -6f, 0f).forEach { target ->
                    shakeOffset.animateTo(target, animationSpec = tween(45))
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2B1410),
                        Color(0xFF101524),
                        MindWakeColors.MidnightBg
                    )
                )
            )
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .scale(pulseScale)
                        .background(
                            color = MindWakeColors.SunriseCoral.copy(alpha = 0.2f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = MindWakeColors.SunriseGold,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = currentTime,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MindWakeColors.TextPrimary
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = MindWakeColors.SunriseGold
                )

                if (totalRounds > 1) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MindWakeColors.CardSurfaceElevated
                    ) {
                        Text(
                            text = "Challenge $currentRound of $totalRounds",
                            style = MaterialTheme.typography.labelMedium,
                            color = MindWakeColors.TextSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Challenge Card
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MindWakeColors.CardSurface,
                border = BorderStroke(1.5.dp, MindWakeColors.SunriseCoral.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (val active = challenge) {
                        is WakeChallenge.Math -> {
                            Text(
                                text = "SOLVE TO STOP ALARM",
                                style = MaterialTheme.typography.labelMedium,
                                color = MindWakeColors.SunriseCoral
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "${active.expression} = ?",
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold,
                                color = MindWakeColors.TextPrimary,
                                textAlign = TextAlign.Center
                            )
                        }

                        is WakeChallenge.RetypeWord -> {
                            Text(
                                text = if (active.caseSensitive) {
                                    "RETYPE EXACTLY (CASE-SENSITIVE)"
                                } else {
                                    "RETYPE THIS WORD TO STOP ALARM"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MindWakeColors.MintSuccess
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            HighlightedWordPreview(
                                target = active.targetWord,
                                typed = answerInput,
                                caseSensitive = active.caseSensitive
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    OutlinedTextField(
                        value = answerInput,
                        onValueChange = { newValue ->
                            // Prevent pasting an entire word in a single jump
                            if (challenge is WakeChallenge.RetypeWord && newValue.length - answerInput.length > 2) {
                                errorMessage = "No pasting! Type it out to wake up."
                            } else {
                                answerInput = newValue
                                errorMessage = null
                            }
                        },
                        placeholder = {
                            Text(
                                text = if (challenge is WakeChallenge.Math) "Enter number" else "Type the word here",
                                color = MindWakeColors.TextMuted
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (challenge is WakeChallenge.Math) {
                                KeyboardType.Number
                            } else {
                                KeyboardType.Ascii
                            },
                            autoCorrectEnabled = false,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { submitAnswer() }),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MindWakeColors.SunriseCoral,
                            unfocusedBorderColor = MindWakeColors.BorderSubtle,
                            focusedContainerColor = MindWakeColors.CardSurfaceElevated,
                            unfocusedContainerColor = MindWakeColors.CardSurfaceElevated,
                            focusedTextColor = MindWakeColors.TextPrimary,
                            unfocusedTextColor = MindWakeColors.TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MindWakeColors.RoseError
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = { submitAnswer() },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MindWakeColors.SunriseCoral,
                            contentColor = Color(0xFF140A04)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AlarmOn,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = if (currentRound >= totalRounds) "Dismiss Alarm" else "Next Challenge",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Bottom subtle hint
            Row(
                modifier = Modifier.padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Back button is locked until the challenge is solved",
                    style = MaterialTheme.typography.labelMedium,
                    color = MindWakeColors.TextMuted
                )
            }
        }
    }
}

@Composable
private fun HighlightedWordPreview(
    target: String,
    typed: String,
    caseSensitive: Boolean
) {
    val annotated = buildAnnotatedString {
        target.forEachIndexed { index, expectedChar ->
            val color = when {
                index >= typed.length -> MindWakeColors.TextPrimary
                caseSensitive && typed[index] == expectedChar -> MindWakeColors.MintSuccess
                !caseSensitive && typed[index].equals(expectedChar, ignoreCase = true) -> MindWakeColors.MintSuccess
                else -> MindWakeColors.RoseError
            }
            withStyle(SpanStyle(color = color)) {
                append(expectedChar)
            }
        }
    }

    Text(
        text = annotated,
        fontSize = 30.sp,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp,
        textAlign = TextAlign.Center
    )
}
