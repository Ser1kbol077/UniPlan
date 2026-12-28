
package com.example.uniplan.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamDao {

    @Query(
        "SELECT * FROM exams ORDER BY examDate ASC, examTime ASC"
    )
    fun getAllExams(): Flow<List<ExamEntity>>

    @Insert
    suspend fun insert(exam: ExamEntity)

    @Update
    suspend fun update(exam: ExamEntity)

    @Delete
    suspend fun delete(exam: ExamEntity)
}
