package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class ClimateRepository(private val db: AppDatabase) {

    // DAOs
    val profileDao = db.profileDao()
    val hotspotDao = db.hotspotDao()
    val projectDao = db.projectDao()
    val sensorDao = db.sensorDao()
    val sensorReadingDao = db.sensorReadingDao()
    val investmentPlanDao = db.investmentPlanDao()
    val treeDao = db.treeDao()
    val climateMemoryDao = db.climateMemoryDao()
    val auditLogDao = db.auditLogDao()
    val accountRequestDao = db.accountRequestDao()

    // Flows
    val allProfiles: Flow<List<Profile>> = profileDao.getAllProfilesFlow()
    val allHotspots: Flow<List<Hotspot>> = hotspotDao.getAllHotspotsFlow()
    val allSensors: Flow<List<Sensor>> = sensorDao.getAllSensorsFlow()
    val recentReadings: Flow<List<SensorReading>> = sensorReadingDao.getRecentReadingsFlow()
    val allInvestmentPlans: Flow<List<InvestmentPlan>> = investmentPlanDao.getAllPlansFlow()
    val allTrees: Flow<List<Tree>> = treeDao.getAllTreesFlow()
    val allClimateMemory: Flow<List<ClimateMemory>> = climateMemoryDao.getAllMemoryFlow()
    val allAuditLogs: Flow<List<AuditLog>> = auditLogDao.getAllLogsFlow()
    val allAccountRequests: Flow<List<AccountRequest>> = accountRequestDao.getAllRequestsFlow()

    // Project Flow with Contractor Isolation
    fun getProjectsFlow(userRole: String, userEmail: String, orgName: String): Flow<List<Project>> {
        return if (userRole == "contractor_admin" || userRole == "contractor_engineer") {
            // Isolation: only see projects assigned to their organization
            projectDao.getProjectsForContractorFlow(orgName)
        } else {
            projectDao.getAllProjectsFlow()
        }
    }

    // Initialize with Seed Data
    suspend fun checkAndSeedDatabase() = withContext(Dispatchers.IO) {
        val existingProfiles = profileDao.getAllProfilesFlow().firstOrNull()
        if (existingProfiles.isNullOrEmpty()) {
            Log.d("ClimateRepository", "Database is empty! Seeding default data...")
            seedDefaultData()
        }
    }

    private suspend fun seedDefaultData() {
        val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        // 1. Seed Demo User Profiles (Matching Prompt Requirements)
        val p1 = Profile(
            id = "user_operator_1",
            name = "مشغل المنصة (أحمد)",
            email = "A1@a.com",
            phone = "+966501112233",
            role = "platform_operator",
            status = "active",
            organization = "الشركة المشغلة لمنصة حائل",
            projectAccess = "all"
        )
        val p2 = Profile(
            id = "user_government_1",
            name = "المدير الحكومي (سلطان)",
            email = "A2@a.com",
            phone = "+966502223344",
            role = "government_admin",
            status = "active",
            organization = "أمانة منطقة حائل",
            projectAccess = "all"
        )
        val p3 = Profile(
            id = "user_contractor_1",
            name = "المقاول المنفذ (خالد)",
            email = "a3@a.com",
            phone = "+966503334455",
            role = "contractor_admin",
            status = "active",
            organization = "شركة مقاولات حائل الخضراء",
            projectAccess = "all"
        )
        profileDao.insertProfile(p1)
        profileDao.insertProfile(p2)
        profileDao.insertProfile(p3)

        // 2. Seed Hotspots (Hail Districts)
        val hotspots = listOf(
            Hotspot(
                id = "hotspot_1",
                name = "بؤرة حي النقرة الحرارية",
                district = "النقرة",
                hpi = 2.45,
                hvi = 0.85,
                confidence = 0.92,
                status = "critical",
                date = "2026-07-15",
                populationCount = 14500,
                schoolsCount = 6,
                hospitalsCount = 1,
                mosquesCount = 12,
                outdoorWorkersCount = 340,
                transitHubsCount = 4,
                elderlyCount = 920,
                childrenCount = 2800,
                shadeDeficitPercent = 82.5,
                greenDeficitPercent = 90.0,
                satelliteTempMax = 48.2,
                rootCausesJson = JSONArray().put("انخفاض نسبة الغطاء النباتي الحرج").put("تراكم المواد الداكنة ومواقف السيارات المكشوفة").put("الانبعاثات الناجمة عن الكثافة المرورية في شوارع الحي التجارية").toString(),
                historicalMeasurementsJson = JSONArray().apply {
                    put(JSONObject().put("time", "09:00").put("temp", 36.4).put("shade", 15.0))
                    put(JSONObject().put("time", "12:00").put("temp", 45.1).put("shade", 5.0))
                    put(JSONObject().put("time", "15:00").put("temp", 48.2).put("shade", 3.0))
                    put(JSONObject().put("time", "18:00").put("temp", 41.3).put("shade", 10.0))
                }.toString()
            ),
            Hotspot(
                id = "hotspot_2",
                name = "بؤرة حي برزان التاريخي",
                district = "برزان",
                hpi = 2.10,
                hvi = 0.91,
                confidence = 0.88,
                status = "critical",
                date = "2026-07-16",
                populationCount = 19200,
                schoolsCount = 4,
                hospitalsCount = 2,
                mosquesCount = 18,
                outdoorWorkersCount = 520,
                transitHubsCount = 8,
                elderlyCount = 1450,
                childrenCount = 3100,
                shadeDeficitPercent = 89.0,
                greenDeficitPercent = 95.0,
                satelliteTempMax = 46.8,
                rootCausesJson = JSONArray().put("شوارع ضيقة ومباني متلاصقة تمنع التهوية").put("غياب شبه كامل للأشجار في الممرات والمواقف العامة").put("أسطح الممتلكات والمحلات التقليدية الداكنة الحابسة للحرارة").toString(),
                historicalMeasurementsJson = JSONArray().apply {
                    put(JSONObject().put("time", "09:00").put("temp", 35.8).put("shade", 20.0))
                    put(JSONObject().put("time", "12:00").put("temp", 44.2).put("shade", 8.0))
                    put(JSONObject().put("time", "15:00").put("temp", 46.8).put("shade", 5.0))
                    put(JSONObject().put("time", "18:00").put("temp", 40.2).put("shade", 14.0))
                }.toString()
            ),
            Hotspot(
                id = "hotspot_3",
                name = "منطقة الخزامى السكنية",
                district = "الخزامى",
                hpi = 1.75,
                hvi = 0.62,
                confidence = 0.94,
                status = "monitoring",
                date = "2026-07-17",
                populationCount = 8800,
                schoolsCount = 3,
                hospitalsCount = 0,
                mosquesCount = 5,
                outdoorWorkersCount = 120,
                transitHubsCount = 2,
                elderlyCount = 430,
                childrenCount = 1500,
                shadeDeficitPercent = 65.0,
                greenDeficitPercent = 74.0,
                satelliteTempMax = 42.5,
                rootCausesJson = JSONArray().put("تصاميم إسفلتية عريضة غير مظللة").put("توسع سكني سريع مع تأخر تشجير الأرصفة").toString(),
                historicalMeasurementsJson = JSONArray().apply {
                    put(JSONObject().put("time", "09:00").put("temp", 33.2).put("shade", 30.0))
                    put(JSONObject().put("time", "12:00").put("temp", 40.5).put("shade", 15.0))
                    put(JSONObject().put("time", "15:00").put("temp", 42.5).put("shade", 12.0))
                    put(JSONObject().put("time", "18:00").put("temp", 38.0).put("shade", 22.0))
                }.toString()
            )
        )
        hotspotDao.insertHotspots(hotspots)

        // 3. Seed Sensors and Municipal Assets
        val sensors = listOf(
            Sensor(
                id = "sensor_01",
                name = "حساس جودة الهواء والمناخ - النقرة 1",
                type = "Dedicated",
                status = "online",
                battery = 98,
                signal = 89,
                latitude = 27.5211,
                longitude = 41.6811,
                lastReadingTemp = 42.1,
                lastReadingHumidity = 14.5,
                lastReadingFillLevel = 0.0,
                locationName = "حي النقرة، شارع الأمير نايف",
                lastReadingTime = now,
                confidence = 0.95,
                isDualPurpose = false,
                assetType = "independent_sensor",
                maintenanceHistoryJson = JSONArray().put("معايرة دورية للحساس في يناير 2026").toString()
            ),
            Sensor(
                id = "sensor_dual_02",
                name = "حاوية ذكية مدمجة بيئياً - برزان 1",
                type = "Dual-Purpose Waste",
                status = "online",
                battery = 76,
                signal = 94,
                latitude = 27.5143,
                longitude = 41.7225,
                lastReadingTemp = 44.5,
                lastReadingHumidity = 12.1,
                lastReadingFillLevel = 45.2, // Container is 45% full
                locationName = "سوق برزان الشعبي، قرب مواقف البلدية",
                lastReadingTime = now,
                confidence = 0.91,
                isDualPurpose = true,
                assetType = "smart_waste_container",
                maintenanceHistoryJson = JSONArray().put("تنظيف وتطهير الحاوية الخارجي").toString()
            ),
            Sensor(
                id = "sensor_dual_03",
                name = "عمود إنارة ذكي مناخي - الخزامى 1",
                type = "Dual-Purpose Pole",
                status = "online",
                battery = 100, // Solar-powered grid
                signal = 91,
                latitude = 27.5312,
                longitude = 41.6624,
                lastReadingTemp = 39.8,
                lastReadingHumidity = 16.8,
                lastReadingFillLevel = 0.0,
                locationName = "شارع الخزامى العام، مدخل الممشى",
                lastReadingTime = now,
                confidence = 0.96,
                isDualPurpose = true,
                assetType = "smart_light_pole",
                maintenanceHistoryJson = JSONArray().put("تحديث البرمجيات الثابتة للشبكة اللاسلكية").toString()
            ),
            Sensor(
                id = "sensor_04",
                name = "حساس الرطوبة والري الذكي - الوادي",
                type = "Dedicated",
                status = "offline",
                battery = 12,
                signal = 0,
                latitude = 27.5411,
                longitude = 41.7411,
                lastReadingTemp = 37.5,
                lastReadingHumidity = 22.0,
                lastReadingFillLevel = 0.0,
                locationName = "حي الوادي، ممشى الحديقة العامة",
                lastReadingTime = "2026-07-17 14:00:00",
                confidence = 0.50,
                isDualPurpose = false,
                assetType = "independent_sensor",
                maintenanceHistoryJson = JSONArray().put("تنبيه انخفاض البطارية وانقطاع الإرسال").toString()
            )
        )
        sensorDao.insertSensors(sensors)

        // Seed initial readings
        for (sensor in sensors) {
            sensorReadingDao.insertReading(
                SensorReading(
                    sensorId = sensor.id,
                    timestamp = System.currentTimeMillis() - 3600000,
                    temperature = sensor.lastReadingTemp - 2.0,
                    humidity = sensor.lastReadingHumidity + 3.0,
                    fillLevel = sensor.lastReadingFillLevel,
                    battery = sensor.battery,
                    signal = sensor.signal,
                    latitude = sensor.latitude,
                    longitude = sensor.longitude
                )
            )
            sensorReadingDao.insertReading(
                SensorReading(
                    sensorId = sensor.id,
                    timestamp = System.currentTimeMillis(),
                    temperature = sensor.lastReadingTemp,
                    humidity = sensor.lastReadingHumidity,
                    fillLevel = sensor.lastReadingFillLevel,
                    battery = sensor.battery,
                    signal = sensor.signal,
                    latitude = sensor.latitude,
                    longitude = sensor.longitude
                )
            )
        }

        // 4. Seed Climate Memory (Historical Lessons)
        val memory = listOf(
            ClimateMemory(
                id = "memory_1",
                intervention = "تشجير الشوارع والممرات السكنية بأشجار الطلح الملائمة لبيئة حائل",
                location = "حي النقرة العام",
                treeSpecies = "الطلح المحلي (Acacia gerrardii)",
                soil = "تربة طينية رملية جافة",
                water = 450.0, // m3/year
                cost = 250000.0,
                survivalRate = 94.2,
                shadeArea = 1200.0,
                temperatureEffect = -3.2,
                maintenanceLevel = "low",
                contractor = "شركة مقاولات حائل الخضراء",
                durationMonths = 12,
                learnedPointsJson = JSONArray().put("أثبت الطلح قدرة فائقة على تحمل جفاف صيف حائل الشديد").put("الري بالتنقيط المعالج في ساعات المساء زاد نسبة البقاء بـ 15%").put("يحسن الطلح تماسك التربة ويمنع انجراف الممرات").toString()
            ),
            ClimateMemory(
                id = "memory_2",
                intervention = "طلاء الأسطح والمواقف بالإسفلت البارد العاكس للحرارة (Cool Pavements)",
                location = "مواقف سوق برزان المركزي",
                treeSpecies = "لا يوجد (طلاء هندسي)",
                soil = "إسفلت وخرسانة",
                water = 0.0,
                cost = 180000.0,
                survivalRate = 100.0,
                shadeArea = 2500.0,
                temperatureEffect = -5.4, // Direct reduction in surface temp
                maintenanceLevel = "medium",
                contractor = "المقاولات الهندسية لبلدية حائل",
                durationMonths = 3,
                learnedPointsJson = JSONArray().put("انخفاض مباشر في حرارة الأسطح الإسفلتية بمقدار 12 درجة مئوية").put("تقليل حمل التبريد والتكييف للمحلات التجارية المجاورة بنسبة 8%").put("يحتاج الطلاء لإعادة تهيئة كل سنتين بسبب الاحتكاك والغبار").toString()
            )
        )
        climateMemoryDao.insertMemories(memory)

        // 5. Seed Projects
        val project1 = Project(
            id = "project_1",
            name = "مشروع واحة التبريد المستدام - النقرة",
            code = "PRJ-HAIL-2026-001",
            description = "تشجير مكثف لشارع الأمير نايف والشوارع المحيطة بالمدارس، مدمج بحساسات الري التلقائي ومقاعد مكافحة الجزر الحرارية لرفع نسبة المظلات وتبريد الهواء.",
            district = "النقرة",
            gpsBoundary = "27.5200, 41.6800 to 27.5250, 41.6850",
            hotspotId = "hotspot_1",
            interventionType = "Nature-First",
            budget = 4200000.0,
            waterAllocation = 12000.0,
            startDate = "2026-04-01",
            endDate = "2026-12-31",
            ownerOrganization = "أمانة منطقة حائل",
            contractorId = "user_contractor_1",
            contractorName = "شركة مقاولات حائل الخضراء",
            projectManager = "م. فهد التميمي",
            controlZone = "مربع حي النقرة الشمالي (منطقة القياس المعياري)",
            status = "Execution", // In execution phase
            tasksJson = JSONArray().apply {
                put(JSONObject().put("task", "تحديد وحفر مواقع الأشجار بمحاذاة الرصيف").put("status", "completed").put("assigned", "م. خالد"))
                put(JSONObject().put("task", "تركيب شبكة ري تحت أرضية ذكية وموصلة بحساسات الرطوبة").put("status", "completed").put("assigned", "م. يوسف"))
                put(JSONObject().put("task", "غرس 600 شتلة طلح نجد وسدر بري").put("status", "in_progress").put("assigned", "م. خالد"))
                put(JSONObject().put("task", "تركيب العدادات الذكية لقياس استهلاك المياه").put("status", "pending").put("assigned", "م. يوسف"))
            }.toString(),
            commentsJson = JSONArray().apply {
                put(JSONObject().put("user", "م. خالد (المقاول)").put("comment", "تم اكتمال المرحلة الثانية وتوصيل صمامات الري بنجاح.").put("time", "2026-07-16 10:30"))
                put(JSONObject().put("user", "سلطان (الأمانة)").put("comment", "يرجى مراقبة منسوب المياه وضمان ري الأشجار بالليل فقط لتجنب التبخر.").put("time", "2026-07-16 11:00"))
            }.toString(),
            approvalsJson = JSONArray().apply {
                put(JSONObject().put("step", "التصميم الفني والميزانية").put("approvedBy", "سلطان (الأمانة)").put("status", "approved").put("date", "2026-03-15"))
                put(JSONObject().put("step", "طلب صرف الدفعة الأولى للفاتورة رقم 1").put("approvedBy", "أحمد (مشغل المنصة)").put("status", "approved").put("date", "2026-05-10"))
            }.toString(),
            changeRequestsJson = JSONArray().apply {
                put(JSONObject().put("id", "cr_1").put("title", "تعديل فصائل الأشجار في الممرات الضيقة").put("desc", "استبدال السدر بالطلح ليتناسب مع عرض الممشى.").put("status", "approved").put("requestedBy", "المقاول").put("date", "2026-05-20"))
            }.toString(),
            risksJson = JSONArray().apply {
                put(JSONObject().put("id", "risk_1").put("title", "انخفاض ضغط المياه المعالجة").put("impact", "high").put("mitigation", "تثبيت خزانات تجميع مياه إضافية لضمان استمرارية الري في أوقات الطوارئ"))
            }.toString(),
            budgetItemsJson = JSONArray().apply {
                put(JSONObject().put("item", "شتلات وأشجار").put("allocated", 1500000.0).put("spent", 1200000.0))
                put(JSONObject().put("item", "شبكات ري وحساسات").put("allocated", 1200000.0).put("spent", 1200000.0))
                put(JSONObject().put("item", "أعمال مدنية ومقاعد تبريد").put("allocated", 1000000.0).put("spent", 400000.0))
                put(JSONObject().put("item", "احتياطي طوارئ").put("allocated", 500000.0).put("spent", 0.0))
            }.toString(),
            progressPercent = 65
        )

        val project2 = Project(
            id = "project_2",
            name = "مشروع تظليل وتبريد سوق برزان التاريخي",
            code = "PRJ-HAIL-2026-002",
            description = "تحويل أزقة وممرات برزان القديمة وشوارع السوق الشعبي إلى مناطق منخفضة الحرارة عبر تظليل خفيف عاكس للحرارة، طلاء مواقف السيارات باللون البارد، وتركيب مروّحات رذاذ مائي ذكية تعمل أوقات الذروة.",
            district = "برزان",
            gpsBoundary = "27.5140, 41.7220 to 27.5150, 41.7230",
            hotspotId = "hotspot_2",
            interventionType = "Fast Cooling",
            budget = 2800000.0,
            waterAllocation = 4000.0,
            startDate = "2026-05-01",
            endDate = "2026-11-30",
            ownerOrganization = "أمانة منطقة حائل",
            contractorId = "user_contractor_1",
            contractorName = "شركة مقاولات حائل الخضراء",
            projectManager = "م. عادل الشمري",
            controlZone = "المنطقة الوسطى لسوق برزان القديم",
            status = "Field Verification", // Field verification phase
            tasksJson = JSONArray().apply {
                put(JSONObject().put("task", "تنظيف أسطح الطرق المستهدفة بالطلاء البارد").put("status", "completed").put("assigned", "م. عادل"))
                put(JSONObject().put("task", "تطبيق طلاء البارد العاكس للإشعاع الشمسي على المواقف").put("status", "completed").put("assigned", "م. عادل"))
                put(JSONObject().put("task", "تركيب تظليلات معلقة من الأقمشة المهواة عالية الانعكاس في الممرات").put("status", "completed").put("assigned", "م. خالد"))
                put(JSONObject().put("task", "تثبيت وتكامل مروّحات الرذاذ الميكانيكية المربوطة بمجس رطوبة الجو").put("status", "in_progress").put("assigned", "م. خالد"))
            }.toString(),
            commentsJson = JSONArray().apply {
                put(JSONObject().put("user", "م. عادل (المقاول)").put("comment", "تم إنجاز 90% من طلاء الأرصفة والمواقف الباردة. الفارق الحراري لسطح الأرض بلغ 11 درجة مئوية.").put("time", "2026-07-17 12:45"))
            }.toString(),
            approvalsJson = JSONArray().apply {
                put(JSONObject().put("step", "اعتماد تصميم الظل الخفيف").put("approvedBy", "سلطان (الأمانة)").put("status", "approved").put("date", "2026-04-20"))
            }.toString(),
            changeRequestsJson = JSONArray().toString(),
            risksJson = JSONArray().apply {
                put(JSONObject().put("id", "risk_1").put("title", "انسداد فوهات الرذاذ بسبب كلس المياه").put("impact", "medium").put("mitigation", "استخدام فلاتر تصفية ومعالجة المياه قبل دفعها للمراوح"))
            }.toString(),
            budgetItemsJson = JSONArray().apply {
                put(JSONObject().put("item", "طلاء الإسفلت البارد").put("allocated", 1000000.0).put("spent", 950000.0))
                put(JSONObject().put("item", "سواتر التظليل المعلقة").put("allocated", 1200000.0).put("spent", 1200000.0))
                put(JSONObject().put("item", "شبكة الرذاذ والتحكم").put("allocated", 600000.0).put("spent", 400000.0))
            }.toString(),
            progressPercent = 88
        )
        projectDao.insertProjects(listOf(project1, project2))

        // 6. Seed Trees
        val trees = listOf(
            Tree(
                id = "tree_101",
                species = "سدر بلدي (Ziziphus spina-christi)",
                health = "healthy",
                projectId = "project_1",
                latitude = 27.5215,
                longitude = 41.6815,
                lastIrrigationDate = now,
                waterConsumption = 12.4,
                coolingContribution = 1.4,
                qrCode = "HAIL-TREE-101",
                photoUri = "",
                ageYears = 3,
                speciesConfidence = 0.98,
                visualHealthIssuesJson = JSONArray().toString(),
                growthTimelineJson = JSONArray().apply {
                    put(JSONObject().put("date", "2026-04-05").put("status", "مغروسة حديثاً").put("height", "1.2m"))
                    put(JSONObject().put("date", "2026-06-15").put("status", "نمو طبيعي ممتاز").put("height", "1.8m"))
                }.toString(),
                locationName = "شارع الأمير نايف، مقابل المدرسة الثانوية"
            ),
            Tree(
                id = "tree_102",
                species = "طلح نجد (Acacia gerrardii)",
                health = "warning",
                projectId = "project_1",
                latitude = 27.5218,
                longitude = 41.6820,
                lastIrrigationDate = "2026-07-16 19:00:00",
                waterConsumption = 8.2,
                coolingContribution = 0.9,
                qrCode = "HAIL-TREE-102",
                photoUri = "",
                ageYears = 2,
                speciesConfidence = 0.94,
                visualHealthIssuesJson = JSONArray().put("جفاف جزئي لبعض الأوراق بسبب عطل مؤقت في صمام الري").toString(),
                growthTimelineJson = JSONArray().apply {
                    put(JSONObject().put("date", "2026-04-10").put("status", "مغروسة حديثاً").put("height", "1.0m"))
                    put(JSONObject().put("date", "2026-07-15").put("status", "شحوب في اللون واصفرار الأوراق").put("height", "1.4m"))
                }.toString(),
                locationName = "شارع الأمير نايف، قرب التقاطع التجاري"
            )
        )
        treeDao.insertTrees(trees)

        // 7. Seed System Requests
        val req1 = AccountRequest(
            id = "req_1001",
            name = "عبدالرحمن الشمري",
            email = "abd@a.com",
            phone = "+966509998887",
            idNumber = "1098883344",
            jobTitle = "مهندس موقع ميداني",
            requestedRole = "contractor_engineer",
            requestedProject = "PRJ-HAIL-2026-001 (مشروع واحة التبريد)",
            duration = "12 شهر",
            status = "pending",
            reason = "متابعة أعمال تشجير شارع الأمير نايف ورفع التقارير الميدانية اليومية وصور قبل وبعد ومؤشرات الري.",
            reviewer = "",
            timestamp = now
        )
        accountRequestDao.insertRequest(req1)

        // 8. Seed Audit Log
        val log1 = AuditLog(
            who = "A1@a.com",
            action = "تهيئة النظام",
            entity = "نظام البيانات الرئيسي",
            beforeState = "فارغ",
            afterState = "تم بذر البيانات التجريبية الأولية بنجاح لمدينة حائل",
            date = now,
            ipAddress = "127.0.0.1"
        )
        auditLogDao.insertLog(log1)
    }

    // Insert Field Report Evidence
    suspend fun submitFieldReport(
        projectId: String,
        userEmail: String,
        photoBefore: String,
        photoAfter: String,
        gps: String,
        treeCount: Int,
        waterUsed: Double,
        progress: Int,
        notes: String
    ) = withContext(Dispatchers.IO) {
        val project = projectDao.getProjectById(projectId) ?: return@withContext
        
        // Update project progress
        val updatedProject = project.copy(
            progressPercent = progress,
            waterAllocation = project.waterAllocation + waterUsed,
            lastUpdated = System.currentTimeMillis()
        )
        projectDao.updateProject(updatedProject)

        // Audit the log
        auditLogDao.insertLog(
            AuditLog(
                who = userEmail,
                action = "رفع تقرير ميداني",
                entity = "المشاريع / $projectId",
                beforeState = "نسبة الإنجاز: ${project.progressPercent}%",
                afterState = "إنجاز جديد: $progress% | أشجار مغروسة: $treeCount | إحداثيات GPS: $gps | ملاحظات المقاول: $notes",
                date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
                ipAddress = "192.168.1.45"
            )
        )
    }

    // Submit Sensor REST Ingestion Payload
    suspend fun ingestSensorReading(
        sensorId: String,
        temp: Double,
        humidity: Double,
        fillLevel: Double,
        battery: Int,
        signal: Int,
        lat: Double,
        lng: Double
    ): Boolean = withContext(Dispatchers.IO) {
        val sensor = sensorDao.getSensorById(sensorId) ?: return@withContext false
        val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        val updatedSensor = sensor.copy(
            lastReadingTemp = temp,
            lastReadingHumidity = humidity,
            lastReadingFillLevel = fillLevel,
            battery = battery,
            signal = signal,
            latitude = lat,
            longitude = lng,
            lastReadingTime = now
        )
        sensorDao.updateSensor(updatedSensor)

        sensorReadingDao.insertReading(
            SensorReading(
                sensorId = sensorId,
                timestamp = System.currentTimeMillis(),
                temperature = temp,
                humidity = humidity,
                fillLevel = fillLevel,
                battery = battery,
                signal = signal,
                latitude = lat,
                longitude = lng
            )
        )

        return@withContext true
    }

    // AI Analysis of a Tree Image
    suspend fun processTreeAiAnalysis(
        treeId: String,
        bitmap: Bitmap,
        userEmail: String
    ): JSONObject? = withContext(Dispatchers.IO) {
        val tree = treeDao.getTreeById(treeId) ?: return@withContext null
        val responseText = GeminiClient.analyzeTreeImage(bitmap)
        try {
            val json = JSONObject(responseText)
            val species = json.optString("possible_species", tree.species)
            val confidence = json.optDouble("confidence", tree.speciesConfidence)
            val health = json.optString("visual_health", tree.health)
            val issues = json.optString("visible_issues", "لا يوجد مشاكل واضحة")
            val recommendation = json.optString("recommendation", "")

            val updatedTree = tree.copy(
                species = species,
                speciesConfidence = confidence,
                health = health,
                visualHealthIssuesJson = JSONArray().put(issues).put(recommendation).toString()
            )
            treeDao.updateTree(updatedTree)

            auditLogDao.insertLog(
                AuditLog(
                    who = userEmail,
                    action = "تحليل شجرة بالذكاء الاصطناعي",
                    entity = "الأشجار / $treeId",
                    beforeState = "فصيل الشجرة: ${tree.species}",
                    afterState = "تشخيص AI الجديد: $species | مستوى الصحة: $health | الثقة: $confidence",
                    date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
                    ipAddress = "127.0.0.1"
                )
            )
            return@withContext json
        } catch (e: Exception) {
            Log.e("ClimateRepository", "Failed to parse Tree AI JSON response: $responseText", e)
            return@withContext null
        }
    }
}
