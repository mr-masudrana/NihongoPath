package com.nihongo.jlpt.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        LessonEntity::class, VocabEntity::class, GrammarEntity::class, ExampleEntity::class, KanjiEntity::class,
        LessonProgressEntity::class, SrsCardEntity::class, StudyDayEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lessonDao(): LessonDao
    abstract fun vocabDao(): VocabDao
    abstract fun grammarDao(): GrammarDao
    abstract fun kanjiDao(): KanjiDao
    abstract fun progressDao(): ProgressDao
    abstract fun srsDao(): SrsDao

    companion object { const val NAME = "nihongo.db" }
}
