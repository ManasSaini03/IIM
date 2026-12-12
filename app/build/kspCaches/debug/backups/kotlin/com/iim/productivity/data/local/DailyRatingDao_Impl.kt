package com.iim.productivity.`data`.local

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.EntityUpsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.appendPlaceholders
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
import kotlin.text.StringBuilder
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class DailyRatingDao_Impl(
  __db: RoomDatabase,
) : DailyRatingDao {
  private val __db: RoomDatabase

  private val __upsertAdapterOfDailyRatingEntity: EntityUpsertAdapter<DailyRatingEntity>
  init {
    this.__db = __db
    this.__upsertAdapterOfDailyRatingEntity = EntityUpsertAdapter<DailyRatingEntity>(object :
        EntityInsertAdapter<DailyRatingEntity>() {
      protected override fun createQuery(): String =
          "INSERT INTO `daily_ratings` (`date`,`rating`,`updatedAt`,`isSynced`) VALUES (?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: DailyRatingEntity) {
        statement.bindText(1, entity.date)
        statement.bindLong(2, entity.rating.toLong())
        statement.bindLong(3, entity.updatedAt)
        val _tmp: Int = if (entity.isSynced) 1 else 0
        statement.bindLong(4, _tmp.toLong())
      }
    }, object : EntityDeleteOrUpdateAdapter<DailyRatingEntity>() {
      protected override fun createQuery(): String =
          "UPDATE `daily_ratings` SET `date` = ?,`rating` = ?,`updatedAt` = ?,`isSynced` = ? WHERE `date` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: DailyRatingEntity) {
        statement.bindText(1, entity.date)
        statement.bindLong(2, entity.rating.toLong())
        statement.bindLong(3, entity.updatedAt)
        val _tmp: Int = if (entity.isSynced) 1 else 0
        statement.bindLong(4, _tmp.toLong())
        statement.bindText(5, entity.date)
      }
    })
  }

  public override suspend fun upsert(rating: DailyRatingEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __upsertAdapterOfDailyRatingEntity.upsert(_connection, rating)
  }

  public override suspend fun upsertAll(ratings: List<DailyRatingEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __upsertAdapterOfDailyRatingEntity.upsert(_connection, ratings)
  }

  public override fun observeRatingForDate(date: String): Flow<DailyRatingEntity?> {
    val _sql: String = "SELECT * FROM daily_ratings WHERE date = ? LIMIT 1"
    return createFlow(__db, false, arrayOf("daily_ratings")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, date)
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfIsSynced: Int = getColumnIndexOrThrow(_stmt, "isSynced")
        val _result: DailyRatingEntity?
        if (_stmt.step()) {
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpRating: Int
          _tmpRating = _stmt.getLong(_columnIndexOfRating).toInt()
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpIsSynced: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsSynced).toInt()
          _tmpIsSynced = _tmp != 0
          _result = DailyRatingEntity(_tmpDate,_tmpRating,_tmpUpdatedAt,_tmpIsSynced)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllOnce(): List<DailyRatingEntity> {
    val _sql: String = "SELECT * FROM daily_ratings"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfIsSynced: Int = getColumnIndexOrThrow(_stmt, "isSynced")
        val _result: MutableList<DailyRatingEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: DailyRatingEntity
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpRating: Int
          _tmpRating = _stmt.getLong(_columnIndexOfRating).toInt()
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpIsSynced: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsSynced).toInt()
          _tmpIsSynced = _tmp != 0
          _item = DailyRatingEntity(_tmpDate,_tmpRating,_tmpUpdatedAt,_tmpIsSynced)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getUnsynced(): List<DailyRatingEntity> {
    val _sql: String = "SELECT * FROM daily_ratings WHERE isSynced = 0"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfIsSynced: Int = getColumnIndexOrThrow(_stmt, "isSynced")
        val _result: MutableList<DailyRatingEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: DailyRatingEntity
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpRating: Int
          _tmpRating = _stmt.getLong(_columnIndexOfRating).toInt()
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpIsSynced: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsSynced).toInt()
          _tmpIsSynced = _tmp != 0
          _item = DailyRatingEntity(_tmpDate,_tmpRating,_tmpUpdatedAt,_tmpIsSynced)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun markSynced(dates: List<String>) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("UPDATE daily_ratings SET isSynced = 1 WHERE date IN (")
    val _inputSize: Int = dates.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: String in dates) {
          _stmt.bindText(_argIndex, _item)
          _argIndex++
        }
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
