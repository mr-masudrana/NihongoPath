package com.nihongo.jlpt.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nihongo.jlpt.data.db.LessonEntity
import com.nihongo.jlpt.data.db.LessonProgressEntity
import com.nihongo.jlpt.data.repo.StudyRepository
import com.nihongo.jlpt.data.repo.StudyStats
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class LessonRow(val lesson: LessonEntity, val progress: LessonProgressEntity?)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(private val repo: StudyRepository) : ViewModel() {

    private val _level = MutableStateFlow("N5")
    val level: StateFlow<String> = _level

    val rows: StateFlow<List<LessonRow>> = _level
        .flatMapLatest { lvl ->
            combine(repo.observeLessons(lvl), repo.observeProgress()) { lessons, progress ->
                val byId = progress.associateBy { it.lessonId }
                lessons.map { LessonRow(it, byId[it.id]) }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val dueCount: StateFlow<Int> = repo.observeDueCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val stats: StateFlow<StudyStats> = repo.observeStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StudyStats())

    fun selectLevel(level: String) {
        _level.value = level
    }
}
