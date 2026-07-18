package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Profile::class,
        Hotspot::class,
        Project::class,
        Sensor::class,
        SensorReading::class,
        InvestmentPlan::class,
        Tree::class,
        ClimateMemory::class,
        AuditLog::class,
        AccountRequest::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun hotspotDao(): HotspotDao
    abstract fun projectDao(): ProjectDao
    abstract fun sensorDao(): SensorDao
    abstract fun sensorReadingDao(): SensorReadingDao
    abstract fun investmentPlanDao(): InvestmentPlanDao
    abstract fun treeDao(): TreeDao
    abstract fun climateMemoryDao(): ClimateMemoryDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun accountRequestDao(): AccountRequestDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hail_climate_copilot_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
