package com.northfield.formantdeck.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "drill_progress")
data class DrillProgressEntity(
    @PrimaryKey val pairId: String,
    val attempts: Int,
    val correct: Int,
    val streak: Int,
    val lastReviewedAtMs: Long,
)

@Entity(tableName = "shadowing_takes")
data class ShadowingTakeEntity(
    @PrimaryKey val id: String,
    val deckTitle: String,
    val targetIpa: String,
    val targetWord: String,
    val loopStartFraction: Float,
    val loopEndFraction: Float,
    val playbackSpeed: Float,
    val referenceEnvelopeCsv: String,
    val userEnvelopeCsv: String,
    val estimatedF1Hz: Int,
    val estimatedF2Hz: Int,
    val aiEvaluationSummary: String,
    val createdAtMs: Long,
)

@Entity(tableName = "custom_minimal_pairs")
data class CustomMinimalPairEntity(
    @PrimaryKey val id: String,
    val languageFamily: String,
    val contrastLabel: String,
    val phonemeA: String,
    val phonemeB: String,
    val wordA: String,
    val ipaA: String,
    val wordB: String,
    val ipaB: String,
    val contrastNote: String,
    val isVowelPair: Boolean,
    val f1A: Int,
    val f2A: Int,
    val f3A: Int,
    val f1B: Int,
    val f2B: Int,
    val f3B: Int,
)

@Dao
interface FormantDao {
    @Query("SELECT * FROM drill_progress")
    fun observeDrillProgress(): Flow<List<DrillProgressEntity>>

    @Query("SELECT * FROM drill_progress")
    suspend fun getAllDrillProgress(): List<DrillProgressEntity>

    @Upsert
    suspend fun upsertDrillProgress(entity: DrillProgressEntity)

    @Upsert
    suspend fun upsertAllDrillProgress(entities: List<DrillProgressEntity>)

    @Query("SELECT * FROM shadowing_takes ORDER BY createdAtMs DESC")
    fun observeShadowingTakes(): Flow<List<ShadowingTakeEntity>>

    @Query("SELECT * FROM shadowing_takes ORDER BY createdAtMs DESC")
    suspend fun getAllShadowingTakes(): List<ShadowingTakeEntity>

    @Upsert
    suspend fun upsertShadowingTake(entity: ShadowingTakeEntity)

    @Query("DELETE FROM shadowing_takes WHERE id = :takeId")
    suspend fun deleteShadowingTake(takeId: String)

    @Query("SELECT * FROM custom_minimal_pairs ORDER BY languageFamily, contrastLabel")
    fun observeCustomMinimalPairs(): Flow<List<CustomMinimalPairEntity>>

    @Query("SELECT * FROM custom_minimal_pairs")
    suspend fun getAllCustomMinimalPairs(): List<CustomMinimalPairEntity>

    @Upsert
    suspend fun upsertCustomMinimalPairs(entities: List<CustomMinimalPairEntity>)
}

@Database(
    entities = [
        DrillProgressEntity::class,
        ShadowingTakeEntity::class,
        CustomMinimalPairEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class FormantDatabase : RoomDatabase() {
    abstract fun formantDao(): FormantDao

    companion object {
        @Volatile
        private var instance: FormantDatabase? = null

        fun getInstance(context: Context): FormantDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FormantDatabase::class.java,
                    "formant_deck.db",
                ).build().also { instance = it }
            }
        }
    }
}
