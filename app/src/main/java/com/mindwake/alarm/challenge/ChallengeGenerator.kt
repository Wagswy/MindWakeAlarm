package com.mindwake.alarm.challenge

import com.mindwake.alarm.model.ChallengeDifficulty
import com.mindwake.alarm.model.ChallengeType
import kotlin.random.Random

sealed class WakeChallenge {
    data class Math(
        val expression: String,
        val expectedAnswer: Int
    ) : WakeChallenge()

    data class RetypeWord(
        val targetWord: String,
        val caseSensitive: Boolean
    ) : WakeChallenge()
}

object ChallengeGenerator {

    private val easyWords = listOf(
        "awake", "shine", "focus", "spark", "fresh", "bloom",
        "clear", "drift", "flame", "gleam", "light", "pulse",
        "river", "solar", "swift", "vivid", "zenith", "crest"
    )

    private val mediumWords = listOf(
        "daybreak", "momentum", "radiance", "sunburst", "velocity",
        "clarity", "horizon", "espresso", "marathon", "catalyst",
        "magnetic", "luminous", "vigorous", "altitude", "spectrum",
        "dynamic", "resolute", "vibrant", "energize", "breakout"
    )

    private val hardWords = listOf(
        "RiseAndShine", "SolarFlare9", "WakeUpFast7", "BrightDawn4",
        "ZeroSnooze8", "SharpMind24", "MorningRun5", "FreshStart3",
        "ClearFocus6", "EarlyBird42", "FullEnergy9", "NewHorizon1"
    )

    fun generate(
        type: ChallengeType,
        difficulty: ChallengeDifficulty,
        random: Random = Random.Default
    ): WakeChallenge {
        val resolvedType = when (type) {
            ChallengeType.RANDOM -> if (random.nextBoolean()) ChallengeType.MATH else ChallengeType.WORD
            else -> type
        }
        return when (resolvedType) {
            ChallengeType.MATH -> generateMath(difficulty, random)
            ChallengeType.WORD -> generateWord(difficulty, random)
            ChallengeType.RANDOM -> generateMath(difficulty, random)
        }
    }

    fun generateMath(
        difficulty: ChallengeDifficulty,
        random: Random = Random.Default
    ): WakeChallenge.Math {
        return when (difficulty) {
            ChallengeDifficulty.EASY -> {
                val a = random.nextInt(11, 45)
                val b = random.nextInt(7, 35)
                if (random.nextBoolean()) {
                    WakeChallenge.Math("$a + $b", a + b)
                } else {
                    val high = maxOf(a, b)
                    val low = minOf(a, b)
                    WakeChallenge.Math("$high − $low", high - low)
                }
            }

            ChallengeDifficulty.MEDIUM -> {
                val a = random.nextInt(6, 15)
                val b = random.nextInt(4, 12)
                val c = random.nextInt(5, 25)
                if (random.nextBoolean()) {
                    WakeChallenge.Math("($a × $b) + $c", a * b + c)
                } else {
                    val product = a * b
                    val sub = minOf(c, product - 1)
                    WakeChallenge.Math("($a × $b) − $sub", product - sub)
                }
            }

            ChallengeDifficulty.HARD -> {
                val a = random.nextInt(12, 24)
                val b = random.nextInt(5, 13)
                val c = random.nextInt(15, 60)
                if (random.nextBoolean()) {
                    WakeChallenge.Math("($a × $b) + $c", a * b + c)
                } else {
                    val product = a * b
                    val sub = minOf(c, product - 5)
                    WakeChallenge.Math("($a × $b) − $sub", product - sub)
                }
            }
        }
    }

    fun generateWord(
        difficulty: ChallengeDifficulty,
        random: Random = Random.Default
    ): WakeChallenge.RetypeWord {
        return when (difficulty) {
            ChallengeDifficulty.EASY -> WakeChallenge.RetypeWord(
                targetWord = easyWords[random.nextInt(easyWords.size)],
                caseSensitive = false
            )

            ChallengeDifficulty.MEDIUM -> WakeChallenge.RetypeWord(
                targetWord = mediumWords[random.nextInt(mediumWords.size)],
                caseSensitive = false
            )

            ChallengeDifficulty.HARD -> WakeChallenge.RetypeWord(
                targetWord = hardWords[random.nextInt(hardWords.size)],
                caseSensitive = true
            )
        }
    }

    fun isCorrect(challenge: WakeChallenge, input: String): Boolean {
        val trimmed = input.trim()
        return when (challenge) {
            is WakeChallenge.Math -> trimmed.toIntOrNull() == challenge.expectedAnswer
            is WakeChallenge.RetypeWord -> {
                if (challenge.caseSensitive) {
                    trimmed == challenge.targetWord
                } else {
                    trimmed.equals(challenge.targetWord, ignoreCase = true)
                }
            }
        }
    }
}
