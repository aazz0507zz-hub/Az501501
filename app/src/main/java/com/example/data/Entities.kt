package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class Profile(
    @PrimaryKey val id: String, // UUID
    val name: String,
    val email: String,
    val phone: String,
    val role: String, // platform_operator, government_admin, contractor_admin, contractor_engineer, etc.
    val status: String, // active, suspended, pending
    val organization: String,
    val projectAccess: String // comma separated list or "all"
)

@Entity(tableName = "hotspots")
data class Hotspot(
    @PrimaryKey val id: String,
    val name: String, // e.g. Al-Naqrah District Hotspot
    val district: String, // Al-Naqrah, Al-Khuzama, Barzan, etc.
    val hpi: Double, // Heat Plume Index 2.0
    val hvi: Double, // Heat Vulnerability Index
    val confidence: Double, // Data Confidence
    val status: String, // critical, monitoring, mitigated
    val date: String,
    val populationCount: Int,
    val schoolsCount: Int,
    val hospitalsCount: Int,
    val mosquesCount: Int,
    val outdoorWorkersCount: Int,
    val transitHubsCount: Int,
    val elderlyCount: Int,
    val childrenCount: Int,
    val shadeDeficitPercent: Double,
    val greenDeficitPercent: Double,
    val satelliteTempMax: Double,
    val rootCausesJson: String, // JSON Array
    val historicalMeasurementsJson: String // JSON Array
)

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey val id: String,
    val name: String,
    val code: String,
    val description: String,
    val district: String,
    val gpsBoundary: String,
    val hotspotId: String,
    val interventionType: String, // Nature-First, Fast Cooling, Balanced
    val budget: Double,
    val waterAllocation: Double, // Cubic meters per year
    val startDate: String,
    val endDate: String,
    val ownerOrganization: String,
    val contractorId: String, // ID of contractor_admin's organization or user
    val contractorName: String,
    val projectManager: String,
    val controlZone: String,
    val status: String, // Detected, AI Analysis, Technical Review, Budget Review, Approved, Assigned, Execution, Field Verification, Monitoring, Impact Validated, Completed
    val tasksJson: String, // JSON list of tasks
    val commentsJson: String, // JSON list of comments
    val approvalsJson: String, // JSON list of approvals/rejections
    val changeRequestsJson: String, // JSON list of change requests
    val risksJson: String, // JSON list of project risks
    val budgetItemsJson: String, // JSON list of budget allocations
    val progressPercent: Int,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "sensors")
data class Sensor(
    @PrimaryKey val id: String,
    val name: String,
    val type: String, // Dedicated, Dual-Purpose Waste, Dual-Purpose Pole, etc.
    val status: String, // online, offline, maintenance
    val battery: Int, // 0-100
    val signal: Int, // 0-100
    val latitude: Double,
    val longitude: Double,
    val lastReadingTemp: Double,
    val lastReadingHumidity: Double,
    val lastReadingFillLevel: Double, // For waste containers
    val locationName: String,
    val lastReadingTime: String,
    val confidence: Double,
    val isDualPurpose: Boolean,
    val assetType: String, // smart_waste_container, smart_light_pole, municipal_building, park, independent_sensor
    val maintenanceHistoryJson: String // JSON list of maintenance events
)

@Entity(tableName = "sensor_readings")
data class SensorReading(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sensorId: String,
    val timestamp: Long,
    val temperature: Double,
    val humidity: Double,
    val fillLevel: Double,
    val battery: Int,
    val signal: Int,
    val latitude: Double,
    val longitude: Double
)

@Entity(tableName = "investment_plans")
data class InvestmentPlan(
    @PrimaryKey val id: String,
    val name: String,
    val totalBudget: Double,
    val waterLimit: Double,
    val durationYears: Int,
    val priority: String, // Cooling, Population Protection, Water Efficiency, Shade, Walkability, Balanced
    val scenarioAJson: String, // Nature First scenario data
    val scenarioBJson: String, // Fast Cooling scenario data
    val scenarioCJson: String, // Balanced scenario data
    val selectedScenario: String, // "A", "B", "C" or "none"
    val status: String, // Draft, Saved, Submitted, Approved
    val climateRoi: Double,
    val expectedShade: Double,
    val expectedCooling: Double,
    val expectedBeneficiaries: Int,
    val approvedBy: String,
    val approvalDate: String
)

@Entity(tableName = "trees")
data class Tree(
    @PrimaryKey val id: String,
    val species: String,
    val health: String, // healthy, warning, diseased
    val projectId: String,
    val latitude: Double,
    val longitude: Double,
    val lastIrrigationDate: String,
    val waterConsumption: Double, // cubic meters
    val coolingContribution: Double, // °C reduced
    val qrCode: String,
    val photoUri: String,
    val ageYears: Int,
    val speciesConfidence: Double,
    val visualHealthIssuesJson: String, // JSON list of issues from AI
    val growthTimelineJson: String, // JSON timeline of tree status
    val locationName: String
)

@Entity(tableName = "climate_memory")
data class ClimateMemory(
    @PrimaryKey val id: String,
    val intervention: String,
    val location: String,
    val treeSpecies: String,
    val soil: String,
    val water: Double,
    val cost: Double,
    val survivalRate: Double,
    val shadeArea: Double,
    val temperatureEffect: Double,
    val maintenanceLevel: String,
    val contractor: String,
    val durationMonths: Int,
    val learnedPointsJson: String // JSON list of recommendations/lessons
)

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val who: String, // User Email/ID
    val action: String, // Create, Update, Delete, Authenticate
    val entity: String, // Table or Resource
    val beforeState: String,
    val afterState: String,
    val date: String,
    val ipAddress: String
)

@Entity(tableName = "account_requests")
data class AccountRequest(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val idNumber: String,
    val jobTitle: String,
    val requestedRole: String,
    val requestedProject: String,
    val duration: String,
    val status: String, // pending, approved, rejected
    val reason: String,
    val reviewer: String,
    val timestamp: String
)
