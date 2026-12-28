
package com.example.uniplan.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

import com.example.uniplan.data.local.GradeEntity
import com.example.uniplan.repository.GradeRepository

import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GradeViewModel(
    private val repository: GradeRepository
) : ViewModel() {

    val grades: StateFlow<List<GradeEntity>> =
        repository.grades.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun saveGrade(grade: GradeEntity) {

        if (grade.subject.isBlank()) return
        if (grade.score !in 0..100) return

        viewModelScope.launch {
            repository.saveGrade(grade)
        }
    }

    fun deleteGrade(grade: GradeEntity) {

        viewModelScope.launch {
            repository.deleteGrade(grade)
        }
    }

    companion object {

        fun factory(
            repository: GradeRepository
        ): ViewModelProvider.Factory = viewModelFactory {

            initializer {
                GradeViewModel(repository)
            }
        }
    }
}
