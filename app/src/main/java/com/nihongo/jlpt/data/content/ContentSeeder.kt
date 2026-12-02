package com.nihongo.jlpt.data.content

import android.content.Context
import androidx.room.withTransaction
import com.nihongo.jlpt.data.db.AppDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads assets/content/lessons/lesson_*.json into Room.
 * Runs on first launch, and again whenever CONTENT_VERSION is increased
 * (bump it every time you add or edit content files). Uses upsert, so user progress is never touched.
 */
@Singleton
class ContentSeeder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: AppDatabase
) {
    suspend fun seedIfNeeded() = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getInt(KEY_VERSION, 0) >= CONTENT_VERSION) return@withContext

        val files = context.assets.list(LESSON_DIR)
            ?.filter { it.startsWith("lesson_") && it.endsWith(".json") }
            ?.sorted()
            .orEmpty()

        val parsed = files.map { name ->
            val text = context.assets.open("$LESSON_DIR/$name").bufferedReader(Charsets.UTF_8).use { it.readText() }
            LessonParser.parse(text)
        }

        // One transaction: if anything fails, nothing is written and the version is not saved, so it retries next launch.
        db.withTransaction {
            parsed.forEach { p ->
                db.lessonDao().upsertAll(listOf(p.lesson))   // parent first (foreign keys)
                db.vocabDao().upsertAll(p.vocab)
                db.grammarDao().upsertGrammar(p.grammar)
                db.grammarDao().upsertExamples(p.examples)
            }
        }
        prefs.edit().putInt(KEY_VERSION, CONTENT_VERSION).apply()
    }

    companion object {
        const val CONTENT_VERSION = 1
        private const val PREFS = "content_prefs"
        private const val KEY_VERSION = "seeded_version"
        private const val LESSON_DIR = "content/lessons"
    }
}
