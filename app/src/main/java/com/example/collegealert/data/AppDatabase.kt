package com.example.collegealert.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * The single local SQLite database of the app (Room).
 * UI code never writes SQL - it only calls the DAOs.
 */
@Database(
    entities = [
        Event::class,
        Assignment::class,
        ExamResult::class,
        Resource::class,
        TimeTableEntry::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun eventDao(): EventDao
    abstract fun assignmentDao(): AssignmentDao
    abstract fun resultDao(): ResultDao
    abstract fun resourceDao(): ResourceDao
    abstract fun timeTableDao(): TimeTableDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "college_alert.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
