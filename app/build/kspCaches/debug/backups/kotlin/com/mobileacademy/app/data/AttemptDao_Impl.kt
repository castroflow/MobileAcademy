package com.mobileacademy.app.`data`

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AttemptDao_Impl(
  __db: RoomDatabase,
) : AttemptDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfAttempt: EntityInsertAdapter<Attempt>

  private val __insertAdapterOfMissedQuestion: EntityInsertAdapter<MissedQuestion>
  init {
    this.__db = __db
    this.__insertAdapterOfAttempt = object : EntityInsertAdapter<Attempt>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `attempts` (`id`,`level`,`correct`,`total`,`score`,`timestamp`,`timed`,`bonus`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: Attempt) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.level)
        statement.bindLong(3, entity.correct.toLong())
        statement.bindLong(4, entity.total.toLong())
        statement.bindLong(5, entity.score.toLong())
        statement.bindLong(6, entity.timestamp)
        val _tmp: Int = if (entity.timed) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        statement.bindLong(8, entity.bonus.toLong())
      }
    }
    this.__insertAdapterOfMissedQuestion = object : EntityInsertAdapter<MissedQuestion>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `missed_questions` (`questionId`,`level`,`timestamp`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: MissedQuestion) {
        statement.bindLong(1, entity.questionId.toLong())
        statement.bindText(2, entity.level)
        statement.bindLong(3, entity.timestamp)
      }
    }
  }

  public override suspend fun insert(attempt: Attempt): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfAttempt.insert(_connection, attempt)
  }

  public override suspend fun addMissed(missed: MissedQuestion): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfMissedQuestion.insert(_connection, missed)
  }

  public override fun observeAll(): Flow<List<Attempt>> {
    val _sql: String = "SELECT * FROM attempts ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("attempts")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfLevel: Int = getColumnIndexOrThrow(_stmt, "level")
        val _columnIndexOfCorrect: Int = getColumnIndexOrThrow(_stmt, "correct")
        val _columnIndexOfTotal: Int = getColumnIndexOrThrow(_stmt, "total")
        val _columnIndexOfScore: Int = getColumnIndexOrThrow(_stmt, "score")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfTimed: Int = getColumnIndexOrThrow(_stmt, "timed")
        val _columnIndexOfBonus: Int = getColumnIndexOrThrow(_stmt, "bonus")
        val _result: MutableList<Attempt> = mutableListOf()
        while (_stmt.step()) {
          val _item: Attempt
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpLevel: String
          _tmpLevel = _stmt.getText(_columnIndexOfLevel)
          val _tmpCorrect: Int
          _tmpCorrect = _stmt.getLong(_columnIndexOfCorrect).toInt()
          val _tmpTotal: Int
          _tmpTotal = _stmt.getLong(_columnIndexOfTotal).toInt()
          val _tmpScore: Int
          _tmpScore = _stmt.getLong(_columnIndexOfScore).toInt()
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpTimed: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfTimed).toInt()
          _tmpTimed = _tmp != 0
          val _tmpBonus: Int
          _tmpBonus = _stmt.getLong(_columnIndexOfBonus).toInt()
          _item = Attempt(_tmpId,_tmpLevel,_tmpCorrect,_tmpTotal,_tmpScore,_tmpTimestamp,_tmpTimed,_tmpBonus)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeByLevel(level: String): Flow<List<Attempt>> {
    val _sql: String = "SELECT * FROM attempts WHERE level = ? ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("attempts")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, level)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfLevel: Int = getColumnIndexOrThrow(_stmt, "level")
        val _columnIndexOfCorrect: Int = getColumnIndexOrThrow(_stmt, "correct")
        val _columnIndexOfTotal: Int = getColumnIndexOrThrow(_stmt, "total")
        val _columnIndexOfScore: Int = getColumnIndexOrThrow(_stmt, "score")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfTimed: Int = getColumnIndexOrThrow(_stmt, "timed")
        val _columnIndexOfBonus: Int = getColumnIndexOrThrow(_stmt, "bonus")
        val _result: MutableList<Attempt> = mutableListOf()
        while (_stmt.step()) {
          val _item: Attempt
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpLevel: String
          _tmpLevel = _stmt.getText(_columnIndexOfLevel)
          val _tmpCorrect: Int
          _tmpCorrect = _stmt.getLong(_columnIndexOfCorrect).toInt()
          val _tmpTotal: Int
          _tmpTotal = _stmt.getLong(_columnIndexOfTotal).toInt()
          val _tmpScore: Int
          _tmpScore = _stmt.getLong(_columnIndexOfScore).toInt()
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpTimed: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfTimed).toInt()
          _tmpTimed = _tmp != 0
          val _tmpBonus: Int
          _tmpBonus = _stmt.getLong(_columnIndexOfBonus).toInt()
          _item = Attempt(_tmpId,_tmpLevel,_tmpCorrect,_tmpTotal,_tmpScore,_tmpTimestamp,_tmpTimed,_tmpBonus)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeMissed(): Flow<List<MissedQuestion>> {
    val _sql: String = "SELECT * FROM missed_questions ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("missed_questions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfQuestionId: Int = getColumnIndexOrThrow(_stmt, "questionId")
        val _columnIndexOfLevel: Int = getColumnIndexOrThrow(_stmt, "level")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _result: MutableList<MissedQuestion> = mutableListOf()
        while (_stmt.step()) {
          val _item: MissedQuestion
          val _tmpQuestionId: Int
          _tmpQuestionId = _stmt.getLong(_columnIndexOfQuestionId).toInt()
          val _tmpLevel: String
          _tmpLevel = _stmt.getText(_columnIndexOfLevel)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          _item = MissedQuestion(_tmpQuestionId,_tmpLevel,_tmpTimestamp)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun removeMissed(questionId: Int) {
    val _sql: String = "DELETE FROM missed_questions WHERE questionId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, questionId.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
