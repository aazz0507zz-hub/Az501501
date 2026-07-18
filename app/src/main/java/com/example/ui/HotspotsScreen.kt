package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import org.json.JSONArray

@Composable
fun HotspotsScreen(
    viewModel: ClimateViewModel,
    onNavigate: (Screen) -> Unit,
    selectedHotspotId: String?,
    onSelectHotspot: (String?) -> Unit
) {
    val hList by viewModel.hotspots.collectAsState()
    var searchDistrict by remember { mutableStateFlowOf("") }
    var filterStatus by remember { mutableStateFlowOf("all") }

    if (selectedHotspotId != null) {
        val hotspot = hList.find { it.id == selectedHotspotId }
        if (hotspot != null) {
            HotspotDetailView(hotspot = hotspot) {
                onSelectHotspot(null)
            }
        } else {
            onSelectHotspot(null)
        }
        return
    }

    val filteredList = hList.filter {
        (searchDistrict.isEmpty() || it.district.contains(searchDistrict) || it.name.contains(searchDistrict)) &&
        (filterStatus == "all" || it.status == filterStatus)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("قائمة البؤر الحرارية والتحليل والمتابعة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        // Search and Filters Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchDistrict,
                    onValueChange = { searchDistrict = it },
                    placeholder = { Text("ابحث باسم الحي أو البؤرة...", fontSize = 12.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hotspot_search_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight
                    )
                )

                // Filter Buttons
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val states = listOf("all", "critical", "monitoring")
                    states.forEach { s ->
                        val isSel = filterStatus == s
                        Surface(
                            color = if (isSel) ForestGreen else CardBackground,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (isSel) MintAccent else BorderColor),
                            modifier = Modifier.clickable { filterStatus = s }
                        ) {
                            Text(
                                text = when (s) {
                                    "all" -> "الكل"
                                    "critical" -> "حرجة"
                                    else -> "تحت المراقبة"
                                },
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                color = if (isSel) MintAccent else TextLight
                            )
                        }
                    }
                }
            }
        }

        // List View
        if (filteredList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("لا توجد بؤر حرارية تطابق شروط البحث.", fontSize = 12.sp, color = TextGray)
                }
            }
        } else {
            items(filteredList) { hotspot ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectHotspot(hotspot.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(hotspot.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextLight)
                            Row(
                                modifier = Modifier.padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("الحي: ${hotspot.district}", fontSize = 11.sp, color = TextGray)
                                Surface(
                                    color = if (hotspot.status == "critical") Color(0x30EF4444) else Color(0x30F59E0B),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = if (hotspot.status == "critical") "حرجة" else "مراقبة",
                                        fontSize = 9.sp,
                                        color = if (hotspot.status == "critical") Color.Red else HeatWarning,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("HPI 2.0", fontSize = 10.sp, color = TextGray)
                                Text("${hotspot.hpi}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (hotspot.status == "critical") HeatCritical else HeatWarning)
                            }
                            Icon(Icons.Default.ArrowBackIos, contentDescription = null, tint = TextGray, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HotspotDetailView(hotspot: Hotspot, onBack: () -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Back Row
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.clickable { onBack() }
            ) {
                Icon(Icons.Default.ArrowForward, contentDescription = "عودة", tint = MintAccent)
                Text("العودة لقائمة البؤر الحرارية", fontSize = 13.sp, color = MintAccent, fontWeight = FontWeight.Bold)
            }
        }

        // Primary Analytics Header Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(hotspot.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextLight)
                    Text("الموقع: حي ${hotspot.district}، حائل", fontSize = 12.sp, color = TextGray, modifier = Modifier.padding(top = 4.dp))
                    
                    Divider(color = BorderColor, modifier = Modifier.padding(vertical = 12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("مؤشر شدة البؤرة (HPI 2.0)", fontSize = 10.sp, color = TextGray)
                            Text("${hotspot.hpi}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = HeatCritical)
                        }
                        Column {
                            Text("مؤشر هشاشة السكان (HVI)", fontSize = 10.sp, color = TextGray)
                            Text("${hotspot.hvi}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = HeatWarning)
                        }
                        Column {
                            Text("ثقة البيانات الجوية", fontSize = 10.sp, color = TextGray)
                            Text("${(hotspot.confidence * 100).toInt()}%", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MintAccent)
                        }
                    }
                }
            }
        }

        // Affected Population & Vulnerable Infrastructure
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("الفئات السكانية والمقاصد الأكثر تأثراً بالبؤرة", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    
                    val items = listOf(
                        Triple("عدد المدارس المعرضة للخطر", "${hotspot.schoolsCount} مدارس", Icons.Default.School),
                        Triple("المساجد المتأثرة", "${hotspot.mosquesCount} مساجد", Icons.Default.Cloud),
                        Triple("العمال والمهندسين في الهواء الطلق", "${hotspot.outdoorWorkersCount} عامل", Icons.Default.Person),
                        Triple("المستشفيات والعيادات الطبية", "${hotspot.hospitalsCount} مرافق", Icons.Default.LocalHospital),
                        Triple("فئات كبار السن والأطفال بالمنطقة", "${hotspot.elderlyCount + hotspot.childrenCount} فرد", Icons.Default.AccessibilityNew)
                    )

                    items.forEach { (title, valStr, icon) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(icon, contentDescription = null, tint = MintAccent, modifier = Modifier.size(18.dp))
                                Text(title, fontSize = 12.sp, color = TextLight)
                            }
                            Text(valStr, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MintAccent)
                        }
                    }
                }
            }
        }

        // Root Cause Analysis (تحليل الأسباب الجذرية)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("تحليل مسببات تركز الجزر الحرارية بالمنطقة", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Divider(color = BorderColor, modifier = Modifier.padding(vertical = 10.dp))
                    
                    val array = JSONArray(hotspot.rootCausesJson)
                    for (i in 0 until array.length()) {
                        Row(
                            modifier = Modifier.padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("📍", fontSize = 12.sp)
                            Text(array.getString(i), fontSize = 12.sp, color = TextLight)
                        }
                    }
                }
            }
        }
    }
}
