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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    viewModel: ClimateViewModel,
    onNavigate: (Screen) -> Unit
) {
    val hList by viewModel.hotspots.collectAsState()
    val pList by viewModel.projects.collectAsState()
    val sList by viewModel.sensors.collectAsState()
    val rList by viewModel.recentReadings.collectAsState()
    val user by viewModel.currentUser.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcoming card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ForestGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مرحباً بك في مركز القيادة والتحكم مناخياً لمدينة حائل 👋",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "مراقبة البؤر الحرارية النشطة وتكامل محاكاة الاستثمار والتشجير لضمان مستقبل مستدام.",
                            fontSize = 12.sp,
                            color = MintAccent,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Button(
                        onClick = { onNavigate(Screen.Copilot) },
                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent, contentColor = DarkCharcoal),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("اسأل الذكاء الاصطناعي", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Summary KPI Widgets (Responsive Row / Column Grid)
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                KpiCard(
                    title = "البؤر الحرارية",
                    value = "${hList.size}",
                    sub = "${hList.count { it.status == "critical" }} حرجة للغاية",
                    icon = Icons.Default.Whatshot,
                    color = HeatCritical,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = "المشاريع النشطة",
                    value = "${pList.size}",
                    sub = "نسبة إنجاز: ${if (pList.isEmpty()) 0 else pList.map { it.progressPercent }.average().toInt()}%",
                    icon = Icons.Default.Assignment,
                    color = WaterBlue,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = "الحساسات المتصلة",
                    value = "${sList.count { it.status == "online" }}/${sList.size}",
                    sub = "الدقة: 94.2%",
                    icon = Icons.Default.Sensors,
                    color = MintAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Recent Environmental Readings and Weather Panel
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.DeviceThermostat, contentDescription = null, tint = MintAccent)
                            Text("الرصد البيئي الفوري لمدينة حائل", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("تحديث مباشر", fontSize = 11.sp, color = MintAccent)
                    }
                    Divider(color = BorderColor, modifier = Modifier.padding(vertical = 12.dp))
                    
                    if (sList.isEmpty()) {
                        Text("لا يوجد حساسات مفعّلة حالياً.", fontSize = 12.sp, color = TextGray)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            sList.forEach { sensor ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                                        .background(Color(0x05FFFFFF))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(sensor.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text(sensor.locationName, fontSize = 10.sp, color = TextGray)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("${sensor.lastReadingTemp}°م", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = HeatCritical)
                                            Text("رطوبة: ${sensor.lastReadingHumidity}%", fontSize = 10.sp, color = TextGray)
                                        }
                                        if (sensor.isDualPurpose) {
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("امتلاء: ${sensor.lastReadingFillLevel}%", fontSize = 11.sp, color = WaterBlue)
                                                Text("حاوية ذكية", fontSize = 9.sp, color = MintAccent)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Critical Hotspots Alert
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("البؤر الحرارية الأكثر حرجاً", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                hList.filter { it.status == "critical" }.forEach { h ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0x10EF4444)),
                        border = BorderStroke(1.dp, HeatCritical.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate(Screen.HotspotDetail) }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(h.name, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Surface(color = HeatCritical, shape = RoundedCornerShape(4.dp)) {
                                        Text("حرجة للغاية", fontSize = 8.sp, color = Color.White, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                    }
                                }
                                Text("الحي: ${h.district} | نسبة النقص الشجري: ${h.greenDeficitPercent}%", fontSize = 11.sp, color = TextGray, modifier = Modifier.padding(top = 4.dp))
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("HPI 2.0", fontSize = 10.sp, color = TextGray)
                                    Text("${h.hpi}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = HeatCritical)
                                }
                                Icon(Icons.Default.ArrowBackIos, contentDescription = null, tint = TextGray, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    sub: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, BorderColor),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 11.sp, color = TextGray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextLight, modifier = Modifier.padding(top = 4.dp))
            Text(sub, fontSize = 10.sp, color = color, modifier = Modifier.padding(top = 2.dp))
        }
    }
}
