package com.pecouples.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pecouples.app.data.local.dao.BusDao
import com.pecouples.app.data.local.dao.ScheduleOverrideDao
import com.pecouples.app.data.local.dao.SubjectDao
import com.pecouples.app.data.local.entity.Bus
import com.pecouples.app.data.local.entity.ScheduleOverride
import com.pecouples.app.data.local.entity.Subject

@Database(
    entities = [Subject::class, Bus::class, ScheduleOverride::class],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun subjectDao(): SubjectDao

    abstract fun busDao(): BusDao

    abstract fun scheduleOverrideDao(): ScheduleOverrideDao

    companion object {
        private const val DATABASE_NAME = "pecouples.db"

        /**
         * Adds the day of the week to subjects. Existing rows are treated as
         * Monday lessons, which is a safe default because the schedule was
         * not editable before this version.
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE subjects ADD COLUMN dayOfWeek INTEGER NOT NULL DEFAULT 1"
                )
            }
        }

        /**
         * Replaces the old lesson model (name/room/teacher plus start/end
         * times) with the new pair model: pair number and two lesson time
         * ranges. Old start/end values are kept as single-point ranges so no
         * existing schedule data is lost.
         */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS subjects_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        dayOfWeek INTEGER NOT NULL DEFAULT 1,
                        pairNumber INTEGER NOT NULL DEFAULT 1,
                        lesson1Time TEXT NOT NULL,
                        lesson2Time TEXT NOT NULL,
                        room TEXT NOT NULL,
                        isEvenWeek INTEGER NOT NULL,
                        isOddWeek INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO subjects_new (
                        id,
                        name,
                        dayOfWeek,
                        pairNumber,
                        lesson1Time,
                        lesson2Time,
                        room,
                        isEvenWeek,
                        isOddWeek
                    )
                    SELECT
                        id,
                        name,
                        dayOfWeek,
                        1,
                        startTime,
                        endTime,
                        room,
                        isEvenWeek,
                        isOddWeek
                    FROM subjects
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE subjects")
                db.execSQL("ALTER TABLE subjects_new RENAME TO subjects")
            }
        }

        /**
         * Adds date-specific schedule changes. The unique index guarantees
         * that a date and pair have at most one override, so saving an edit
         * replaces the previous one instead of duplicating it.
         */
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `schedule_overrides` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `dateString` TEXT NOT NULL,
                        `pairNumber` INTEGER NOT NULL,
                        `subjectName` TEXT NOT NULL,
                        `room` TEXT NOT NULL,
                        `lesson1Time` TEXT NOT NULL,
                        `lesson2Time` TEXT NOT NULL,
                        `isCanceled` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS " +
                        "`index_schedule_overrides_dateString_pairNumber` " +
                        "ON `schedule_overrides` (`dateString`, `pairNumber`)"
                )
            }
        }

        /**
         * Adds the subgroup marker to lessons. Existing rows become common
         * lessons (subgroup 0), so the schedule looks the same after upgrade.
         */
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE subjects ADD COLUMN subgroup INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: buildDatabase(context).also { instance = it }
            }

        private fun buildDatabase(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                .build()
    }
}
