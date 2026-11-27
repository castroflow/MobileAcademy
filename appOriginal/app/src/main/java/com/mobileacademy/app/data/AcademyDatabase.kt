package com.mobileacademy.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface AttemptDao {
    @Insert suspend fun insert(attempt: Attempt)
    @Query("SELECT * FROM attempts ORDER BY timestamp DESC") fun observeAll(): Flow<List<Attempt>>
    @Query("SELECT * FROM attempts WHERE level = :level ORDER BY timestamp DESC") fun observeByLevel(level: String): Flow<List<Attempt>>
}

@Database(entities = [Attempt::class], version = 1, exportSchema = false)
abstract class AcademyDatabase : RoomDatabase() {
    abstract fun attemptDao(): AttemptDao

    companion object {
        @Volatile private var INSTANCE: AcademyDatabase? = null
        fun get(context: Context): AcademyDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AcademyDatabase::class.java,
                "mobile_academy.db"
            ).build().also { INSTANCE = it }
        }
    }
}
