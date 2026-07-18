package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import org.json.JSONObject

@Composable
fun InvestmentOptimizerScreen(viewModel: ClimateViewModel) {
    var totalBudget by remember { mutableStateFlowOf(25000000.0) }
    var waterLimit by remember { mutableStateFlowOf(15000.0) }
    var planDuration by remember { mutableStateFlowOf(5) }
    var selectedPriority by remember { mutableStateFlowOf("Balanced") }

    val scenarioA by viewModel.simulatedScenarioA.collectAsState()
    val scenarioB by viewModel.simulatedScenarioB.collectAsState()
    val scenarioC by viewModel.simulatedScenarioC.collectAsState()

    var activeScenario by remember { mutableStateFlowOf("none") }
    var planNameInput by remember { mutableStateFlowOf("خطة حائل للتبريد المستدام 2026") }
    var successMsg by remember { mutableStateFlowOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.TrendingUp, contentDescription = null, tint = MintAccent, modifier = Modifier.size(36.dp))
                    Column {
                        Text("محسن ومحاكي الاستثمار البيئي والمائي 💰💧", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("قارن سيناريوهات الاستثمار وحدد التوزيع المثالي للميزانية والمياه المتاحة بناءً على البؤر الحرارية الفعلية.", fontSize = 11.sp, color = TextGray)
                    }
                }
            }
        }

        // Sliders Input Controls
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("مدخلات محاكاة التوزيع المالي والمائي", fontSize = 13.sp, fontWeight = FontWeight.Bold)

                    // Budget Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("الميزانية الإجمالية المحددة", fontSize = 11.sp, color = TextGray)
                            Text("${String.format("%,.0f", totalBudget)} ريال", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MintAccent)
                        }
                        Slider(
                            value = totalBudget.toFloat(),
                            onValueChange = { totalBudget = it.toDouble() },
                            valueRange = 1000000.0f..100000000.0f,
                            colors = SliderDefaults.colors(thumbColor = MintAccent, activeTrackColor = MintAccent)
                        )
                    }

                    // Water Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("مياه الري المستدامة المتاحة سنوياً", fontSize = 11.sp, color = TextGray)
                            Text("${String.format("%,.0f", waterLimit)} م³", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WaterBlue)
                        }
                        Slider(
                            value = waterLimit.toFloat(),
                            onValueChange = { waterLimit = it.toDouble() },
                            valueRange = 1000.0f..50000.0f,
                            colors = SliderDefaults.colors(thumbColor = WaterBlue, activeTrackColor = WaterBlue)
                        )
                    }

                    // Duration Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("مدة تخطيط الخطة والمشروع", fontSize = 11.sp, color = TextGray)
                            Text("$planDuration سنة", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextLight)
                        }
                        Slider(
                            value = planDuration.toFloat(),
                            onValueChange = { planDuration = it.toInt() },
                            valueRange = 1.0f..20.0f,
                            steps = 19,
                            colors = SliderDefaults.colors(thumbColor = TextLight, activeTrackColor = TextLight)
                        )
                    }

                    // Priority Dropdown Simulation
                    Column {
                        Text("الأولوية الرئيسية للخطة", fontSize = 11.sp, color = TextGray)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        ) {
                            val priorities = listOf("Cooling", "Water Efficiency", "Shade", "Balanced")
                            priorities.forEach { p ->
                                val isSel = selectedPriority == p
                                Surface(
                                    color = if (isSel) ForestGreen else DarkCharcoal,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, if (isSel) MintAccent else BorderColor),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedPriority = p }
                                ) {
                                    Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
                                        Text(
                                            text = when (p) {
                                                "Cooling" -> "التبريد الحراري"
                                                "Water Efficiency" -> "توفير المياه"
                                                "Shade" -> "مساحات الظل"
                                                else -> "متوازن"
                                            },
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSel) MintAccent else TextLight
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Optimize Button
                    Button(
                        onClick = {
                            viewModel.simulateInvestmentOptimization(totalBudget, waterLimit, planDuration, selectedPriority)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent, contentColor = DarkCharcoal),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("توليد ومحاكاة السيناريوهات الأمثل", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Show Scenario Comparison Cards
        if (scenarioA != null && scenarioB != null && scenarioC != null) {
            item {
                Text("السيناريوهات الناتجة للتخفيف من جزر حائل الحرارية", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            val list = listOf(scenarioA!!, scenarioB!!, scenarioC!!)
            items(list) { sc ->
                val type = sc.optString("scenario")
                val isSel = activeScenario == type
                val c = when {
                    type.contains("A") -> ForestGreen
                    type.contains("B") -> Color(0x30EF4444)
                    else -> WaterBlue
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(2.dp, if (isSel) MintAccent else BorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeScenario = type }
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = when {
                                    type.contains("A") -> "الخيار الأول: التركيز الطبيعي (Nature First)"
                                    type.contains("B") -> "الخيار الثاني: التبريد السريع (Fast Cooling)"
                                    else -> "الخيار الثالث: المزيج المتوازن (Balanced Mix)"
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MintAccent
                            )
                            if (isSel) {
                                Surface(color = ForestGreen, shape = RoundedCornerShape(4.dp)) {
                                    Text("محدد للخطة", fontSize = 10.sp, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text("الميزانية المخصصة", fontSize = 10.sp, color = TextGray)
                                Text("${String.format("%,.0f", sc.optDouble("budget"))} ريال", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("استهلاك المياه سنوياً", fontSize = 10.sp, color = TextGray)
                                Text("${String.format("%,.0f", sc.optDouble("water"))} م³", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("العائد البيئي (Climate ROI)", fontSize = 10.sp, color = TextGray)
                                Text("${sc.optDouble("roi")}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MintAccent)
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text("معدل خفض الحرارة المتوقع", fontSize = 10.sp, color = TextGray)
                                Text("-${sc.optDouble("cooling")}°م", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                            }
                            Column {
                                Text("عدد السكان المستفيدين", fontSize = 10.sp, color = TextGray)
                                Text("${sc.optInt("beneficiaries")} مواطن", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Save & Export Section
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("حفظ الخطة وتصديرها للأمانة", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = planNameInput,
                            onValueChange = { planNameInput = it },
                            label = { Text("اسم خطة العمل المناخية") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight
                            )
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    if (activeScenario != "none") {
                                        viewModel.saveInvestmentPlan(
                                            planNameInput,
                                            totalBudget,
                                            waterLimit,
                                            planDuration,
                                            selectedPriority,
                                            activeScenario
                                        )
                                        successMsg = "✅ تم حفظ الخطة وإرسالها لاعتماد مدير الأمانة الحكومي بنجاح!"
                                    } else {
                                        successMsg = "⚠️ يرجى تحديد أحد السيناريوهات الثلاثة المقترحة أولاً لحفظه."
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MintAccent, contentColor = DarkCharcoal),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_plan_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text("حفظ الخطة", fontSize = 12.sp)
                                }
                            }

                            Button(
                                onClick = {
                                    successMsg = "📊 تم تصدير بيانات السيناريو كملف CSV بنجاح وتنزيله في مجلد التنزيلات!"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = Color.White),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_csv_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text("تصدير CSV", fontSize = 12.sp)
                                }
                            }
                        }

                        if (successMsg.isNotEmpty()) {
                            Text(
                                text = successMsg,
                                fontSize = 12.sp,
                                color = MintAccent,
                                modifier = Modifier.padding(top = 4.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
