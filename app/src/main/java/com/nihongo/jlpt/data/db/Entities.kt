package com.nihongo.jlpt.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/* ---------- Content (seeded from JSON assets; ids are stable strings) ---------- */

/** One Minna no Nihongo lesson. id = lesson number (1..25 = N5, 26..50 = N4). */
@Entity(tableName = "lessons", indices = [Index("level")])
data class LessonEntity(
    @PrimaryKey val id: Int,
    val level: String,            // "N5" | "N4"
    val titleJa: String,
    val titleBn: String,
    val summaryBn: String = ""
)

@Entity(
    tableName = "vocab",
    foreignKeys = [ForeignKey(LessonEntity::class, ["id"], ["lessonId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("lessonId")]
)
data class VocabEntity(
    @PrimaryKey val id: String,   // e.g. "L01-V001"
    val lessonId: Int,
    val japanese: String,
    val reading: String,
    val meaningBn: String,
    val meaningEn: String = "",
    val partOfSpeech: String = ""
)

@Entity(
    tableName = "grammar",
    foreignKeys = [ForeignKey(LessonEntity::class, ["id"], ["lessonId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("lessonId")]
)
data class GrammarEntity(
    @PrimaryKey val id: String,   // e.g. "L01-G01"
    val lessonId: Int,
    val orderIndex: Int,
    val pattern: String,
    val explanationBn: String
)

@Entity(
    tableName = "examples",
    foreignKeys = [ForeignKey(GrammarEntity::class, ["id"], ["grammarId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("grammarId")]
)
data class ExampleEntity(
    @PrimaryKey val id: String,   // e.g. "L01-G01-E1"
    val grammarId: String,
    val japanese: String,
    val reading: String,
    val translationBn: String
)

@Entity(tableName = "kanji", indices = [Index("level"), Index(value = ["character"], unique = true)])
data class KanjiEntity(
    @PrimaryKey val id: String,   // e.g. "K-日"
    val character: String,
    val level: String,
    val onyomi: String,
    val kunyomi: String,
    val meaningBn: String,
    val strokeCount: Int = 0,
    val lessonId: Int? = null
)

/* ---------- User data (no foreign keys, so re-seeding content never wipes progress) ---------- */

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: Int,
    val vocabSeen: Boolean = false,
    val grammarSeen: Boolean = false,
    val completed: Boolean = false,
    val bestQuizScore: Int = 0,
    val updatedAt: Long = 0L
)

/** Spaced-repetition state (SM-2 style). itemType: "vocab" | "kanji" | "grammar". */
@Entity(
    tableName = "srs_cards",
    indices = [Index(value = ["itemType", "itemId"], unique = true), Index("dueAt")]
)
data class SrsCardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemType: String,
    val itemId: String,
    val easeFactor: Float = 2.5f,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val lapses: Int = 0,
    val dueAt: Long = 0L,
    val lastReviewedAt: Long? = null
)

/** One row per calendar day, used for streaks and daily goals. */
@Entity(tableName = "study_days")
data class StudyDayEntity(
    @PrimaryKey val epochDay: Long,
    val reviewCount: Int = 0,
    val newLearned: Int = 0
)
