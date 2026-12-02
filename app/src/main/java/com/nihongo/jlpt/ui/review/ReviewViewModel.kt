package com.nihongo.jlpt.ui.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nihongo.jlpt.data.repo.Grade
import com.nihongo.jlpt.data.repo.ReviewItem
import com.nihongo.jlpt.data.repo.StudyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ReviewUiState(
    val loading: Boolean = true,
    val current: ReviewItem? = null,
    val remaining: Int = 0,
    val reviewed: Int = 0,
    val showAnswer: Boolean = false
)

@HiltViewModel
class ReviewViewModel @Inject constructor(private val repo: StudyRepository) : ViewModel() {

    private val queue = ArrayDeque<ReviewItem>()
    private val _state = MutableStateFlow(ReviewUiState())
    val state: StateFlow<ReviewUiState> = _state

    init {
        viewModelScope.launch {
            queue.addAll(repo.dueVocabCards(SESSION_SIZE))
            publish(reviewed = 0)
        }
    }

    fun reveal() {
        _state.value = _state.value.copy(showAnswer = true)
    }

    fun grade(grade: Grade) {
        val item = queue.removeFirstOrNull() ?: return
        val reviewed = _state.value.reviewed + 1
        viewModelScope.launch {
            val updated = repo.gradeCard(item.card, grade)
            // "Again" cards come back at the end of this session.
            if (grade == Grade.AGAIN) queue.addLast(item.copy(card = updated))
            publish(reviewed)
        }
    }

    private fun publish(reviewed: Int) {
        _state.value = ReviewUiState(
            loading = false,
            current = queue.firstOrNull(),
            remaining = queue.size,
            reviewed = reviewed,
            showAnswer = false
        )
    }

    private companion object {
        const val SESSION_SIZE = 30
    }
}
