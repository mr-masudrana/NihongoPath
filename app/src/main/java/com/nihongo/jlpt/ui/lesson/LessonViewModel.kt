package com.nihongo.jlpt.ui.lesson

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nihongo.jlpt.data.db.LessonEntity
import com.nihongo.jlpt.data.db.VocabEntity
import com.nihongo.jlpt.data.repo.GrammarWithExamples
import com.nihongo.jlpt.data.repo.StudyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class LessonViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repo: StudyRepository
) : ViewModel() {

    val lessonId: Int = checkNotNull(savedStateHandle.get<Int>("lessonId"))

    val lesson = MutableStateFlow<LessonEntity?>(null)
    val message = MutableStateFlow<String?>(null)

    val vocab: StateFlow<List<VocabEntity>> = repo.observeVocab(lessonId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val grammar: StateFlow<List<GrammarWithExamples>> = repo.observeGrammar(lessonId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch { lesson.value = repo.getLesson(lessonId) }
    }

    fun addToReview() {
        viewModelScope.launch {
            val n = repo.addLessonToSrs(lessonId)
            message.value = if (n > 0) "$n টি শব্দ রিভিউ তালিকায় যোগ হয়েছে" else "সব শব্দ আগেই যোগ করা আছে"
        }
    }

    fun grammarOpened() {
        viewModelScope.launch { repo.markGrammarSeen(lessonId) }
    }
}
