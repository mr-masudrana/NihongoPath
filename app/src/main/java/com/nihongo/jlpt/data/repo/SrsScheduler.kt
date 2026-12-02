package com.nihongo.jlpt.data.repo

import com.nihongo.jlpt.data.db.SrsCardEntity
import kotlin.math.max
import kotlin.math.roundToInt

enum class Grade { AGAIN, HARD, GOOD, EASY }

/** Simplified SM-2. Pure function: easy to unit-test. */
object SrsScheduler {
    private const val DAY_MS = 86_400_000L
    private const val RELEARN_MS = 10 * 60_000L

    fun review(card: SrsCardEntity, grade: Grade, now: Long): SrsCardEntity {
        if (grade == Grade.AGAIN) {
            return card.copy(
                easeFactor = max(1.3f, card.easeFactor - 0.2f),
                intervalDays = 0,
                repetitions = 0,
                lapses = card.lapses + 1,
                dueAt = now + RELEARN_MS,
                lastReviewedAt = now
            )
        }
        val interval = when (card.repetitions) {
            0 -> if (grade == Grade.EASY) 3 else 1
            1 -> when (grade) {
                Grade.HARD -> 3
                Grade.EASY -> 7
                else -> 5
            }
            else -> {
                val factor = when (grade) {
                    Grade.HARD -> 1.2f
                    Grade.EASY -> card.easeFactor * 1.3f
                    else -> card.easeFactor
                }
                max(card.intervalDays + 1, (card.intervalDays * factor).roundToInt())
            }
        }
        val ease = when (grade) {
            Grade.HARD -> max(1.3f, card.easeFactor - 0.15f)
            Grade.EASY -> card.easeFactor + 0.15f
            else -> card.easeFactor
        }
        return card.copy(
            easeFactor = ease,
            intervalDays = interval,
            repetitions = card.repetitions + 1,
            dueAt = now + interval * DAY_MS,
            lastReviewedAt = now
        )
    }
}
