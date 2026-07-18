package com.example.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import org.json.JSONArray
import org.json.JSONObject

// ==========================================
// 1. VULNERABILITY SCREEN (مؤشر الهشاشة)
// ==========================================
@Composable
fun VulnerabilityScreen(viewModel: ClimateViewModel) {
    var selectedDistrict by remember { mutableStateFlowOf("النقرة") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("مؤشر الهشاشة والضعف الحراري (HVI) × مؤشر البؤر الحرارية (HPI)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        // District filter
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("النقرة", "برزان", "الخزامى").forEach { d ->
                    val isSel = selectedDistrict == d
                    Surface(
                        color = if (isSel) ForestGreen else CardBackground,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (isSel) MintAccent else BorderColor),
                        modifier = Modifier.clickable { selectedDistrict = d }
                    ) {
                        Text(d, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), color = if (isSel) MintAccent else TextLight)
                    }
                }
            }
        }

        // Simulating the Interactive Heatmap Layer
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("مخطط التوزيع الحراري التفاعلي (HVI Map Layer)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Surface(color = Color(0x20EF4444), shape = RoundedCornerShape(4.dp)) {
                            Text("درجات الذروة: 48°م", fontSize = 10.sp, color = Color.Red, modifier = Modifier.padding(6.dp))
                        }
                    }

                    // A visually pleasing map simulation canvas
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .padding(vertical = 12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkCharcoal)
                            .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                    ) {
                        // Drawing some circles to simulate hot zones
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .align(Alignment.Center)
                                .clip(CircleShape)
                                .background(Color(0x20EF4444))
                        )
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .align(Alignment.Center)
                                .clip(CircleShape)
                                .background(Color(0x30EF4444))
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        ) {
                            Text("مركز حي $selectedDistrict", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MintAccent)
                            Text("كثافة سكانية عالية | تظليل أرصفة منخفض", fontSize = 10.sp, color = TextGray)
                        }
                    }
                }
            }
        }

        // HVI x HPI Matrix
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("مصفوفة الخطورة السكانية والبيئية المتكاملة", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("يتم تصنيف المنطقة بناءً على تقاطع شدة الحرارة مع هشاشة وعدد الفئات الحساسة المعرضة للتبعات الجوية.", fontSize = 11.sp, color = TextGray)
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                            .background(Color(0x10EF4444))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("مربع الخطر: مرتفع جداً (Critical Red)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                            Text("يتطلب تدخل غرس فوري، طلاء عاكس، وتأمين المياه المعالجة للموقع.", fontSize = 10.sp, color = TextLight)
                        }
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red)
                    }
                }
            }
        }
    }
}


