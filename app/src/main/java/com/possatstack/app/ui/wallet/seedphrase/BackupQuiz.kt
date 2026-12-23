package com.possatstack.app.ui.wallet.seedphrase

import kotlin.random.Random

data class BackupQuestion(val position: Int, val answer: String, val options: List<String>)

class BackupQuiz private constructor(val questions: List<BackupQuestion>) {
    companion object {
        const val QUESTION_COUNT = 3
        const val OPTION_COUNT = 3
        private val spareWords = listOf("market", "river", "paper")

        fun of(
            words: List<String>,
            random: Random = Random.Default,
        ): BackupQuiz {
            require(words.size >= QUESTION_COUNT) { "A phrase needs at least $QUESTION_COUNT words" }
            val positions = (1..words.size).shuffled(random).take(QUESTION_COUNT).sorted()
            return BackupQuiz(
                positions.map { position ->
                    val answer = words[position - 1]
                    val wrong = (words.distinct().shuffled(random) + spareWords).distinct() - answer
                    BackupQuestion(position, answer, (wrong.take(OPTION_COUNT - 1) + answer).shuffled(random))
                },
            )
        }
    }
}
