package com.example.uniplan.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "grades")
data class GradeEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val subject: String,

    val score: Int,

    val date: String,

    val note: String = ""
)
