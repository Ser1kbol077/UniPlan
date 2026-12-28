
package com.example.uniplan.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

import com.example.uniplan.data.local.TaskEntity
import com.example.uniplan.data.repository.TaskRepository

import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    // Список заданий из базы данных
    val tasks: StateFlow<List<TaskEntity>> =
        repository.tasks.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Добавление нового задания
    fun addTask(title: String) {

        val cleanTitle = title.trim()

        if (cleanTitle.isBlank()) return

        viewModelScope.launch {
            repository.addTask(cleanTitle)
        }
    }

    // Отметить задание выполненным
    fun setCompleted(
        taskId: Int,
        done: Boolean
    ) {
        viewModelScope.launch {
            repository.setCompleted(taskId, done)
        }
    }

    // Удаление задания
    fun deleteTask(taskId: Int) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    companion object {

        fun factory(
            repository: TaskRepository
        ): ViewModelProvider.Factory = viewModelFactory {

            initializer {
                TaskViewModel(repository)
            }
        }
    }
}
