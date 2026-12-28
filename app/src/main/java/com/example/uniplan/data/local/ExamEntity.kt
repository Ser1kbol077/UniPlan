
package com.example.uniplan.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val subject: String,
    val examDate: String,
    val examTime: String,
    val room: String = "",
    val notes: String = "",
    val isCompleted: Boolean = false
)
