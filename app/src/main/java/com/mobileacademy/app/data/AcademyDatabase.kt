package com.mobileacademy.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface AttemptDao {
    @Insert suspend fun insert(attempt: Attempt)
    @Query("SELECT * FROM attempts ORDER BY timestamp DESC") fun observeAll(): Flow<List<Attempt>>
    @Query("SELECT * FROM attempts WHERE level = :level ORDER BY timestamp DESC") fun observeByLevel(level: String): Flow<List<Attempt>>

    // --- Repaso de errores ---
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun addMissed(missed: MissedQuestion)
    @Query("DELETE FROM missed_questions WHERE questionId = :questionId") suspend fun removeMissed(questionId: Int)
    @Query("SELECT * FROM missed_questions ORDER BY timestamp DESC") fun observeMissed(): Flow<List<MissedQuestion>>
}

@Database(entities = [Attempt::class, MissedQuestion::class], version = 2, exportSchema = false)
abstract class AcademyDatabase : RoomDatabase() {
    abstract fun attemptDao(): AttemptDao

    companion object {
        @Volatile private var INSTANCE: AcademyDatabase? = null

        /** Versión 1 → 2: agrega las columnas del modo contrarreloj y la tabla de errores, sin borrar el historial. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE attempts ADD COLUMN timed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE attempts ADD COLUMN bonus INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS missed_questions (" +
                        "questionId INTEGER NOT NULL PRIMARY KEY, " +
                        "level TEXT NOT NULL, " +
                        "timestamp INTEGER NOT NULL)"
                )
            }
        }

        fun get(context: Context): AcademyDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AcademyDatabase::class.java,
                "mobile_academy.db"
            ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
        }
    }
}
