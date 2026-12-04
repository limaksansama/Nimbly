package com.example.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NimblyDao {
    @Query("SELECT * FROM heroes ORDER BY updatedAt DESC")
    fun observeHeroes(): Flow<List<HeroEntity>>

    @Query("SELECT * FROM heroes WHERE id = :id LIMIT 1")
    suspend fun getHeroById(id: String): HeroEntity?

    @Upsert
    suspend fun upsertHero(entity: HeroEntity)

    @Query("DELETE FROM heroes WHERE id = :id")
    suspend fun deleteHero(id: String)

    @Query("SELECT * FROM roll_logs ORDER BY timestamp DESC LIMIT 80")
    fun observeRollLogs(): Flow<List<RollLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRollLog(entity: RollLogEntity)

    @Query("DELETE FROM roll_logs")
    suspend fun clearRollLogs()

    @Query("DELETE FROM roll_logs WHERE id NOT IN (SELECT id FROM roll_logs ORDER BY timestamp DESC LIMIT 80)")
    suspend fun trimOldRollLogs()
}