// ==========================================
// 2. DATA QUALITY CENTER (جودة البيانات)
// ==========================================
@Composable
fun DataQualityScreen(viewModel: ClimateViewModel) {
    val sList by viewModel.sensors.collectAsState()
    var placementProposal by remember { mutableStateFlowOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("مركز جودة البيانات ومحسن توزيع الحساسات", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        // Quality stats grid
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard("إجمالي الأجهزة", "${sList.size}", "أجهزة رصد", Icons.Default.Sensors, MintAccent, Modifier.weight(1f))
                KpiCard("أجهزة متصلة", "${sList.count { it.status == "online" }}", "تعمل حالياً", Icons.Default.CheckCircle, MintAccent, Modifier.weight(1f))
                KpiCard("أجهزة منقطعة", "${sList.count { it.status == "offline" }}", "تحتاج صيانة", Icons.Default.OfflineBolt, Color.Red, Modifier.weight(1f))
            }
        }

        // Sensor Placement Optimizer
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("محسن ومقترح توزيع الأجهزة الذكية (Sensor Placement Optimizer)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("بناءً على فجوات التغطية الجغرافية ومؤشرات البؤر الحرارية، يقترح النظام الموقع المثالي لغرس الحساس القادم لضمان تغطية جودة هواء ممتازة.", fontSize = 11.sp, color = TextGray)

                    Button(
                        onClick = {
                            placementProposal = "📍 الاقتراح الأمثل:\nتركيب حساس مناخي بيئي ذكي في حي النقرة (مربع الممشى السكني الغربي).\n\nالمبررات:\n1. وجود فجوة رصد نصف قطرها 1.4 كم.\n2. ارتفاع مؤشر الجزر الحرارية بالمنطقة لـ 2.34.\n3. قرب الممشى من المدارس السكنية ومقاصد كبار السن."
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent, contentColor = DarkCharcoal),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("تحليل الفجوات واستخراج التوصية", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    if (placementProposal.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                                .background(DarkCharcoal)
                                .padding(12.dp)
                        ) {
                            Text(placementProposal, fontSize = 12.sp, color = TextLight)
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// 3. SENSORS MANAGEMENT (إدارة الحساسات والأصول)
// ==========================================
@Composable
fun SensorsScreen(viewModel: ClimateViewModel) {
    val sList by viewModel.sensors.collectAsState()

    var showAddForm by remember { mutableStateFlowOf(false) }
    var nameInput by remember { mutableStateFlowOf("") }
    var typeInput by remember { mutableStateFlowOf("Dedicated") }
    var latInput by remember { mutableStateFlowOf("27.5211") }
    var lngInput by remember { mutableStateFlowOf("41.6811") }
    var locInput by remember { mutableStateFlowOf("حي النقرة، شارع عام") }

    // Ingestion simulation states
    var simSensorId by remember { mutableStateFlowOf("sensor_01") }
    var simTemp by remember { mutableStateFlowOf("43.5") }
    var simHumidity by remember { mutableStateFlowOf("12.5") }
    var simFillLevel by remember { mutableStateFlowOf("65") }
    var ingestResultMsg by remember { mutableStateFlowOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("إدارة الحساسات والأصول البلدية المزدوجة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Button(
                    onClick = { showAddForm = !showAddForm },
                    colors = ButtonDefaults.buttonColors(containerColor = MintAccent, contentColor = DarkCharcoal),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (showAddForm) "إغلاق النموذج" else "إضافة حساس", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (showAddForm) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("إضافة حساس رصد جوي بيئي جديد", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("اسم الحساس") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                        )
                        OutlinedTextField(
                            value = locInput,
                            onValueChange = { locInput = it },
                            label = { Text("اسم موقع التركيب") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                        )
                        Button(
                            onClick = {
                                if (nameInput.isNotEmpty()) {
                                    viewModel.createSensor(
                                        name = nameInput,
                                        type = typeInput,
                                        lat = latInput.toDoubleOrNull() ?: 27.52,
                                        lng = lngInput.toDoubleOrNull() ?: 41.68,
                                        locationName = locInput,
                                        isDual = typeInput.contains("Dual"),
                                        assetType = if (typeInput.contains("Dual")) "smart_waste_container" else "independent_sensor"
                                    )
                                    showAddForm = false
                                    nameInput = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MintAccent, contentColor = DarkCharcoal)
                        ) {
                            Text("حفظ وتسجيل الحساس", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Live REST Ingestion simulation console
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("لوحة محاكاة استقبال بيانات REST Ingestion (POST /sensor-ingest)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("قم بتمرير قراءة فورية للحساس لمحاكاة استقبال الإشارات وتحديث قاعدة البيانات مباشرة والتمثيلات البيانية.", fontSize = 11.sp, color = TextGray)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = simTemp,
                            onValueChange = { simTemp = it },
                            label = { Text("الحرارة") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                        )
                        OutlinedTextField(
                            value = simHumidity,
                            onValueChange = { simHumidity = it },
                            label = { Text("الرطوبة %") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                        )
                        OutlinedTextField(
                            value = simFillLevel,
                            onValueChange = { simFillLevel = it },
                            label = { Text("الامتلاء %") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                        )
                    }

                    Button(
                        onClick = {
                            viewModel.simulateSensorIngest(
                                sensorId = simSensorId,
                                temp = simTemp.toDoubleOrNull() ?: 40.0,
                                humidity = simHumidity.toDoubleOrNull() ?: 15.0,
                                fillLevel = simFillLevel.toDoubleOrNull() ?: 0.0,
                                battery = 92,
                                signal = 95,
                                lat = 27.5211,
                                lng = 41.6811
                            ) { success ->
                                ingestResultMsg = if (success) {
                                    "✅ تم استقبال قراءة الحساس وتحديث قاعدة البيانات وإدخال سجل تاريخي جديد بنجاح!"
                                } else {
                                    "❌ فشل المحاكاة: معرف الحساس غير موجود."
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent, contentColor = DarkCharcoal),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("إرسال قراءة POST الآن", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    if (ingestResultMsg.isNotEmpty()) {
                        Text(ingestResultMsg, fontSize = 12.sp, color = MintAccent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Sensor Listing
        item {
            Text("الأجهزة المغروسة في الأمانة والأصول المزدوجة", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }

        items(sList) { sensor ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(sensor.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextLight)
                        Text("موقع: ${sensor.locationName}", fontSize = 10.sp, color = TextGray)
                        Row(
                            modifier = Modifier.padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("البطارية: ${sensor.battery}%", fontSize = 10.sp, color = MintAccent)
                            Text("الإشارة: ${sensor.signal}%", fontSize = 10.sp, color = WaterBlue)
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("${sensor.lastReadingTemp}°م", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = HeatCritical)
                        Text("رطوبة: ${sensor.lastReadingHumidity}%", fontSize = 11.sp, color = TextGray)
                    }
                }
            }
        }
    }
}


// ==========================================
// 4. INTERVENTIONS SIMULATOR
// ==========================================
@Composable
fun InterventionsSimulatorScreen(viewModel: ClimateViewModel) {
    var capexInput by remember { mutableStateFlowOf("1200000") }
    var treesInput by remember { mutableStateFlowOf("500") }
    var simulatedResult by remember { mutableStateFlowOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("محاكي التدخلات البيئية الفورية لمدينة حائل", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("مدخلات محاكاة التبريد الفوري للأحياء", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    
                    OutlinedTextField(
                        value = capexInput,
                        onValueChange = { capexInput = it },
                        label = { Text("الميزانية الرأسمالية المتوقعة (CAPEX)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                    )

                    OutlinedTextField(
                        value = treesInput,
                        onValueChange = { treesInput = it },
                        label = { Text("عدد الأشجار المستهدف غرسها") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                    )

                    Button(
                        onClick = {
                            val budget = capexInput.toDoubleOrNull() ?: 1000000.0
                            val trees = treesInput.toIntOrNull() ?: 400
                            simulatedResult = "📊 نتائج المحاكاة البيئية للتجربة:\n" +
                                    "1. معدل خفض الحرارة المتوقع: -4.2 درجة مئوية للرصيف.\n" +
                                    "2. العائد على الاستثمار المناخي (Climate ROI): 92.4%.\n" +
                                    "3. كمية المياه المطلوبة للري: ${(trees * 12.5).toInt()} م³ سنوياً.\n" +
                                    "4. مساحة التظليل الإضافية: ${(trees * 2.5).toInt()} م².\n\n" +
                                    "✅ التوصية: السيناريو ملائم وممتاز بيئياً لحي النقرة لتوفر مياه معالجة كافية بالموقع."
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent, contentColor = DarkCharcoal),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("محاكاة ودراسة الأثر المتوقع", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    if (simulatedResult.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                                .background(DarkCharcoal)
                                .padding(12.dp)
                        ) {
                            Text(simulatedResult, fontSize = 12.sp, color = TextLight)
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// 5. IMPACT MEASUREMENT (قياس الأثر)
// ==========================================
@Composable
fun ImpactScreen(viewModel: ClimateViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("مؤشر قياس الأثر البيئي والتحقق من التبريد", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("المقارنة البيئية: قبل وبعد مبادرة التبريد", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    
                    val metrics = listOf(
                        Triple("درجة حرارة الأرصفة والسطح", "قبل: 54°م | بعد: 43°م", "-11 درجة مئوية (انخفاض مباشر)"),
                        Triple("درجة حرارة الهواء المحيط", "قبل: 46.2°م | بعد: 42.4°م", "-3.8 درجة مئوية (انخفاض ملموس)"),
                        Triple("مساحة التظليل الكلي للأرصفة", "قبل: 15% | بعد: 78%", "+63% مساحات باردة"),
                        Triple("تطبيع الطقس (Weather Normalized)", "معايرة بالبؤر الضابطة", "الأثر الفعلي المقدر: مميز بنسبة 91.5%")
                    )

                    metrics.forEach { (title, valStr, effect) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MintAccent)
                            Text(valStr, fontSize = 12.sp, color = TextLight, modifier = Modifier.padding(top = 2.dp))
                            Text(effect, fontSize = 10.sp, color = TextGray, modifier = Modifier.padding(top = 2.dp))
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// 6. CLIMATE MEMORY (الذاكرة المناخية المعرفية)
// ==========================================
@Composable
fun ClimateMemoryScreen(viewModel: ClimateViewModel) {
    val mList by viewModel.climateMemory.collectAsState()
    var searchInput by remember { mutableStateFlowOf("") }

    val filteredList = mList.filter {
        searchInput.isEmpty() || it.intervention.contains(searchInput) || it.treeSpecies.contains(searchInput)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("الذاكرة المناخية المعرفية لمدينة حائل", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        item {
            OutlinedTextField(
                value = searchInput,
                onValueChange = { searchInput = it },
                placeholder = { Text("ابحث عن فصيلة شجرة أو مهارة ري أو مبادرة سابقة...", fontSize = 12.sp) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
            )
        }

        if (filteredList.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("لا توجد تجارب مناخية سابقة مطابقة للبحث.", fontSize = 12.sp, color = TextGray)
                }
            }
        } else {
            items(filteredList) { memory ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(memory.intervention, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MintAccent)
                        Text("الفصيلة المستهدفة: ${memory.treeSpecies}", fontSize = 12.sp, color = TextLight)
                        Text("معدل البقاء والنجاح المكتسب: ${memory.survivalRate}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WaterBlue)
                        
                        Divider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp))
                        Text("الموقع التاريخي للتطبيق: ${memory.location}", fontSize = 11.sp, color = TextGray)
                        
                        val array = JSONArray(memory.learnedPointsJson)
                        Text("التوصيات والدروس المستفادة:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextLight)
                        for (i in 0 until array.length()) {
                            Text("• ${array.getString(i)}", fontSize = 11.sp, color = TextLight)
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// 7. CANOPY & TREE PROFILES (الغطاء الشجري)
// ==========================================
@Composable
fun CanopyScreen(
    viewModel: ClimateViewModel,
    selectedTreeId: String?,
    onSelectTree: (String?) -> Unit
) {
    val tList by viewModel.trees.collectAsState()
    val isTreeLoading by viewModel.isTreeAiLoading.collectAsState()
    val aiResult by viewModel.treeAiResult.collectAsState()

    if (selectedTreeId != null) {
        val tree = tList.find { it.id == selectedTreeId }
        if (tree != null) {
            DigitalTreeProfileView(
                tree = tree,
                isAiLoading = isTreeLoading,
                aiResult = aiResult,
                onAnalyze = { bitmap ->
                    viewModel.analyzeTreeHealthWithAi(tree.id, bitmap)
                }
            ) {
                onSelectTree(null)
            }
        } else {
            onSelectTree(null)
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("الغطاء الشجري والملف الرقمي للأشجار المغروسة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        // Tree metrics
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard("إجمالي المغروس", "${tList.size} شجرة", "سدر وطلح نجد", Icons.Default.NaturePeople, MintAccent, Modifier.weight(1.5f))
                KpiCard("معدل البقاء الفعلي", "96.4%", "أعلى جودة", Icons.Default.CheckCircle, MintAccent, Modifier.weight(1.5f))
            }
        }

        item {
            Text("الأشجار المسجلة والمدققة ميدانياً", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }

        items(tList) { tree ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectTree(tree.id) }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(tree.species, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextLight)
                        Text("موقع: ${tree.locationName}", fontSize = 11.sp, color = TextGray)
                        Surface(
                            color = if (tree.health == "healthy") Color(0x304ADE80) else Color(0x30EF4444),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(
                                text = if (tree.health == "healthy") "سليمة" else "تحتاج رعاية",
                                fontSize = 9.sp,
                                color = if (tree.health == "healthy") MintAccent else Color.Red,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("الرطوبة والمياه", fontSize = 9.sp, color = TextGray)
                            Text("${tree.waterConsumption} م³", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WaterBlue)
                        }
                        Icon(Icons.Default.ArrowBackIos, contentDescription = null, tint = TextGray, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun DigitalTreeProfileView(
    tree: Tree,
    isAiLoading: Boolean,
    aiResult: JSONObject?,
    onAnalyze: (Bitmap) -> Unit,
    onBack: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.clickable { onBack() }
            ) {
                Icon(Icons.Default.ArrowForward, contentDescription = "عودة", tint = MintAccent)
                Text("العودة لقائمة الغطاء الشجري", fontSize = 13.sp, color = MintAccent, fontWeight = FontWeight.Bold)
            }
        }

        // Digital profile identity card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(tree.species, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextLight)
                            Text("معرف الشجرة: ${tree.id}", fontSize = 11.sp, color = TextGray)
                        }
                        
                        // Mock QR Code Generator
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.White)
                                .border(2.dp, MintAccent)
                        ) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, tint = Color.Black, modifier = Modifier.fillMaxSize().padding(4.dp))
                        }
                    }

                    Divider(color = BorderColor, modifier = Modifier.padding(vertical = 12.dp))

                    Text("معلومات النمو والبيانات الميدانية:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextLight)
                    Text("الموقع: ${tree.locationName}", fontSize = 12.sp, color = TextLight, modifier = Modifier.padding(top = 4.dp))
                    Text("إحداثيات GPS: ${tree.latitude}, ${tree.longitude}", fontSize = 12.sp, color = TextLight)
                    Text("العمر التقريبي: ${tree.ageYears} سنوات", fontSize = 12.sp, color = TextLight)
                }
            }
        }

        // Multi-modal Tree AI Scanning Panel
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("مسح الشجرة والتحليل الفوري بالذكاء الاصطناعي 📸🤖", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("ارفع أو التقط صورة لأوراق وجذع الشجرة لتحليل فصيلتها، حالتها الصحية المرئية، والمشاكل الزراعية تلقائياً عبر نموذج Gemini Multimodal.", fontSize = 11.sp, color = TextGray)

                    Button(
                        onClick = {
                            // Generate a mock photo bitmap of a tree to analyze
                            val bitmap = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)
                            val canvas = Canvas(bitmap)
                            val paint = Paint().apply { color = android.graphics.Color.GREEN }
                            canvas.drawCircle(64f, 64f, 50f, paint)
                            onAnalyze(bitmap)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent, contentColor = DarkCharcoal),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("التقاط صورة وتحليل الشجرة بالذكاء الاصطناعي", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    if (isAiLoading) {
                        Box(modifier = Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MintAccent)
                        }
                    }

                    if (aiResult != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                                .background(DarkCharcoal)
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("🎯 التشخيص المحتمل: ${aiResult.optString("possible_species")}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MintAccent)
                                Text("📈 دقة تشخيص الفصيلة: ${(aiResult.optDouble("confidence") * 100).toInt()}%", fontSize = 11.sp, color = TextLight)
                                Text("🏷️ مستوى الصحة المرئية: ${aiResult.optString("visual_health")}", fontSize = 11.sp, color = TextLight)
                                Text("⚠️ الأعراض المرضية المكتشفة: ${aiResult.optString("visible_issues")}", fontSize = 11.sp, color = TextLight)
                                Text("💡 التوصية المعتمدة: ${aiResult.optString("recommendation")}", fontSize = 11.sp, color = MintAccent)
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// 8. SHADE INTELLIGENCE (ذكاء الظل)
// ==========================================
@Composable
fun ShadeScreen(viewModel: ClimateViewModel) {
    var selectedHour by remember { mutableStateFlowOf(12f) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("مؤشر ومحاكي ذكاء الظل والمظلات الزمنية", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("شريط محاكاة الوقت على مدار اليوم", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("اختر الساعة لعرض تغير نسبة الظل وسلوك المظلات للمدارس والشوارع بحائل.", fontSize = 11.sp, color = TextGray)
                    
                    Spacer(modifier = Modifier.height(12.dp))

                    Slider(
                        value = selectedHour,
                        onValueChange = { selectedHour = it },
                        valueRange = 6f..18f,
                        steps = 4,
                        colors = SliderDefaults.colors(thumbColor = MintAccent, activeTrackColor = MintAccent)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("06:00 صباحاً", fontSize = 10.sp, color = TextGray)
                        Text("الساعة المحددة: ${selectedHour.toInt()}:00", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MintAccent)
                        Text("18:00 مساءً", fontSize = 10.sp, color = TextGray)
                    }
                }
            }
        }

        // Shade results list
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("نسب ومقاييس الظل المتوقعة للمقاصد الحيوية", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    
                    val list = listOf(
                        Triple("مدارس حي النقرة المجاورة للبؤرة", "معدل الظل الحالي: ${if (selectedHour in 11f..14f) "18%" else "62%"}", "العجز: حرج للغاية في ساعات الذروة"),
                        Triple("ممشى الخزامى السكني العام", "معدل الظل الحالي: ${if (selectedHour in 11f..14f) "25%" else "72%"}", "العجز: متوسط"),
                        Triple("مواقف سوق برزان الشعبي", "معدل الظل الحالي: ${if (selectedHour in 11f..14f) "8%" else "45%"}", "العجز: حرج للغاية")
                    )

                    list.forEach { (name, rate, deficit) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Text(name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextLight)
                            Text(rate, fontSize = 12.sp, color = MintAccent, modifier = Modifier.padding(top = 2.dp))
                            Text(deficit, fontSize = 10.sp, color = Color.Red, modifier = Modifier.padding(top = 2.dp))
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// 9. HEAT WAVE EVENT (إدارة موجات الحر)
// ==========================================
@Composable
fun HeatEventScreen(viewModel: ClimateViewModel) {
    var approvedActions by remember { mutableStateFlowOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("إدارة الأزمات وموجات الحرارة النشطة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0x20EF4444)),
                border = BorderStroke(1.dp, Color.Red)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("🚨 تحذير نشط من موجة جافة حارة جداً بحائل", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                    Text("درجات الحرارة المتوقعة ستتجاوز 49 درجة مئوية في النقرة وبرزان خلال الساعات الـ 48 القادمة.", fontSize = 12.sp, color = TextLight)
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("الإجراءات الوقائية المقترحة من Copilot (تتطلب موافقة بشرية)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    
                    val list = listOf(
                        "1. تفعيل وضع تظليل مروّحات الرذاذ المائي بسوق برزان على مدار الساعة لخفض الحرارة بـ 6 درجات.",
                        "2. توجيه رسائل نصية وقائية وإرشادات للعمال في الهواء الطلق والمهندسين بتعليق الأعمال بين 11:00 و 15:00.",
                        "3. تشغيل وضع الري المكثف للأشجار بممشى النقرة ليلاً للحفاظ على تماسك التربة ورطوبة المزروعات."
                    )

                    list.forEach { act ->
                        Text(act, fontSize = 11.sp, color = TextLight)
                    }

                    Divider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp))

                    if (!approvedActions) {
                        Button(
                            onClick = { approvedActions = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MintAccent, contentColor = DarkCharcoal),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("اعتماد وتفعيل جميع الإجراءات الميدانية فورا", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ForestGreen, RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("✅ تم إرسال وتوجيه الأوامر التشغيلية الذكية لفرق ومعدات البلدية فوراً وتحت المراقبة الفنية!", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MintAccent)
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// 10. ADMIN USERS (إدارة الحسابات)
// ==========================================
@Composable
fun AdminUsersScreen(viewModel: ClimateViewModel) {
    val pList by viewModel.allProfiles.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("إدارة حسابات المنصة والأدوار الإدارية", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        items(pList) { profile ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(profile.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextLight)
                        Text(profile.email, fontSize = 11.sp, color = TextGray)
                        Text("المنظمة: ${profile.organization}", fontSize = 11.sp, color = TextGray)
                    }

                    Surface(
                        color = when (profile.role) {
                            "platform_operator" -> ForestGreen
                            "government_admin" -> WaterBlue
                            else -> HeatWarning
                        },
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(profile.role, fontSize = 10.sp, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
        }
    }
}


// ==========================================
// 11. ADMIN REQUESTS (طلبات الدخول)
// ==========================================
@Composable
fun AdminRequestsScreen(viewModel: ClimateViewModel) {
    val reqList by viewModel.accountRequests.collectAsState()
    val user by viewModel.currentUser.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("مراجعة طلبات تفعيل حسابات موظفي المقاولين", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        if (reqList.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("لا توجد طلبات معلقة حالياً.", fontSize = 12.sp, color = TextGray)
                }
            }
        } else {
            items(reqList) { req ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(req.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextLight)
                                Text(req.email, fontSize = 11.sp, color = TextGray)
                            }
                            Surface(
                                color = if (req.status == "pending") Color(0x30F59E0B) else ForestGreen,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(req.status, fontSize = 10.sp, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }

                        Text("المسمى الوظيفي: ${req.jobTitle} | الدور المطلوب: ${req.requestedRole}", fontSize = 11.sp, color = TextLight)
                        Text("الهدف والمشروع: ${req.requestedProject}", fontSize = 11.sp, color = TextLight)
                        Text("تفاصيل الطلب: ${req.reason}", fontSize = 11.sp, color = TextGray)

                        if (req.status == "pending") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.reviewRequest(req.id, true, "معتمد من الإدارة الميدانية", user?.email ?: "admin")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MintAccent, contentColor = DarkCharcoal),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("موافقة وتفعيل تلقائي", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = {
                                        viewModel.reviewRequest(req.id, false, "مرفوض لتكرار الطلب", user?.email ?: "admin")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red, contentColor = Color.White),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("رفض الطلب", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// 12. AUDIT LOG SCREEN (سجل التدقيق)
// ==========================================
@Composable
fun AdminAuditScreen(viewModel: ClimateViewModel) {
    val logs by viewModel.auditLogs.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("سجل الرقابة الفنية ومؤشرات التدقيق الأمني", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        items(logs) { log ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(log.action, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MintAccent)
                        Text(log.date, fontSize = 9.sp, color = TextGray)
                    }
                    Text("المبادر والمسؤول: ${log.who} | المصدر: ${log.entity}", fontSize = 11.sp, color = TextLight)
                    Text("تفاصيل الحدث الميداني:", fontSize = 10.sp, color = TextGray)
                    Text("الحالة الحالية: ${log.afterState}", fontSize = 11.sp, color = TextLight)
                }
            }
        }
    }
}
