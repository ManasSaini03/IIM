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
public class ActivityDao_Impl(
  __db: RoomDatabase,
) : ActivityDao {
  private val __db: RoomDatabase

  private val __updateAdapterOfActivityEntity: EntityDeleteOrUpdateAdapter<ActivityEntity>

  private val __upsertAdapterOfActivityEntity: EntityUpsertAdapter<ActivityEntity>
  init {
    this.__db = __db
    this.__updateAdapterOfActivityEntity = object : EntityDeleteOrUpdateAdapter<ActivityEntity>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `activities` SET `id` = ?,`name` = ?,`goalMinutesPerDay` = ?,`createdAt` = ?,`updatedAt` = ?,`isActive` = ?,`isSynced` = ?,`colorHex` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: ActivityEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindLong(3, entity.goalMinutesPerDay.toLong())
        statement.bindLong(4, entity.createdAt)
        statement.bindLong(5, entity.updatedAt)
        val _tmp: Int = if (entity.isActive) 1 else 0
        statement.bindLong(6, _tmp.toLong())
        val _tmp_1: Int = if (entity.isSynced) 1 else 0
        statement.bindLong(7, _tmp_1.toLong())
        statement.bindLong(8, entity.colorHex)
        statement.bindText(9, entity.id)
      }
    }
    this.__upsertAdapterOfActivityEntity = EntityUpsertAdapter<ActivityEntity>(object :
        EntityInsertAdapter<ActivityEntity>() {
      protected override fun createQuery(): String =
          "INSERT INTO `activities` (`id`,`name`,`goalMinutesPerDay`,`createdAt`,`updatedAt`,`isActive`,`isSynced`,`colorHex`) VALUES (?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ActivityEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindLong(3, entity.goalMinutesPerDay.toLong())
        statement.bindLong(4, entity.createdAt)
        statement.bindLong(5, entity.updatedAt)
        val _tmp: Int = if (entity.isActive) 1 else 0
        statement.bindLong(6, _tmp.toLong())
        val _tmp_1: Int = if (entity.isSynced) 1 else 0
        statement.bindLong(7, _tmp_1.toLong())
        statement.bindLong(8, entity.colorHex)
      }
    }, object : EntityDeleteOrUpdateAdapter<ActivityEntity>() {
      protected override fun createQuery(): String =
          "UPDATE `activities` SET `id` = ?,`name` = ?,`goalMinutesPerDay` = ?,`createdAt` = ?,`updatedAt` = ?,`isActive` = ?,`isSynced` = ?,`colorHex` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: ActivityEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindLong(3, entity.goalMinutesPerDay.toLong())
        statement.bindLong(4, entity.createdAt)
        statement.bindLong(5, entity.updatedAt)
        val _tmp: Int = if (entity.isActive) 1 else 0
        statement.bindLong(6, _tmp.toLong())
        val _tmp_1: Int = if (entity.isSynced) 1 else 0
        statement.bindLong(7, _tmp_1.toLong())
        statement.bindLong(8, entity.colorHex)
        statement.bindText(9, entity.id)
      }
    })
  }

  public override suspend fun update(activity: ActivityEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __updateAdapterOfActivityEntity.handle(_connection, activity)
  }

  public override suspend fun insert(activity: ActivityEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __upsertAdapterOfActivityEntity.upsert(_connection, activity)
  }

  public override suspend fun upsertAll(activities: List<ActivityEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __upsertAdapterOfActivityEntity.upsert(_connection, activities)
  }

  public override fun observeActiveActivities(): Flow<List<ActivityEntity>> {
    val _sql: String = "SELECT * FROM activities WHERE isActive = 1 ORDER BY createdAt ASC"
    return createFlow(__db, false, arrayOf("activities")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfGoalMinutesPerDay: Int = getColumnIndexOrThrow(_stmt, "goalMinutesPerDay")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfIsActive: Int = getColumnIndexOrThrow(_stmt, "isActive")
        val _columnIndexOfIsSynced: Int = getColumnIndexOrThrow(_stmt, "isSynced")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _result: MutableList<ActivityEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ActivityEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpGoalMinutesPerDay: Int
          _tmpGoalMinutesPerDay = _stmt.getLong(_columnIndexOfGoalMinutesPerDay).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpIsActive: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsActive).toInt()
          _tmpIsActive = _tmp != 0
          val _tmpIsSynced: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsSynced).toInt()
          _tmpIsSynced = _tmp_1 != 0
          val _tmpColorHex: Long
          _tmpColorHex = _stmt.getLong(_columnIndexOfColorHex)
          _item =
              ActivityEntity(_tmpId,_tmpName,_tmpGoalMinutesPerDay,_tmpCreatedAt,_tmpUpdatedAt,_tmpIsActive,_tmpIsSynced,_tmpColorHex)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllActivities(): Flow<List<ActivityEntity>> {
    val _sql: String = "SELECT * FROM activities ORDER BY isActive DESC, createdAt ASC"
    return createFlow(__db, false, arrayOf("activities")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfGoalMinutesPerDay: Int = getColumnIndexOrThrow(_stmt, "goalMinutesPerDay")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfIsActive: Int = getColumnIndexOrThrow(_stmt, "isActive")
        val _columnIndexOfIsSynced: Int = getColumnIndexOrThrow(_stmt, "isSynced")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _result: MutableList<ActivityEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ActivityEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpGoalMinutesPerDay: Int
          _tmpGoalMinutesPerDay = _stmt.getLong(_columnIndexOfGoalMinutesPerDay).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpIsActive: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsActive).toInt()
          _tmpIsActive = _tmp != 0
          val _tmpIsSynced: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsSynced).toInt()
          _tmpIsSynced = _tmp_1 != 0
          val _tmpColorHex: Long
          _tmpColorHex = _stmt.getLong(_columnIndexOfColorHex)
          _item =
              ActivityEntity(_tmpId,_tmpName,_tmpGoalMinutesPerDay,_tmpCreatedAt,_tmpUpdatedAt,_tmpIsActive,_tmpIsSynced,_tmpColorHex)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllOnce(): List<ActivityEntity> {
    val _sql: String = "SELECT * FROM activities"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfGoalMinutesPerDay: Int = getColumnIndexOrThrow(_stmt, "goalMinutesPerDay")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfIsActive: Int = getColumnIndexOrThrow(_stmt, "isActive")
        val _columnIndexOfIsSynced: Int = getColumnIndexOrThrow(_stmt, "isSynced")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _result: MutableList<ActivityEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ActivityEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpGoalMinutesPerDay: Int
          _tmpGoalMinutesPerDay = _stmt.getLong(_columnIndexOfGoalMinutesPerDay).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpIsActive: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsActive).toInt()
          _tmpIsActive = _tmp != 0
          val _tmpIsSynced: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsSynced).toInt()
          _tmpIsSynced = _tmp_1 != 0
          val _tmpColorHex: Long
          _tmpColorHex = _stmt.getLong(_columnIndexOfColorHex)
          _item =
              ActivityEntity(_tmpId,_tmpName,_tmpGoalMinutesPerDay,_tmpCreatedAt,_tmpUpdatedAt,_tmpIsActive,_tmpIsSynced,_tmpColorHex)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getUnsynced(): List<ActivityEntity> {
    val _sql: String = "SELECT * FROM activities WHERE isSynced = 0"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfGoalMinutesPerDay: Int = getColumnIndexOrThrow(_stmt, "goalMinutesPerDay")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _columnIndexOfIsActive: Int = getColumnIndexOrThrow(_stmt, "isActive")
        val _columnIndexOfIsSynced: Int = getColumnIndexOrThrow(_stmt, "isSynced")
        val _columnIndexOfColorHex: Int = getColumnIndexOrThrow(_stmt, "colorHex")
        val _result: MutableList<ActivityEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ActivityEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpGoalMinutesPerDay: Int
          _tmpGoalMinutesPerDay = _stmt.getLong(_columnIndexOfGoalMinutesPerDay).toInt()
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          val _tmpIsActive: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsActive).toInt()
          _tmpIsActive = _tmp != 0
          val _tmpIsSynced: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsSynced).toInt()
          _tmpIsSynced = _tmp_1 != 0
          val _tmpColorHex: Long
          _tmpColorHex = _stmt.getLong(_columnIndexOfColorHex)
          _item =
              ActivityEntity(_tmpId,_tmpName,_tmpGoalMinutesPerDay,_tmpCreatedAt,_tmpUpdatedAt,_tmpIsActive,_tmpIsSynced,_tmpColorHex)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deactivate(id: String, updatedAt: Long) {
    val _sql: String =
        "UPDATE activities SET isActive = 0, updatedAt = ?, isSynced = 0 WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, updatedAt)
        _argIndex = 2
        _stmt.bindText(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun reactivate(id: String, updatedAt: Long) {
    val _sql: String =
        "UPDATE activities SET isActive = 1, updatedAt = ?, isSynced = 0 WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, updatedAt)
        _argIndex = 2
        _stmt.bindText(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun markSynced(ids: List<String>) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("UPDATE activities SET isSynced = 1 WHERE id IN (")
    val _inputSize: Int = ids.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: String in ids) {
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
