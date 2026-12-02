package com.nihongo.jlpt.data.content

import com.nihongo.jlpt.data.db.ExampleEntity
import com.nihongo.jlpt.data.db.GrammarEntity
import com.nihongo.jlpt.data.db.LessonEntity
import com.nihongo.jlpt.data.db.VocabEntity
import java.util.Locale
import org.json.JSONObject

data class ParsedLesson(
    val lesson: LessonEntity,
    val vocab: List<VocabEntity>,
    val grammar: List<GrammarEntity>,
    val examples: List<ExampleEntity>
)

/**
 * Turns one lesson_XX.json into Room entities.
 * IDs are generated from position (L01-V001, L01-G01, L01-G01-E1), so in the JSON files
 * ALWAYS append new items at the end and never reorder, otherwise SRS progress would point to wrong items.
 * Locale.ROOT is used on purpose: with a Bengali device locale, "%d" could otherwise produce Bengali digits.
 */
object LessonParser {

    fun parse(json: String): ParsedLesson {
        val root = JSONObject(json)
        val l = root.getJSONObject("lesson")
        val lessonId = l.getInt("id")
        val tag = String.format(Locale.ROOT, "L%02d", lessonId)

        val lesson = LessonEntity(
            id = lessonId,
            level = l.getString("level"),
            titleJa = l.getString("titleJa"),
            titleBn = l.getString("titleBn"),
            summaryBn = l.optString("summaryBn", "")
        )

        val vocab = mutableListOf<VocabEntity>()
        root.optJSONArray("vocab")?.let { arr ->
            for (i in 0 until arr.length()) {
                val v = arr.getJSONObject(i)
                vocab += VocabEntity(
                    id = String.format(Locale.ROOT, "%s-V%03d", tag, i + 1),
                    lessonId = lessonId,
                    japanese = v.getString("japanese"),
                    reading = v.getString("reading"),
                    meaningBn = v.getString("meaningBn"),
                    meaningEn = v.optString("meaningEn", ""),
                    partOfSpeech = v.optString("pos", "")
                )
            }
        }

        val grammar = mutableListOf<GrammarEntity>()
        val examples = mutableListOf<ExampleEntity>()
        root.optJSONArray("grammar")?.let { arr ->
            for (i in 0 until arr.length()) {
                val g = arr.getJSONObject(i)
                val gid = String.format(Locale.ROOT, "%s-G%02d", tag, i + 1)
                grammar += GrammarEntity(
                    id = gid,
                    lessonId = lessonId,
                    orderIndex = i + 1,
                    pattern = g.getString("pattern"),
                    explanationBn = g.getString("explanationBn")
                )
                g.optJSONArray("examples")?.let { ex ->
                    for (j in 0 until ex.length()) {
                        val e = ex.getJSONObject(j)
                        examples += ExampleEntity(
                            id = String.format(Locale.ROOT, "%s-E%d", gid, j + 1),
                            grammarId = gid,
                            japanese = e.getString("japanese"),
                            reading = e.getString("reading"),
                            translationBn = e.getString("translationBn")
                        )
                    }
                }
            }
        }
        return ParsedLesson(lesson, vocab, grammar, examples)
    }
}
