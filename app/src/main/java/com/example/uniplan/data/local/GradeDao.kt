package com.example.uniplan.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query

import kotlinx.coroutines.flow.Flow

@Dao
interface GradeDao {

    @Query(
        "SELECT * FROM grades ORDER BY date DESC, id DESC"
    )
    fun getAllGrades(): Flow<List<GradeEntity>>

    @Insert
    suspend fun insert(grade: GradeEntity)

    @Update
    suspend fun update(grade: GradeEntity)

    @Delete
    suspend fun delete(grade: GradeEntity)
}
