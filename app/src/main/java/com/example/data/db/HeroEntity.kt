package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "heroes")
data class HeroEntity(
    @PrimaryKey val id: String,
    val name: String,
    val classId: String,
    val level: Int,
    val updatedAt: Long,
    val heroJson: String
)

@Entity(tableName = "roll_logs")
data class RollLogEntity(
    @PrimaryKey val id: String,
    val timestamp: Long,
    val rollJson: String
)
