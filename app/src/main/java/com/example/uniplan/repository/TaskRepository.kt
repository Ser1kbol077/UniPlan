package com.example.uniplan.data.repository

import com.example.uniplan.data.local.TaskDao
import com.example.uniplan.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val taskDao: TaskDao
) {

    val tasks: Flow<List<TaskEntity>> =
        taskDao.getAllTasks()

    suspend fun addTask(title: String) {
        taskDao.insert(
            TaskEntity(title = title)
        )
    }

    suspend fun setCompleted(
        taskId: Int,
        done: Boolean
    ) {
        taskDao.setCompleted(taskId, done)
    }

    suspend fun deleteTask(taskId: Int) {
        taskDao.deleteById(taskId)
    }
}
