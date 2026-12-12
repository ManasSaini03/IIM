package com.iim.productivity.`data`.local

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
public class AppDatabase_Impl : AppDatabase() {
  private val _activityDao: Lazy<ActivityDao> = lazy {
    ActivityDao_Impl(this)
  }

  private val _activityLogDao: Lazy<ActivityLogDao> = lazy {
    ActivityLogDao_Impl(this)
  }

  private val _dailyRatingDao: Lazy<DailyRatingDao> = lazy {
    DailyRatingDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(2,
        "0572bdfa323b30f4327b8a68c20ddfa0", "ec31075dc4a0d50540e9adc89ca48c5a") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `activities` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `goalMinutesPerDay` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `isActive` INTEGER NOT NULL, `isSynced` INTEGER NOT NULL, `colorHex` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `activity_logs` (`id` TEXT NOT NULL, `activityId` TEXT NOT NULL, `date` TEXT NOT NULL, `minutes` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `isSynced` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`activityId`) REFERENCES `activities`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_activity_logs_activityId` ON `activity_logs` (`activityId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_activity_logs_date` ON `activity_logs` (`date`)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_activity_logs_activityId_date` ON `activity_logs` (`activityId`, `date`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `daily_ratings` (`date` TEXT NOT NULL, `rating` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `isSynced` INTEGER NOT NULL, PRIMARY KEY(`date`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '0572bdfa323b30f4327b8a68c20ddfa0')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `activities`")
        connection.execSQL("DROP TABLE IF EXISTS `activity_logs`")
        connection.execSQL("DROP TABLE IF EXISTS `daily_ratings`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsActivities: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsActivities.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivities.put("name", TableInfo.Column("name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivities.put("goalMinutesPerDay", TableInfo.Column("goalMinutesPerDay", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsActivities.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivities.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivities.put("isActive", TableInfo.Column("isActive", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivities.put("isSynced", TableInfo.Column("isSynced", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivities.put("colorHex", TableInfo.Column("colorHex", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysActivities: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesActivities: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoActivities: TableInfo = TableInfo("activities", _columnsActivities,
            _foreignKeysActivities, _indicesActivities)
        val _existingActivities: TableInfo = read(connection, "activities")
        if (!_infoActivities.equals(_existingActivities)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |activities(com.iim.productivity.data.local.ActivityEntity).
              | Expected:
              |""".trimMargin() + _infoActivities + """
              |
              | Found:
              |""".trimMargin() + _existingActivities)
        }
        val _columnsActivityLogs: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsActivityLogs.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityLogs.put("activityId", TableInfo.Column("activityId", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityLogs.put("date", TableInfo.Column("date", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityLogs.put("minutes", TableInfo.Column("minutes", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityLogs.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityLogs.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityLogs.put("isSynced", TableInfo.Column("isSynced", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysActivityLogs: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysActivityLogs.add(TableInfo.ForeignKey("activities", "RESTRICT", "NO ACTION",
            listOf("activityId"), listOf("id")))
        val _indicesActivityLogs: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesActivityLogs.add(TableInfo.Index("index_activity_logs_activityId", false,
            listOf("activityId"), listOf("ASC")))
        _indicesActivityLogs.add(TableInfo.Index("index_activity_logs_date", false, listOf("date"),
            listOf("ASC")))
        _indicesActivityLogs.add(TableInfo.Index("index_activity_logs_activityId_date", true,
            listOf("activityId", "date"), listOf("ASC", "ASC")))
        val _infoActivityLogs: TableInfo = TableInfo("activity_logs", _columnsActivityLogs,
            _foreignKeysActivityLogs, _indicesActivityLogs)
        val _existingActivityLogs: TableInfo = read(connection, "activity_logs")
        if (!_infoActivityLogs.equals(_existingActivityLogs)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |activity_logs(com.iim.productivity.data.local.ActivityLogEntity).
              | Expected:
              |""".trimMargin() + _infoActivityLogs + """
              |
              | Found:
              |""".trimMargin() + _existingActivityLogs)
        }
        val _columnsDailyRatings: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsDailyRatings.put("date", TableInfo.Column("date", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsDailyRatings.put("rating", TableInfo.Column("rating", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsDailyRatings.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDailyRatings.put("isSynced", TableInfo.Column("isSynced", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysDailyRatings: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesDailyRatings: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoDailyRatings: TableInfo = TableInfo("daily_ratings", _columnsDailyRatings,
            _foreignKeysDailyRatings, _indicesDailyRatings)
        val _existingDailyRatings: TableInfo = read(connection, "daily_ratings")
        if (!_infoDailyRatings.equals(_existingDailyRatings)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |daily_ratings(com.iim.productivity.data.local.DailyRatingEntity).
              | Expected:
              |""".trimMargin() + _infoDailyRatings + """
              |
              | Found:
              |""".trimMargin() + _existingDailyRatings)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "activities", "activity_logs",
        "daily_ratings")
  }

  public override fun clearAllTables() {
    super.performClear(true, "activity_logs", "activities", "daily_ratings")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(ActivityDao::class, ActivityDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(ActivityLogDao::class, ActivityLogDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(DailyRatingDao::class, DailyRatingDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun activityDao(): ActivityDao = _activityDao.value

  public override fun activityLogDao(): ActivityLogDao = _activityLogDao.value

  public override fun dailyRatingDao(): DailyRatingDao = _dailyRatingDao.value
}
