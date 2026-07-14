package com.example.agriculturalloansystem.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface FieldAssessmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(assessment: FieldAssessmentEntity)

    @Query("SELECT * FROM field_assessments ORDER BY timestamp DESC")
    fun getAllAssessments(): Flow<List<FieldAssessmentEntity>>

    @Query("SELECT * FROM field_assessments WHERE status = 'Pending Sync'")
    suspend fun getPendingSync(): List<FieldAssessmentEntity>

    @Query("UPDATE field_assessments SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)
}

@Database(entities = [FieldAssessmentEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun fieldAssessmentDao(): FieldAssessmentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "agri_loan_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
