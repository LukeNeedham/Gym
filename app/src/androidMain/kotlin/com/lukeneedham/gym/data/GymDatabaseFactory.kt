package com.lukeneedham.gym.data

import android.content.Context
import androidx.room.Room

/** Builds the database: the Koin module only calls it. */
object GymDatabaseFactory {
    private const val fileName = "gym.db"

    fun create(context: Context): GymDatabase =
        Room.databaseBuilder(context, GymDatabase::class.java, fileName)
            .addMigrations(GymMigrations.from1To2, GymMigrations.from2To3)
            .build()
}
