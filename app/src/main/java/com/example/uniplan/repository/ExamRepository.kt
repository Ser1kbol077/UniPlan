package com.example.uniplan.repository

import com.example.uniplan.data.local.ExamDao
import com.example.uniplan.data.local.ExamEntity
import kotlinx.coroutines.flow.Flow

class ExamRepository(
    private val examDao: ExamDao
) {

    val exams: Flow<List<ExamEntity>> =
        examDao.getAllExams()

    suspend fun saveExam(exam: ExamEntity) {
        if (exam.id == 0) {
            examDao.insert(exam)
        } else {
            examDao.update(exam)
        }
    }

    suspend fun deleteExam(exam: ExamEntity) {
        examDao.delete(exam)
    }
}
