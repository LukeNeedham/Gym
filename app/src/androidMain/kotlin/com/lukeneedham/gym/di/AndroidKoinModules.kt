package com.lukeneedham.gym.di

import com.lukeneedham.gym.data.GymDatabase
import com.lukeneedham.gym.data.GymDatabaseFactory
import com.lukeneedham.gym.data.RoomActiveWorkoutRepository
import com.lukeneedham.gym.data.RoomGymRepository
import com.lukeneedham.gym.domain.ActiveWorkoutRepository
import com.lukeneedham.gym.domain.GymRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

/** The bindings that only Android has (the database), next to [KoinModules]: `App` starts Koin with both. */
object AndroidKoinModules {

    private val data = module {
        single<GymDatabase> { GymDatabaseFactory.create(androidContext()) }
        single<GymRepository> { RoomGymRepository(get()) }
        single<ActiveWorkoutRepository> { RoomActiveWorkoutRepository(get()) }
    }

    val modules: List<Module> = listOf(data)
}
