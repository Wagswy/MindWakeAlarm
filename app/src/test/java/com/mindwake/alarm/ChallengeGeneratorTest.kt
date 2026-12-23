package com.mindwake.alarm

import com.mindwake.alarm.challenge.ChallengeGenerator
import com.mindwake.alarm.challenge.WakeChallenge
import com.mindwake.alarm.model.ChallengeDifficulty
import com.mindwake.alarm.model.ChallengeType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ChallengeGeneratorTest {

    @Test
    fun mathChallengeValidatesExactAnswer() {
        val math = ChallengeGenerator.generateMath(ChallengeDifficulty.MEDIUM, Random(42))
        assertTrue(ChallengeGenerator.isCorrect(math, math.expectedAnswer.toString()))
        assertFalse(ChallengeGenerator.isCorrect(math, (math.expectedAnswer + 1).toString()))
        assertFalse(ChallengeGenerator.isCorrect(math, "not-a-number"))
    }

    @Test
    fun easyWordChallengeIsCaseInsensitive() {
        val word = ChallengeGenerator.generateWord(ChallengeDifficulty.EASY, Random(7))
        assertTrue(ChallengeGenerator.isCorrect(word, word.targetWord.uppercase()))
        assertFalse(ChallengeGenerator.isCorrect(word, "${word.targetWord}x"))
    }

    @Test
    fun hardWordChallengeIsCaseSensitive() {
        val word = ChallengeGenerator.generateWord(ChallengeDifficulty.HARD, Random(11))
        assertTrue(ChallengeGenerator.isCorrect(word, word.targetWord))
        assertFalse(ChallengeGenerator.isCorrect(word, word.targetWord.lowercase()))
    }

    @Test
    fun randomChallengeReturnsMathOrWord() {
        val generated = ChallengeGenerator.generate(ChallengeType.RANDOM, ChallengeDifficulty.EASY, Random(99))
        assertTrue(generated is WakeChallenge.Math || generated is WakeChallenge.RetypeWord)
    }
}
