package com.northfield.mortiseid.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "estate_walkthroughs")
data class EstateWalkthroughEntity(
    @PrimaryKey val id: String,
    val name: String,
    val locationLabel: String,
    val createdAtEpochMs: Long,
)

@Entity(
    tableName = "furniture_pieces",
    foreignKeys = [
        ForeignKey(
            entity = EstateWalkthroughEntity::class,
            parentColumns = ["id"],
            childColumns = ["walkthroughId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["walkthroughId"])],
)
data class FurniturePieceEntity(
    @PrimaryKey val id: String,
    val walkthroughId: String,
    val title: String,
    val speciesId: String,
    val dovetailId: String,
    val sawMarkId: String,
    val veneerId: String,
    val screwId: String,
    val pullMotifId: String,
    val caliperRatio: Float,
    val kerfMm: Float,
    val eraStartYear: Int,
    val eraEndYear: Int,
    val eraLabel: String,
    val confidencePercent: Int,
    val askPriceUsd: Double,
    val estimatedRetailUsd: Double,
    val projectedNetProfitUsd: Double,
    val photoUri: String?,
    val notes: String,
    val createdAtEpochMs: Long,
)

@Entity(tableName = "ai_inspection_logs")
data class AiInspectionLogEntity(
    @PrimaryKey val id: String,
    val pieceTitle: String,
    val suspectedEra: String,
    val woodSpeciesGuess: String,
    val workshopOrigin: String,
    val confidenceNotes: String,
    val isLiveModel: Boolean,
    val createdAtEpochMs: Long,
)

@Dao
interface EstateWalkthroughDao {
    @Query("SELECT * FROM estate_walkthroughs ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<EstateWalkthroughEntity>>

    @Query("SELECT * FROM estate_walkthroughs ORDER BY createdAtEpochMs DESC")
    suspend fun getAllOnce(): List<EstateWalkthroughEntity>

    @Upsert
    suspend fun upsert(walkthrough: EstateWalkthroughEntity)

    @Query("DELETE FROM estate_walkthroughs WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface FurniturePieceDao {
    @Query("SELECT * FROM furniture_pieces ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<FurniturePieceEntity>>

    @Query("SELECT * FROM furniture_pieces ORDER BY createdAtEpochMs DESC")
    suspend fun getAllOnce(): List<FurniturePieceEntity>

    @Upsert
    suspend fun upsert(piece: FurniturePieceEntity)

    @Upsert
    suspend fun upsertAll(pieces: List<FurniturePieceEntity>)

    @Query("DELETE FROM furniture_pieces WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface AiInspectionLogDao {
    @Query("SELECT * FROM ai_inspection_logs ORDER BY createdAtEpochMs DESC LIMIT 30")
    fun observeRecent(): Flow<List<AiInspectionLogEntity>>

    @Upsert
    suspend fun upsert(log: AiInspectionLogEntity)
}
