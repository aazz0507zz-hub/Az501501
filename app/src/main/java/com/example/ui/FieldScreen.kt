package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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

@Composable
fun FieldScreen(viewModel: ClimateViewModel) {
    val pList by viewModel.projects.collectAsState()
    val user by viewModel.currentUser.collectAsState()

    var selectedProjectId by remember { mutableStateFlowOf("") }
    var photoBefore by remember { mutableStateFlowOf("") }
    var photoAfter by remember { mutableStateFlowOf("") }
    var gpsCoords by remember { mutableStateFlowOf("27.5215, 41.6812") }
    var treePlantedCount by remember { mutableStateFlowOf("25") }
    var waterUsageSpent by remember { mutableStateFlowOf("150") }
    var progressPercentInput by remember { mutableStateFlowOf("75") }
    var notesInput by remember { mutableStateFlowOf("") }
    var isDraftMode by remember { mutableStateFlowOf(false) }

    var alertMessage by remember { mutableStateFlowOf("") }

    // Account request form states
    var reqName by remember { mutableStateFlowOf("") }
    var reqEmail by remember { mutableStateFlowOf("") }
    var reqPhone by remember { mutableStateFlowOf("") }
    var reqId by remember { mutableStateFlowOf("") }
    var reqJob by remember { mutableStateFlowOf("مهندس ري ومتابعة") }
    var reqRole by remember { mutableStateFlowOf("contractor_engineer") }
    var reqProject by remember { mutableStateFlowOf("واحة التبريد المستدام") }

    if (pList.isNotEmpty() && selectedProjectId.isEmpty()) {
        selectedProjectId = pList.first().id
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Field Welcome Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ForestGreen)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Map, contentDescription = null, tint = MintAccent, modifier = Modifier.size(36.dp))
                    Column {
                        Text("الوضع الميداني للمقاول والمهندسين 👷‍♂️🌲", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("ارفع تقارير الغرس الميداني، صور المبادرات، ونقاط الإثبات الجغرافي GPS فوراً وبكل سهولة.", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }
        }

        // Main Reporting Form
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("رفع تقرير إثبات إنجاز ميداني مباشر", fontSize = 13.sp, fontWeight = FontWeight.Bold)

                    // Project Select
                    Column {
                        Text("المشروع الميداني المستهدف", fontSize = 11.sp, color = TextGray)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                                .background(DarkCharcoal)
                                .clickable { /* Dropdown simulation */ }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val activeProj = pList.find { it.id == selectedProjectId }
                            Text(
                                text = activeProj?.name ?: "اختر مشروعاً...",
                                fontSize = 12.sp,
                                color = TextLight
                            )
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = MintAccent)
                        }
                    }

                    // Before / After Photos simulated inputs
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("صورة قبل البدء (Before)", fontSize = 11.sp, color = TextGray)
                            Surface(
                                color = DarkCharcoal,
                                border = BorderStroke(1.dp, BorderColor),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                                    .clickable { photoBefore = "content://media/external/images/before_948.jpg" }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (photoBefore.isEmpty()) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = TextGray)
                                            Text("انقر للرفع", fontSize = 9.sp, color = TextGray)
                                        }
                                    } else {
                                        Text("📸 مرفق قبل البدء", fontSize = 10.sp, color = MintAccent, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text("صورة بعد الإنجاز (After)", fontSize = 11.sp, color = TextGray)
                            Surface(
                                color = DarkCharcoal,
                                border = BorderStroke(1.dp, BorderColor),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                                    .clickable { photoAfter = "content://media/external/images/after_948.jpg" }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (photoAfter.isEmpty()) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = TextGray)
                                            Text("انقر للرفع", fontSize = 9.sp, color = TextGray)
                                        }
                                    } else {
                                        Text("📸 مرفق بعد الإنجاز", fontSize = 10.sp, color = MintAccent, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // GPS Automatic Lock Coordinates
                    Column {
                        Text("إحداثيات إثبات الموقع الجغرافي (GPS)", fontSize = 11.sp, color = TextGray)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = gpsCoords,
                                onValueChange = { gpsCoords = it },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                            )
                            Button(
                                onClick = { gpsCoords = "27.52${(100..999).random()}, 41.68${(100..999).random()}" },
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("تحديث GPS", fontSize = 10.sp, color = Color.White)
                            }
                        }
                    }

                    // Numbers inputs
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = treePlantedCount,
                            onValueChange = { treePlantedCount = it },
                            label = { Text("الأشجار المغروسة") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                        )
                        OutlinedTextField(
                            value = waterUsageSpent,
                            onValueChange = { waterUsageSpent = it },
                            label = { Text("المياه المستهلكة (م³)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                        )
                        OutlinedTextField(
                            value = progressPercentInput,
                            onValueChange = { progressPercentInput = it },
                            label = { Text("الإنجاز المستهدف %") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                        )
                    }

                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("ملاحظات المشرف الميداني") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                    )

                    // Draft Mode Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("حفظ التقرير كمسودة للرفع لاحقاً (خارج التغطية)", fontSize = 11.sp, color = TextGray)
                        Switch(
                            checked = isDraftMode,
                            onCheckedChange = { isDraftMode = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = MintAccent, checkedTrackColor = ForestGreen)
                        )
                    }

                    // Submit & Sync
                    Button(
                        onClick = {
                            if (selectedProjectId.isNotEmpty()) {
                                viewModel.submitFieldReport(
                                    projectId = selectedProjectId,
                                    photoBefore = photoBefore,
                                    photoAfter = photoAfter,
                                    gps = gpsCoords,
                                    treeCount = treePlantedCount.toIntOrNull() ?: 10,
                                    waterUsed = waterUsageSpent.toDoubleOrNull() ?: 50.0,
                                    progress = progressPercentInput.toIntOrNull() ?: 70,
                                    notes = notesInput,
                                    isDraft = isDraftMode
                                ) { msg ->
                                    alertMessage = msg
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_field_report_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent, contentColor = DarkCharcoal),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(if (isDraftMode) "حفظ كمسودة" else "رفع التقرير ومزامنة البيانات", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    if (alertMessage.isNotEmpty()) {
                        Text(
                            text = alertMessage,
                            fontSize = 12.sp,
                            color = MintAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        // Contractor Employee Request Form (طلب حساب جديد لموظف المقاول)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("طلب فتح حساب جديد لموظف أو مهندس (ميداني)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("يتم إرسال الطلب لمراجعة مشغل المنصة أو مدير الأمانة للموافقة والتفعيل المباشر.", fontSize = 11.sp, color = TextGray)

                    OutlinedTextField(
                        value = reqName,
                        onValueChange = { reqName = it },
                        label = { Text("اسم الموظف الثنائي") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                    )

                    OutlinedTextField(
                        value = reqEmail,
                        onValueChange = { reqEmail = it },
                        label = { Text("البريد الإلكتروني المهني") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                    )

                    OutlinedTextField(
                        value = reqPhone,
                        onValueChange = { reqPhone = it },
                        label = { Text("رقم الجوال") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                    )

                    Button(
                        onClick = {
                            if (reqName.isNotEmpty() && reqEmail.isNotEmpty()) {
                                viewModel.submitAccountRequest(
                                    name = reqName,
                                    email = reqEmail,
                                    phone = reqPhone,
                                    idNum = "109000${(1000..9999).random()}",
                                    job = reqJob,
                                    role = reqRole,
                                    project = reqProject,
                                    duration = "12 شهر"
                                ) {
                                    reqName = ""
                                    reqEmail = ""
                                    reqPhone = ""
                                    alertMessage = "✅ تم تقديم طلب فتح الحساب بنجاح لجدول رقابة الأمانة!"
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_employee_req_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("تقديم طلب فتح الحساب للمراجعة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
