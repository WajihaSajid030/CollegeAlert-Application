package com.example.collegealert.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY dateTime ASC")
    suspend fun getAll(): List<Event>

    @Query("SELECT * FROM events WHERE id = :id")
    suspend fun getById(id: Long): Event?

    @Insert
    suspend fun insert(item: Event): Long

    @Update
    suspend fun update(item: Event)

    @Delete
    suspend fun delete(item: Event)
}

@Dao
interface AssignmentDao {
    @Query("SELECT * FROM assignments ORDER BY dueDate ASC")
    suspend fun getAll(): List<Assignment>

    @Query("SELECT * FROM assignments WHERE id = :id")
    suspend fun getById(id: Long): Assignment?

    @Insert
    suspend fun insert(item: Assignment): Long

    @Update
    suspend fun update(item: Assignment)

    @Delete
    suspend fun delete(item: Assignment)
}

@Dao
interface ResultDao {
    @Query("SELECT * FROM results ORDER BY id DESC")
    suspend fun getAll(): List<ExamResult>

    @Query("SELECT * FROM results WHERE id = :id")
    suspend fun getById(id: Long): ExamResult?

    @Insert
    suspend fun insert(item: ExamResult): Long

    @Update
    suspend fun update(item: ExamResult)

    @Delete
    suspend fun delete(item: ExamResult)
}

@Dao
interface ResourceDao {
    @Query("SELECT * FROM resources ORDER BY id DESC")
    suspend fun getAll(): List<Resource>

    @Query("SELECT * FROM resources WHERE id = :id")
    suspend fun getById(id: Long): Resource?

    @Insert
    suspend fun insert(item: Resource): Long

    @Update
    suspend fun update(item: Resource)

    @Delete
    suspend fun delete(item: Resource)
}

@Dao
interface TimeTableDao {
    @Query("SELECT * FROM timetable ORDER BY id ASC")
    suspend fun getAll(): List<TimeTableEntry>

    @Query("SELECT * FROM timetable WHERE id = :id")
    suspend fun getById(id: Long): TimeTableEntry?

    @Insert
    suspend fun insert(item: TimeTableEntry): Long

    @Update
    suspend fun update(item: TimeTableEntry)

    @Delete
    suspend fun delete(item: TimeTableEntry)
}
