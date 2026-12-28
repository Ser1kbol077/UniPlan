
package com.example.uniplan.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

import com.example.uniplan.data.local.LessonEntity
import com.example.uniplan.repository.LessonRepository

import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LessonViewModel(
    private val repository: LessonRepository
) : ViewModel() {

    val lessons: StateFlow<List<LessonEntity>> =
        repository.lessons.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun saveLesson(lesson: LessonEntity) {
        viewModelScope.launch {
            if (lesson.id == 0) {
                repository.addLesson(lesson)
            } else {
                repository.updateLesson(lesson)
            }
        }
    }

    fun deleteLesson(lesson: LessonEntity) {
        viewModelScope.launch {
            repository.deleteLesson(lesson)
        }
    }

    companion object {

        fun factory(
            repository: LessonRepository
        ): ViewModelProvider.Factory = viewModelFactory {

            initializer {
                LessonViewModel(repository)
            }
        }
    }
}
