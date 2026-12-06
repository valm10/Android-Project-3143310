package com.griffith.gas.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity (
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val startedAt: Long,
    val durationSeconds: Int,
    val distanceMeters: Float,
    val peakSpeedMs: Float,
    val averageSpeedMs: Float,
    val sprints: Int,
    val highSpeedDistanceMeters: Float,
    val fatigueSecond: Int,
    val steps: Int,
    val directionChanges: Int,
)