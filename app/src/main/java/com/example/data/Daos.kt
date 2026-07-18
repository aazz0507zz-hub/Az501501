package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles WHERE id = :id")
    suspend fun getProfileById(id: String): Profile?

    @Query("SELECT * FROM profiles WHERE email = :email")
    suspend fun getProfileByEmail(email: String): Profile?

    @Query("SELECT * FROM profiles")
    fun getAllProfilesFlow(): Flow<List<Profile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: Profile)

    @Update
    suspend fun updateProfile(profile: Profile)

    @Delete
    suspend fun deleteProfile(profile: Profile)
}

@Dao
interface HotspotDao {
    @Query("SELECT * FROM hotspots")
    fun getAllHotspotsFlow(): Flow<List<Hotspot>>

    @Query("SELECT * FROM hotspots WHERE id = :id")
    suspend fun getHotspotById(id: String): Hotspot?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHotspot(hotspot: Hotspot)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHotspots(hotspots: List<Hotspot>)

    @Update
    suspend fun updateHotspot(hotspot: Hotspot)
}

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY lastUpdated DESC")
    fun getAllProjectsFlow(): Flow<List<Project>>

    @Query("SELECT * FROM projects WHERE contractorId = :contractorId ORDER BY lastUpdated DESC")
    fun getProjectsForContractorFlow(contractorId: String): Flow<List<Project>>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getProjectById(id: String): Project?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: Project)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(projects: List<Project>)

    @Update
    suspend fun updateProject(project: Project)

    @Delete
    suspend fun deleteProject(project: Project)
}

@Dao
interface SensorDao {
    @Query("SELECT * FROM sensors")
    fun getAllSensorsFlow(): Flow<List<Sensor>>

    @Query("SELECT * FROM sensors WHERE id = :id")
    suspend fun getSensorById(id: String): Sensor?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSensor(sensor: Sensor)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSensors(sensors: List<Sensor>)

    @Update
    suspend fun updateSensor(sensor: Sensor)

    @Delete
    suspend fun deleteSensor(sensor: Sensor)
}

@Dao
interface SensorReadingDao {
    @Query("SELECT * FROM sensor_readings WHERE sensorId = :sensorId ORDER BY timestamp DESC")
    fun getReadingsForSensorFlow(sensorId: String): Flow<List<SensorReading>>

    @Query("SELECT * FROM sensor_readings ORDER BY timestamp DESC LIMIT 200")
    fun getRecentReadingsFlow(): Flow<List<SensorReading>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReading(reading: SensorReading)
}

@Dao
interface InvestmentPlanDao {
    @Query("SELECT * FROM investment_plans")
    fun getAllPlansFlow(): Flow<List<InvestmentPlan>>

    @Query("SELECT * FROM investment_plans WHERE id = :id")
    suspend fun getPlanById(id: String): InvestmentPlan?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: InvestmentPlan)

    @Update
    suspend fun updatePlan(plan: InvestmentPlan)
}

@Dao
interface TreeDao {
    @Query("SELECT * FROM trees")
    fun getAllTreesFlow(): Flow<List<Tree>>

    @Query("SELECT * FROM trees WHERE id = :id")
    suspend fun getTreeById(id: String): Tree?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTree(tree: Tree)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrees(trees: List<Tree>)

    @Update
    suspend fun updateTree(tree: Tree)

    @Delete
    suspend fun deleteTree(tree: Tree)
}

@Dao
interface ClimateMemoryDao {
    @Query("SELECT * FROM climate_memory")
    fun getAllMemoryFlow(): Flow<List<ClimateMemory>>

    @Query("SELECT * FROM climate_memory WHERE intervention LIKE '%' || :query || '%' OR treeSpecies LIKE '%' || :query || '%'")
    fun searchMemoryFlow(query: String): Flow<List<ClimateMemory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: ClimateMemory)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemories(memories: List<ClimateMemory>)
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY id DESC")
    fun getAllLogsFlow(): Flow<List<AuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AuditLog)
}

@Dao
interface AccountRequestDao {
    @Query("SELECT * FROM account_requests ORDER BY timestamp DESC")
    fun getAllRequestsFlow(): Flow<List<AccountRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: AccountRequest)

    @Update
    suspend fun updateRequest(request: AccountRequest)
}
