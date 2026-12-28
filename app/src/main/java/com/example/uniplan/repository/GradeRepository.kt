package com.example.uniplan.repository

import com.example.uniplan.data.local.GradeDao
import com.example.uniplan.data.local.GradeEntity

import kotlinx.coroutines.flow.Flow

class GradeRepository(
    private val gradeDao: GradeDao
) {

    val grades: Flow<List<GradeEntity>> =
        gradeDao.getAllGrades()

    suspend fun saveGrade(grade: GradeEntity) {

        if (grade.id == 0) {
            gradeDao.insert(grade)
        } else {
            gradeDao.update(grade)
        }
    }

    suspend fun deleteGrade(grade: GradeEntity) {
        gradeDao.delete(grade)
    }
}
