package com.lukeneedham.gym.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** The changes of the database between its versions: the workouts that were done must survive every one. */
object GymMigrations {

    /** Version 2 adds the workout in progress. */
    val from1To2: Migration = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `active_workout` (`id` INTEGER NOT NULL, `json` TEXT NOT NULL, PRIMARY KEY(`id`))")
        }
    }

    /** Version 3 adds the times a workout was started and finished. */
    val from2To3: Migration = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `workout` ADD COLUMN `startedTime` TEXT")
            db.execSQL("ALTER TABLE `workout` ADD COLUMN `completedTime` TEXT")
        }
    }
}
