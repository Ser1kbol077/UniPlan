package com.example.uniplan.repository

import com.example.uniplan.data.local.LessonDao
import com.example.uniplan.data.local.LessonEntity
import kotlinx.coroutines.flow.Flow

class LessonRepository(
    private val dao: LessonDao
) {

    val lessons: Flow<List<LessonEntity>> =
        dao.getAllLessons()

    suspend fun addLesson(lesson: LessonEntity) {
        dao.insert(lesson)
    }

    suspend fun updateLesson(lesson: LessonEntity) {
        dao.update(lesson)
    }

    suspend fun deleteLesson(lesson: LessonEntity) {
        dao.delete(lesson)
    }
}
