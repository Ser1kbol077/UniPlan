package com.example.uniplan.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

import com.example.uniplan.data.local.ExamEntity
import com.example.uniplan.repository.ExamRepository

import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExamViewModel(
    private val repository: ExamRepository
) : ViewModel() {

    val exams: StateFlow<List<ExamEntity>> =
        repository.exams.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun saveExam(exam: ExamEntity) {
        viewModelScope.launch {
            repository.saveExam(exam)
        }
    }

    fun toggleCompleted(exam: ExamEntity) {
        viewModelScope.launch {
            repository.saveExam(
                exam.copy(
                    isCompleted = !exam.isCompleted
                )
            )
        }
    }

    fun deleteExam(exam: ExamEntity) {
        viewModelScope.launch {
            repository.deleteExam(exam)
        }
    }

    companion object {

        fun factory(
            repository: ExamRepository
        ): ViewModelProvider.Factory = viewModelFactory {

            initializer {
                ExamViewModel(repository)
            }
        }
    }
}
