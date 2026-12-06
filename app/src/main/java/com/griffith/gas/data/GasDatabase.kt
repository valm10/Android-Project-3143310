package com.griffith.gas.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SessionEntity::class], version = 1, exportSchema = false)
abstract class GasDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
}