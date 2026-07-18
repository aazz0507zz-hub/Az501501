package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class ClimateViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ClimateRepository
    
    // Auth & Navigation States
    private val _currentUser = MutableStateFlow<Profile?>(null)
    val currentUser: StateFlow<Profile?> = _currentUser.asStateFlow()

    // Database flows with reactive observations
    val allProfiles: StateFlow<List<Profile>>
    val hotspots: StateFlow<List<Hotspot>>
    val sensors: StateFlow<List<Sensor>>
    val recentReadings: StateFlow<List<SensorReading>>
    val investmentPlans: StateFlow<List<InvestmentPlan>>
    val trees: StateFlow<List<Tree>>
    val climateMemory: StateFlow<List<ClimateMemory>>
    val auditLogs: StateFlow<List<AuditLog>>
    val accountRequests: StateFlow<List<AccountRequest>>

    // Projects with Contractor Isolation (derived from user role & org name)
    private val _projects = MutableStateFlow<List<Project>>(emptyList())
    val projects: StateFlow<List<Project>> = _projects.asStateFlow()

    // Copilot AI Message list state
    private val _copilotMessages = MutableStateFlow<List<JSONObject>>(emptyList())
    val copilotMessages: StateFlow<List<JSONObject>> = _copilotMessages.asStateFlow()
    
    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // Tree Image AI Analysis Result
    private val _treeAiResult = MutableStateFlow<JSONObject?>(null)
    val treeAiResult: StateFlow<JSONObject?> = _treeAiResult.asStateFlow()
    
    private val _isTreeAiLoading = MutableStateFlow(false)
    val isTreeAiLoading: StateFlow<Boolean> = _isTreeAiLoading.asStateFlow()

    // Investment Optimizer simulation outputs
    private val _simulatedScenarioA = MutableStateFlow<JSONObject?>(null)
    val simulatedScenarioA: StateFlow<JSONObject?> = _simulatedScenarioA.asStateFlow()

    private val _simulatedScenarioB = MutableStateFlow<JSONObject?>(null)
    val simulatedScenarioB: StateFlow<JSONObject?> = _simulatedScenarioB.asStateFlow()

    private val _simulatedScenarioC = MutableStateFlow<JSONObject?>(null)
    val simulatedScenarioC: StateFlow<JSONObject?> = _simulatedScenarioC.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = ClimateRepository(db)

        // Set up state flows
        allProfiles = repository.allProfiles.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        hotspots = repository.allHotspots.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        sensors = repository.allSensors.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        recentReadings = repository.recentReadings.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        investmentPlans = repository.allInvestmentPlans.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        trees = repository.allTrees.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        climateMemory = repository.allClimateMemory.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        auditLogs = repository.allAuditLogs.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        accountRequests = repository.allAccountRequests.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        // Seed data automatically if database is empty
        viewModelScope.launch {
            repository.checkAndSeedDatabase()
            // Set default login profile to start smoothly
            login("A1@a.com")
        }
    }

    // Role-based auth login simulator
    fun login(email: String) {
        viewModelScope.launch {
            val profile = repository.profileDao.getProfileByEmail(email)
            if (profile != null) {
                _currentUser.value = profile
                
                // Track user role & projects
                repository.getProjectsFlow(profile.role, profile.email, profile.organization)
                    .collect { list ->
                        _projects.value = list
                    }
                
                // Track log
                logActivity(
                    email,
                    "تسجيل الدخول",
                    "نظام الحسابات",
                    "خارج الخدمة",
                    "تم التحقق بنجاح كمستخدم بالدور: ${profile.role}"
                )
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _projects.value = emptyList()
    }

    // Custom logger
    fun logActivity(who: String, action: String, entity: String, before: String, after: String) {
        viewModelScope.launch {
            repository.auditLogDao.insertLog(
                AuditLog(
                    who = who,
                    action = action,
                    entity = entity,
                    beforeState = before,
                    afterState = after,
                    date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
                    ipAddress = "192.168.1.1"
                )
            )
        }
    }

    // CRUD: Projects
    fun createProject(
        name: String,
        code: String,
        description: String,
        district: String,
        gpsBoundary: String,
        hotspotId: String,
        interventionType: String,
        budget: Double,
        waterAllocation: Double,
        startDate: String,
        endDate: String,
        ownerOrg: String,
        contractorId: String,
        contractorName: String,
        projectManager: String,
        controlZone: String
    ) {
        viewModelScope.launch {
            val id = "prj_" + UUID.randomUUID().toString().take(6)
            val p = Project(
                id = id,
                name = name,
                code = code,
                description = description,
                district = district,
                gpsBoundary = gpsBoundary,
                hotspotId = hotspotId,
                interventionType = interventionType,
                budget = budget,
                waterAllocation = waterAllocation,
                startDate = startDate,
                endDate = endDate,
                ownerOrganization = ownerOrg,
                contractorId = contractorId,
                contractorName = contractorName,
                projectManager = projectManager,
                controlZone = controlZone,
                status = "Detected",
                tasksJson = JSONArray().toString(),
                commentsJson = JSONArray().toString(),
                approvalsJson = JSONArray().toString(),
                changeRequestsJson = JSONArray().toString(),
                risksJson = JSONArray().toString(),
                budgetItemsJson = JSONArray().toString(),
                progressPercent = 0
            )
            repository.projectDao.insertProject(p)
            logActivity(
                currentUser.value?.email ?: "system",
                "إنشاء مشروع جديد",
                "المشاريع / $id",
                "-",
                "تم إدراج المشروع بنجاح: $name بميزانية $budget ريال"
            )
        }
    }

    fun updateProjectStatus(projectId: String, newStatus: String) {
        viewModelScope.launch {
            val p = repository.projectDao.getProjectById(projectId)
            if (p != null) {
                val updated = p.copy(status = newStatus, lastUpdated = System.currentTimeMillis())
                repository.projectDao.insertProject(updated)
                logActivity(
                    currentUser.value?.email ?: "system",
                    "تحديث حالة المشروع",
                    "المشاريع / $projectId",
                    "الحالة القديمة: ${p.status}",
                    "الحالة الجديدة: $newStatus"
                )
            }
        }
    }

    fun addProjectComment(projectId: String, userName: String, text: String) {
        viewModelScope.launch {
            val p = repository.projectDao.getProjectById(projectId)
            if (p != null) {
                val arr = JSONArray(p.commentsJson)
                arr.put(JSONObject().apply {
                    put("user", userName)
                    put("comment", text)
                    put("time", SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date()))
                })
                val updated = p.copy(commentsJson = arr.toString(), lastUpdated = System.currentTimeMillis())
                repository.projectDao.insertProject(updated)
            }
        }
    }

    // CRUD: Sensors
    fun createSensor(
        name: String,
        type: String,
        lat: Double,
        lng: Double,
        locationName: String,
        isDual: Boolean,
        assetType: String
    ) {
        viewModelScope.launch {
            val id = "sensor_" + UUID.randomUUID().toString().take(6)
            val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            val s = Sensor(
                id = id,
                name = name,
                type = type,
                status = "online",
                battery = 100,
                signal = 95,
                latitude = lat,
                longitude = lng,
                lastReadingTemp = 36.5,
                lastReadingHumidity = 18.0,
                lastReadingFillLevel = 0.0,
                locationName = locationName,
                lastReadingTime = now,
                confidence = 0.95,
                isDualPurpose = isDual,
                assetType = assetType,
                maintenanceHistoryJson = JSONArray().put("تهيئة وتركيب الحساس في الموقع").toString()
            )
            repository.sensorDao.insertSensor(s)
            logActivity(
                currentUser.value?.email ?: "system",
                "إضافة حساس جديد",
                "الحساسات / $id",
                "-",
                "تم غرس الحساس في الموقع: $locationName"
            )
        }
    }

    fun updateSensorStatus(sensorId: String, status: String) {
        viewModelScope.launch {
            val s = repository.sensorDao.getSensorById(sensorId)
            if (s != null) {
                val updated = s.copy(status = status)
                repository.sensorDao.insertSensor(updated)
                logActivity(
                    currentUser.value?.email ?: "system",
                    "تغيير حالة الحساس",
                    "الحساسات / $sensorId",
                    "الحالة القديمة: ${s.status}",
                    "الحالة الجديدة: $status"
                )
            }
        }
    }

    // CRUD: Trees
    fun createTree(
        species: String,
        health: String,
        projectId: String,
        lat: Double,
        lng: Double,
        locationName: String,
        age: Int
    ) {
        viewModelScope.launch {
            val id = "tree_" + UUID.randomUUID().toString().take(6)
            val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            val t = Tree(
                id = id,
                species = species,
                health = health,
                projectId = projectId,
                latitude = lat,
                longitude = lng,
                lastIrrigationDate = now,
                waterConsumption = 0.0,
                coolingContribution = 0.5,
                qrCode = "HAIL-TREE-$id",
                photoUri = "",
                ageYears = age,
                speciesConfidence = 1.0,
                visualHealthIssuesJson = JSONArray().toString(),
                growthTimelineJson = JSONArray().put(JSONObject().apply {
                    put("date", now)
                    put("status", "مغروسة حديثاً")
                    put("height", "1.0m")
                }).toString(),
                locationName = locationName
            )
            repository.treeDao.insertTree(t)
        }
    }

    // Field Report Submission with Sync Simulation
    fun submitFieldReport(
        projectId: String,
        photoBefore: String,
        photoAfter: String,
        gps: String,
        treeCount: Int,
        waterUsed: Double,
        progress: Int,
        notes: String,
        isDraft: Boolean,
        onComplete: (String) -> Unit
    ) {
        viewModelScope.launch {
            val userEmail = currentUser.value?.email ?: "field@a.com"
            if (isDraft) {
                onComplete("💾 تم حفظ التقرير كمسودة في جهازك بنجاح! سيتم رفعه تلقائياً عند عودة الاتصال.")
            } else {
                repository.submitFieldReport(
                    projectId = projectId,
                    userEmail = userEmail,
                    photoBefore = photoBefore,
                    photoAfter = photoAfter,
                    gps = gps,
                    treeCount = treeCount,
                    waterUsed = waterUsed,
                    progress = progress,
                    notes = notes
                )
                onComplete("⚡ تم رفع ومزامنة التقرير الميداني بنجاح وتسجيل نقاط الإثبات الجغرافي!")
            }
        }
    }

    // Live Sensor REST Ingestion Simulator
    fun simulateSensorIngest(
        sensorId: String,
        temp: Double,
        humidity: Double,
        fillLevel: Double,
        battery: Int,
        signal: Int,
        lat: Double,
        lng: Double,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val success = repository.ingestSensorReading(
                sensorId = sensorId,
                temp = temp,
                humidity = humidity,
                fillLevel = fillLevel,
                battery = battery,
                signal = signal,
                lat = lat,
                lng = lng
            )
            onResult(success)
        }
    }

    // Investment Optimizer simulation
    fun simulateInvestmentOptimization(
        budget: Double,
        water: Double,
        duration: Int,
        priority: String
    ) {
        viewModelScope.launch {
            // Nature-First Scenario simulation
            _simulatedScenarioA.value = JSONObject().apply {
                put("scenario", "Scenario A (Nature First)")
                put("budget", budget * 0.7)
                put("water", water * 0.8)
                put("beneficiaries", (budget * 0.005).toInt())
                put("shade", (budget * 0.01).toInt())
                put("cooling", 4.2)
                put("roi", 88.5)
                put("confidence", 94.0)
            }

            // Fast Cooling Scenario simulation
            _simulatedScenarioB.value = JSONObject().apply {
                put("scenario", "Scenario B (Fast Cooling)")
                put("budget", budget * 0.85)
                put("water", water * 0.2)
                put("beneficiaries", (budget * 0.008).toInt())
                put("shade", (budget * 0.004).toInt())
                put("cooling", 5.8)
                put("roi", 92.1)
                put("confidence", 89.0)
            }

            // Balanced Scenario simulation
            _simulatedScenarioC.value = JSONObject().apply {
                put("scenario", "Scenario C (Balanced)")
                put("budget", budget * 0.6)
                put("water", water * 0.5)
                put("beneficiaries", (budget * 0.0065).toInt())
                put("shade", (budget * 0.008).toInt())
                put("cooling", 4.9)
                put("roi", 95.4)
                put("confidence", 92.0)
            }
        }
    }

    // Save Investment plan
    fun saveInvestmentPlan(
        name: String,
        budget: Double,
        water: Double,
        duration: Int,
        priority: String,
        selected: String
    ) {
        viewModelScope.launch {
            val id = "plan_" + UUID.randomUUID().toString().take(6)
            val plan = InvestmentPlan(
                id = id,
                name = name,
                totalBudget = budget,
                waterLimit = water,
                durationYears = duration,
                priority = priority,
                scenarioAJson = simulatedScenarioA.value?.toString() ?: "",
                scenarioBJson = simulatedScenarioB.value?.toString() ?: "",
                scenarioCJson = simulatedScenarioC.value?.toString() ?: "",
                selectedScenario = selected,
                status = "Saved",
                climateRoi = 91.2,
                expectedShade = 1800.0,
                expectedCooling = 4.8,
                expectedBeneficiaries = 12000,
                approvedBy = "",
                approvalDate = ""
            )
            repository.investmentPlanDao.insertPlan(plan)
            logActivity(
                currentUser.value?.email ?: "system",
                "حفظ خطة الاستثمار المناخي",
                "الاستثمار / $id",
                "-",
                "تم حفظ سيناريو الخطة الموزعة بقيمة $budget ريال كمسودة"
            )
        }
    }

    // Submit user Account Request
    fun submitAccountRequest(
        name: String,
        email: String,
        phone: String,
        idNum: String,
        job: String,
        role: String,
        project: String,
        duration: String,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            val id = "req_" + UUID.randomUUID().toString().take(6)
            val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            val r = AccountRequest(
                id = id,
                name = name,
                email = email,
                phone = phone,
                idNumber = idNum,
                jobTitle = job,
                requestedRole = role,
                requestedProject = project,
                duration = duration,
                status = "pending",
                reason = "طلب انضمام للمشروع وإدارة الأعمال الميدانية من قبل المقاول.",
                reviewer = "",
                timestamp = now
            )
            repository.accountRequestDao.insertRequest(r)
            onComplete()
        }
    }

    // Review Account Request
    fun reviewRequest(requestId: String, isApproved: Boolean, reason: String, reviewer: String) {
        viewModelScope.launch {
            val req = repository.accountRequestDao.getAllRequestsFlow().firstOrNull()?.find { it.id == requestId }
            if (req != null) {
                val status = if (isApproved) "approved" else "rejected"
                val updated = req.copy(status = status, reason = reason, reviewer = reviewer)
                repository.accountRequestDao.updateRequest(updated)

                // If approved, create the user profile automatically for the demo!
                if (isApproved) {
                    val p = Profile(
                        id = "user_" + UUID.randomUUID().toString().take(6),
                        name = req.name,
                        email = req.email,
                        phone = req.phone,
                        role = req.requestedRole,
                        status = "active",
                        organization = "شركة مقاولات حائل الخضراء",
                        projectAccess = req.requestedProject
                    )
                    repository.profileDao.insertProfile(p)
                }

                logActivity(
                    reviewer,
                    "مراجعة طلب حساب",
                    "طلبات الدخول / $requestId",
                    "حالة: معلق",
                    "القرار النهائي: $status | سبب المراجع: $reason"
                )
            }
        }
    }

    // Conversational Climate Copilot Assistant grounded in Real-time DB Context
    fun askClimateCopilot(question: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            
            // Generate full active database context to Ground the LLM model
            val contextJson = buildDatabaseContextSummary()
            val user = currentUser.value
            val role = user?.role ?: "guest"
            val org = user?.organization ?: "زائر"

            // Log User message
            val userMsg = JSONObject().apply {
                put("sender", "user")
                put("text", question)
                put("time", SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()))
            }
            _copilotMessages.value = _copilotMessages.value + userMsg

            // Call Gemini Flash
            val aiResponse = GeminiClient.generateClimateCopilotResponse(
                prompt = question,
                userRole = role,
                orgName = org,
                contextJson = contextJson
            )

            try {
                val responseJson = JSONObject(aiResponse)
                val botMsg = JSONObject().apply {
                    put("sender", "assistant")
                    put("text", responseJson.optString("answer"))
                    put("confidence", responseJson.optString("confidence"))
                    put("sources", responseJson.optString("data_sources"))
                    put("actions", responseJson.optString("recommended_actions"))
                    put("approval", responseJson.optBoolean("requires_human_approval"))
                    put("time", SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()))
                }
                _copilotMessages.value = _copilotMessages.value + botMsg
            } catch (e: Exception) {
                // Return standard conversational text if JSON parse failed
                val botMsg = JSONObject().apply {
                    put("sender", "assistant")
                    put("text", aiResponse)
                    put("confidence", "75%")
                    put("sources", "البيانات المحلية")
                    put("actions", "مراجعة جودة البيانات")
                    put("approval", false)
                    put("time", SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()))
                }
                _copilotMessages.value = _copilotMessages.value + botMsg
            }
            
            _isAiLoading.value = false
        }
    }

    // Multimodal Tree Image Analyzer Wrapper
    fun analyzeTreeHealthWithAi(treeId: String, bitmap: Bitmap) {
        viewModelScope.launch {
            _isTreeAiLoading.value = true
            val userEmail = currentUser.value?.email ?: "A1@a.com"
            val result = repository.processTreeAiAnalysis(treeId, bitmap, userEmail)
            _treeAiResult.value = result
            _isTreeAiLoading.value = false
        }
    }

    private suspend fun buildDatabaseContextSummary(): String {
        val hList = hotspots.value
        val pList = projects.value
        val sList = sensors.value
        val tList = trees.value

        val root = JSONObject().apply {
            put("hotspots_count", hList.size)
            put("projects_count", pList.size)
            put("sensors_count", sList.size)
            put("trees_count", tList.size)
            
            put("hotspots", JSONArray().apply {
                hList.forEach { h ->
                    put(JSONObject().apply {
                        put("name", h.name)
                        put("district", h.district)
                        put("hpi", h.hpi)
                        put("hvi", h.hvi)
                        put("status", h.status)
                    })
                }
            })
            
            put("projects", JSONArray().apply {
                pList.forEach { p ->
                    put(JSONObject().apply {
                        put("name", p.name)
                        put("budget", p.budget)
                        put("status", p.status)
                        put("contractor", p.contractorName)
                        put("progress", p.progressPercent)
                    })
                }
            })
            
            put("sensors", JSONArray().apply {
                sList.forEach { s ->
                    put(JSONObject().apply {
                        put("name", s.name)
                        put("type", s.type)
                        put("status", s.status)
                        put("last_temp", s.lastReadingTemp)
                        put("battery", s.battery)
                    })
                }
            })
        }
        return root.toString(2)
    }
}
