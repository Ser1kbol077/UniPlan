
package com.example.uniplan.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase


@Database(
    entities = [
        TaskEntity::class,
        LessonEntity::class,
        ExamEntity::class,
        GradeEntity::class
    ],
    version = 4,
    exportSchema = false
)

abstract class UniPlanDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    abstract fun lessonDao(): LessonDao

    abstract fun examDao(): ExamDao

    abstract fun gradeDao(): GradeDao

    companion object {

        private val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS `lessons` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `subject` TEXT NOT NULL,
                `dayOfWeek` INTEGER NOT NULL,
                `startTime` TEXT NOT NULL,
                `endTime` TEXT NOT NULL,
                `room` TEXT NOT NULL,
                `teacher` TEXT NOT NULL
            )
            """.trimIndent()
                )
            }
        }

        // Обновление базы с версии 3 на 4
        private val MIGRATION_3_4 = object : Migration(3, 4) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS `grades` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `subject` TEXT NOT NULL,
                `score` INTEGER NOT NULL,
                `date` TEXT NOT NULL,
                `note` TEXT NOT NULL
            )
            """.trimIndent()
                )
            }
        }


        // Обновление базы с версии 2 на 3
        private val MIGRATION_2_3 = object : Migration(2, 3) {

            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `exams` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `subject` TEXT NOT NULL,
                        `examDate` TEXT NOT NULL,
                        `examTime` TEXT NOT NULL,
                        `room` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `isCompleted` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: UniPlanDatabase? = null

        fun getInstance(context: Context): UniPlanDatabase {
            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    UniPlanDatabase::class.java,
                    "uniplan_database"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4
                    )

                    .build()
                    .also {
                        INSTANCE = it
                    }
            }
        }
    }
}
