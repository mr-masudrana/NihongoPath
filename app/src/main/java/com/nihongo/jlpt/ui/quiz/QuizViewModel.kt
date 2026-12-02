package com.nihongo.jlpt.ui.quiz

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nihongo.jlpt.data.repo.QuizQuestion
import com.nihongo.jlpt.data.repo.StudyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class QuizUiState(
    val loading: Boolean = true,
    val questions: List<QuizQuestion> = emptyList(),
    val index: Int = 0,
    val selected: Int? = null,
    val score: Int = 0,
    val finished: Boolean = false,
    val percent: Int = 0,
    val completed: Boolean = false
)

@HiltViewModel
class QuizViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repo: StudyRepository
) : ViewModel() {

    private val lessonId: Int = checkNotNull(savedStateHandle.get<Int>("lessonId"))
    private val _state = MutableStateFlow(QuizUiState())
    val state: StateFlow<QuizUiState> = _state

    init {
        start()
    }

    fun start() {
        _state.value = QuizUiState()
        viewModelScope.launch {
            _state.value = QuizUiState(loading = false, questions = repo.buildQuiz(lessonId))
        }
    }

    fun answer(option: Int) {
        val s = _state.value
        if (s.selected != null || s.finished) return
        val q = s.questions.getOrNull(s.index) ?: return
        _state.value = s.copy(selected = option, score = s.score + if (option == q.correctIndex) 1 else 0)
    }

    fun next() {
        val s = _state.value
        if (s.selected == null) return
        if (s.index + 1 < s.questions.size) {
            _state.value = s.copy(index = s.index + 1, selected = null)
        } else {
            val percent = s.score * 100 / s.questions.size
            _state.value = s.copy(finished = true, percent = percent)
            viewModelScope.launch {
                val done = repo.recordQuiz(lessonId, percent)
                _state.value = _state.value.copy(completed = done)
            }
        }
    }
}
