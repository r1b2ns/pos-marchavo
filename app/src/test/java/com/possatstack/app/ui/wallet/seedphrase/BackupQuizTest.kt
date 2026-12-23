package com.possatstack.app.ui.wallet.seedphrase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BackupQuizTest {
    private val words = List(12) { "word${it + 1}" }

    @Test
    fun `asks for three different words in order`() {
        repeat(200) { seed ->
            val positions = BackupQuiz.of(words, Random(seed)).questions.map { it.position }
            assertEquals(3, positions.toSet().size)
            assertEquals(positions.sorted(), positions)
            assertTrue(positions.all { it in 1..12 })
        }
    }

    @Test
    fun `every question has three different options and only one is right`() {
        repeat(200) { seed ->
            BackupQuiz.of(words, Random(seed)).questions.forEach { question ->
                assertEquals("word${question.position}", question.answer)
                assertEquals(3, question.options.toSet().size)
                assertEquals(1, question.options.count { it == question.answer })
            }
        }
    }

    @Test
    fun `the right option is not always in the same place`() {
        val places =
            (0 until 50).flatMap { seed ->
                BackupQuiz.of(words, Random(seed)).questions.map { it.options.indexOf(it.answer) }
            }
        assertEquals(setOf(0, 1, 2), places.toSet())
    }

    @Test
    fun `repeated words still leave three options`() {
        repeat(50) { seed ->
            BackupQuiz.of(List(11) { "abandon" } + "about", Random(seed)).questions.forEach {
                assertEquals(3, it.options.toSet().size)
            }
        }
    }

    @Test
    fun `needs a real phrase`() {
        assertThrows(IllegalArgumentException::class.java) { BackupQuiz.of(listOf("")) }
    }
}
