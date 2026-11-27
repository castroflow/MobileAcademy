package com.mobileacademy.app.`data`

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AcademyDatabase_Impl : AcademyDatabase() {
  private val _attemptDao: Lazy<AttemptDao> = lazy {
    AttemptDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(2, "42f4601e6ad28f6f8b33f539d21c9550", "233e77ac8910d59752f400caec6f4f1f") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `attempts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `level` TEXT NOT NULL, `correct` INTEGER NOT NULL, `total` INTEGER NOT NULL, `score` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, `timed` INTEGER NOT NULL DEFAULT 0, `bonus` INTEGER NOT NULL DEFAULT 0)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `missed_questions` (`questionId` INTEGER NOT NULL, `level` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`questionId`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '42f4601e6ad28f6f8b33f539d21c9550')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `attempts`")
        connection.execSQL("DROP TABLE IF EXISTS `missed_questions`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsAttempts: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsAttempts.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAttempts.put("level", TableInfo.Column("level", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAttempts.put("correct", TableInfo.Column("correct", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAttempts.put("total", TableInfo.Column("total", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAttempts.put("score", TableInfo.Column("score", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAttempts.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAttempts.put("timed", TableInfo.Column("timed", "INTEGER", true, 0, "0", TableInfo.CREATED_FROM_ENTITY))
        _columnsAttempts.put("bonus", TableInfo.Column("bonus", "INTEGER", true, 0, "0", TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysAttempts: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesAttempts: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoAttempts: TableInfo = TableInfo("attempts", _columnsAttempts, _foreignKeysAttempts, _indicesAttempts)
        val _existingAttempts: TableInfo = read(connection, "attempts")
        if (!_infoAttempts.equals(_existingAttempts)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |attempts(com.mobileacademy.app.data.Attempt).
              | Expected:
              |""".trimMargin() + _infoAttempts + """
              |
              | Found:
              |""".trimMargin() + _existingAttempts)
        }
        val _columnsMissedQuestions: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsMissedQuestions.put("questionId", TableInfo.Column("questionId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMissedQuestions.put("level", TableInfo.Column("level", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMissedQuestions.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysMissedQuestions: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesMissedQuestions: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoMissedQuestions: TableInfo = TableInfo("missed_questions", _columnsMissedQuestions, _foreignKeysMissedQuestions, _indicesMissedQuestions)
        val _existingMissedQuestions: TableInfo = read(connection, "missed_questions")
        if (!_infoMissedQuestions.equals(_existingMissedQuestions)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |missed_questions(com.mobileacademy.app.data.MissedQuestion).
              | Expected:
              |""".trimMargin() + _infoMissedQuestions + """
              |
              | Found:
              |""".trimMargin() + _existingMissedQuestions)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "attempts", "missed_questions")
  }

  public override fun clearAllTables() {
    super.performClear(false, "attempts", "missed_questions")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(AttemptDao::class, AttemptDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun attemptDao(): AttemptDao = _attemptDao.value
}
