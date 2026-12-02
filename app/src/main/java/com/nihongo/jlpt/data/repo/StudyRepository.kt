package com.nihongo.jlpt.data.repo

import com.nihongo.jlpt.data.db.ExampleEntity
import com.nihongo.jlpt.data.db.GrammarDao
import com.nihongo.jlpt.data.db.GrammarEntity
import com.nihongo.jlpt.data.db.LessonDao
import com.nihongo.jlpt.data.db.LessonEntity
import com.nihongo.jlpt.data.db.LessonProgressEntity
import com.nihongo.jlpt.data.db.ProgressDao
import com.nihongo.jlpt.data.db.SrsCardEntity
import com.nihongo.jlpt.data.db.SrsDao
import com.nihongo.jlpt.data.db.StudyDayEntity
import com.nihongo.jlpt.data.db.VocabDao
import com.nihongo.jlpt.data.db.VocabEntity
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

data class ReviewItem(val card: SrsCardEntity, val vocab: VocabEntity)
data class GrammarWithExamples(val grammar: GrammarEntity, val examples: List<ExampleEntity>)
data class StudyStats(val streak: Int = 0, val todayCount: Int = 0)
data class QuizQuestion(
    val instruction: String,
    val prompt: String,
    val hint: String,
    val options: List<String>,
    val correctIndex: Int
)

@Singleton
class StudyRepository @Inject constructor(
    private val lessonDao: LessonDao,
    private val vocabDao: VocabDao,
    private val grammarDao: GrammarDao,
    private val progressDao: ProgressDao,
    private val srsDao: SrsDao
) {
    /* ---------- reading ---------- */

    fun observeLessons(level: String): Flow<List<LessonEntity>> = lessonDao.observeByLevel(level)
    fun observeProgress(): Flow<List<LessonProgressEntity>> = progressDao.observeAll()
    fun observeVocab(lessonId: Int): Flow<List<VocabEntity>> = vocabDao.observeByLesson(lessonId)
    suspend fun getLesson(id: Int): LessonEntity? = lessonDao.getById(id)

    fun observeGrammar(lessonId: Int): Flow<List<GrammarWithExamples>> =
        combine(
            grammarDao.observeByLesson(lessonId),
            grammarDao.observeExamplesByLesson(lessonId)
        ) { grammar, examples ->
            val byGrammar = examples.groupBy { it.grammarId }
            grammar.map { GrammarWithExamples(it, byGrammar[it.id].orEmpty()) }
        }

    /** Re-checks every minute so cards that just became due show up. */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeDueCount(): Flow<Int> =
        flow {
            while (true) {
                emit(System.currentTimeMillis())
                delay(60_000)
            }
        }.flatMapLatest { srsDao.observeDueCount(it) }

    fun observeStats(): Flow<StudyStats> = progressDao.observeStudyDays().map { days ->
        val today = epochDay(System.currentTimeMillis())
        val active = days.filter { it.reviewCount + it.newLearned > 0 }.map { it.epochDay }.toSet()
        var d = if (today in active) today else today - 1
        var streak = 0
        while (d in active) {
            streak++
            d--
        }
        val todayCount = days.firstOrNull { it.epochDay == today }?.let { it.reviewCount + it.newLearned } ?: 0
        StudyStats(streak, todayCount)
    }

    /* ---------- SRS ---------- */

    /** Adds every vocab item of the lesson to the review deck (skips ones already there). */
    suspend fun addLessonToSrs(lessonId: Int): Int {
        val now = System.currentTimeMillis()
        var added = 0
        vocabDao.getByLesson(lessonId).forEach { v ->
            if (srsDao.find(VOCAB, v.id) == null) {
                srsDao.upsert(SrsCardEntity(itemType = VOCAB, itemId = v.id, dueAt = now))
                added++
            }
        }
        val p = progressDao.get(lessonId) ?: LessonProgressEntity(lessonId)
        progressDao.upsert(p.copy(vocabSeen = true, updatedAt = now))
        if (added > 0) bumpDay(newLearned = added)
        return added
    }

    suspend fun markGrammarSeen(lessonId: Int) {
        val p = progressDao.get(lessonId) ?: LessonProgressEntity(lessonId)
        if (!p.grammarSeen) progressDao.upsert(p.copy(grammarSeen = true, updatedAt = System.currentTimeMillis()))
    }

    suspend fun dueVocabCards(limit: Int): List<ReviewItem> {
        val cards = srsDao.dueCards(System.currentTimeMillis(), limit * 2)
            .filter { it.itemType == VOCAB }
            .take(limit)
        if (cards.isEmpty()) return emptyList()
        val vocab = vocabDao.getByIds(cards.map { it.itemId }).associateBy { it.id }
        return cards.mapNotNull { c -> vocab[c.itemId]?.let { ReviewItem(c, it) } }
    }

    suspend fun gradeCard(card: SrsCardEntity, grade: Grade): SrsCardEntity {
        val updated = SrsScheduler.review(card, grade, System.currentTimeMillis())
        srsDao.upsert(updated)
        bumpDay(reviews = 1)
        return updated
    }

    /* ---------- quiz ---------- */

    suspend fun buildQuiz(lessonId: Int, count: Int = 10): List<QuizQuestion> {
        val own = vocabDao.getByLesson(lessonId)
        if (own.size < 2) return emptyList()
        val pool = own + vocabDao.randomOthers(lessonId, 30)
        return own.shuffled().take(count).mapIndexedNotNull { i, v ->
            val toJapanese = i % 2 == 1
            val correct = if (toJapanese) v.japanese else v.meaningBn
            val wrong = pool.asSequence()
                .filter { it.id != v.id }
                .map { if (toJapanese) it.japanese else it.meaningBn }
                .filter { it != correct }
                .distinct()
                .toList()
                .shuffled()
                .take(3)
            if (wrong.isEmpty()) return@mapIndexedNotNull null
            val options = (wrong + correct).shuffled()
            QuizQuestion(
                instruction = if (toJapanese) "জাপানি শব্দ কোনটি?" else "অর্থ কী?",
                prompt = if (toJapanese) v.meaningBn else v.japanese,
                hint = if (toJapanese) "" else v.reading,
                options = options,
                correctIndex = options.indexOf(correct)
            )
        }
    }

    /** Returns true if the lesson is now marked completed (score >= 70%). */
    suspend fun recordQuiz(lessonId: Int, percent: Int): Boolean {
        val p = progressDao.get(lessonId) ?: LessonProgressEntity(lessonId)
        val done = p.completed || percent >= PASS_PERCENT
        progressDao.upsert(
            p.copy(
                bestQuizScore = maxOf(p.bestQuizScore, percent),
                completed = done,
                updatedAt = System.currentTimeMillis()
            )
        )
        return done
    }

    /* ---------- helpers ---------- */

    private suspend fun bumpDay(reviews: Int = 0, newLearned: Int = 0) {
        val day = epochDay(System.currentTimeMillis())
        val cur = progressDao.getDay(day) ?: StudyDayEntity(day)
        progressDao.upsertDay(
            cur.copy(reviewCount = cur.reviewCount + reviews, newLearned = cur.newLearned + newLearned)
        )
    }

    /** Local calendar day number (no java.time, because minSdk is 24). */
    private fun epochDay(now: Long): Long =
        (now + TimeZone.getDefault().getOffset(now)) / 86_400_000L

    companion object {
        const val VOCAB = "vocab"
        const val PASS_PERCENT = 70
    }
}
