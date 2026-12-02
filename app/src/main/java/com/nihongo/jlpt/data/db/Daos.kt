package com.nihongo.jlpt.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LessonDao {
    @Query("SELECT * FROM lessons ORDER BY id") fun observeAll(): Flow<List<LessonEntity>>
    @Query("SELECT * FROM lessons WHERE level = :level ORDER BY id") fun observeByLevel(level: String): Flow<List<LessonEntity>>
    @Query("SELECT * FROM lessons WHERE id = :id") suspend fun getById(id: Int): LessonEntity?
    @Query("SELECT COUNT(*) FROM lessons") fun observeCount(): Flow<Int>
    @Query("SELECT COUNT(*) FROM lessons") suspend fun count(): Int
    @Upsert suspend fun upsertAll(items: List<LessonEntity>)
}

@Dao
interface VocabDao {
    @Query("SELECT * FROM vocab WHERE lessonId = :lessonId ORDER BY id") fun observeByLesson(lessonId: Int): Flow<List<VocabEntity>>
    @Query("SELECT * FROM vocab WHERE id IN (:ids)") suspend fun getByIds(ids: List<String>): List<VocabEntity>
    @Query("SELECT * FROM vocab WHERE lessonId = :lessonId ORDER BY id") suspend fun getByLesson(lessonId: Int): List<VocabEntity>
    @Query("SELECT * FROM vocab WHERE lessonId != :lessonId ORDER BY RANDOM() LIMIT :limit") suspend fun randomOthers(lessonId: Int, limit: Int): List<VocabEntity>
    @Query("SELECT COUNT(*) FROM vocab") suspend fun count(): Int
    @Upsert suspend fun upsertAll(items: List<VocabEntity>)
}

@Dao
interface GrammarDao {
    @Query("SELECT * FROM grammar WHERE lessonId = :lessonId ORDER BY orderIndex") fun observeByLesson(lessonId: Int): Flow<List<GrammarEntity>>
    @Query("SELECT * FROM examples WHERE grammarId = :grammarId ORDER BY id") fun observeExamples(grammarId: String): Flow<List<ExampleEntity>>
    @Query("SELECT e.* FROM examples e INNER JOIN grammar g ON e.grammarId = g.id WHERE g.lessonId = :lessonId ORDER BY g.orderIndex, e.id")
    fun observeExamplesByLesson(lessonId: Int): Flow<List<ExampleEntity>>
    @Query("SELECT COUNT(*) FROM grammar") suspend fun count(): Int
    @Upsert suspend fun upsertGrammar(items: List<GrammarEntity>)
    @Upsert suspend fun upsertExamples(items: List<ExampleEntity>)
}

@Dao
interface KanjiDao {
    @Query("SELECT * FROM kanji WHERE level = :level ORDER BY id") fun observeByLevel(level: String): Flow<List<KanjiEntity>>
    @Query("SELECT * FROM kanji WHERE id IN (:ids)") suspend fun getByIds(ids: List<String>): List<KanjiEntity>
    @Query("SELECT COUNT(*) FROM kanji") suspend fun count(): Int
    @Upsert suspend fun upsertAll(items: List<KanjiEntity>)
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM lesson_progress") fun observeAll(): Flow<List<LessonProgressEntity>>
    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId") fun observe(lessonId: Int): Flow<LessonProgressEntity?>
    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId") suspend fun get(lessonId: Int): LessonProgressEntity?
    @Upsert suspend fun upsert(item: LessonProgressEntity)

    @Query("SELECT * FROM study_days ORDER BY epochDay DESC") fun observeStudyDays(): Flow<List<StudyDayEntity>>
    @Query("SELECT * FROM study_days WHERE epochDay = :epochDay") suspend fun getDay(epochDay: Long): StudyDayEntity?
    @Upsert suspend fun upsertDay(item: StudyDayEntity)
}

@Dao
interface SrsDao {
    @Query("SELECT * FROM srs_cards WHERE dueAt <= :now ORDER BY dueAt LIMIT :limit") suspend fun dueCards(now: Long, limit: Int): List<SrsCardEntity>
    @Query("SELECT COUNT(*) FROM srs_cards WHERE dueAt <= :now") fun observeDueCount(now: Long): Flow<Int>
    @Query("SELECT * FROM srs_cards WHERE itemType = :type AND itemId = :itemId") suspend fun find(type: String, itemId: String): SrsCardEntity?
    @Query("SELECT COUNT(*) FROM srs_cards WHERE itemType = :type") fun observeCount(type: String): Flow<Int>
    @Upsert suspend fun upsert(card: SrsCardEntity)
}
