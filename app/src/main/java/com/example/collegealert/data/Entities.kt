package com.example.collegealert.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class Event(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val location: String,
    val dateTime: Long,
    val category: String = "General"
)

@Entity(tableName = "assignments")
data class Assignment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String,
    val dueDate: Long,
    val isDone: Boolean = false
)

@Entity(tableName = "results")
data class ExamResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val marksObtained: Int,
    val totalMarks: Int
)

@Entity(tableName = "resources")
data class Resource(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val link: String = ""
)

@Entity(tableName = "timetable")
data class TimeTableEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val day: String,
    val subject: String,
    val room: String,
    val time: String,
    val startMinutes: Int,
    val endMinutes: Int
)
