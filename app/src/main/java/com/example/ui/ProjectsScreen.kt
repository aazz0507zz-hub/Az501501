package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import org.json.JSONObject

@Composable
fun ProjectsScreen(
    viewModel: ClimateViewModel,
    onNavigate: (Screen) -> Unit,
    selectedProjectId: String?,
    onSelectProject: (String?) -> Unit
) {
    val pList by viewModel.projects.collectAsState()
    val user by viewModel.currentUser.collectAsState()

    var showCreateForm by remember { mutableStateFlowOf(false) }

    // Project form states
    var nameInput by remember { mutableStateFlowOf("") }
    var codeInput by remember { mutableStateFlowOf("") }
    var descInput by remember { mutableStateFlowOf("") }
    var districtInput by remember { mutableStateFlowOf("النقرة") }
    var budgetInput by remember { mutableStateFlowOf("1500000") }
    var waterInput by remember { mutableStateFlowOf("5000") }
    var contractorInput by remember { mutableStateFlowOf("شركة مقاولات حائل الخضراء") }
    var managerInput by remember { mutableStateFlowOf("م. خالد الشمري") }

    if (selectedProjectId != null) {
        val project = pList.find { it.id == selectedProjectId }
        if (project != null) {
            ProjectDetailView(project = project, viewModel = viewModel) {
                onSelectProject(null)
            }
        } else {
            onSelectProject(null)
        }
        return
    }

    if (showCreateForm) {
        // Project Creation Form (Platform Operator or Gov Admin only)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.clickable { showCreateForm = false },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = MintAccent)
                    Text("العودة للمشاريع", fontSize = 13.sp, color = MintAccent, fontWeight = FontWeight.Bold)
                }
            }

            item {
                Text("إدراج مشروع حماية ومكافحة جزر حرارية جديد", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("اسم المشروع") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("proj_name_input"),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                        )

                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = { codeInput = it },
                            label = { Text("رمز المشروع الفني (مثال: PRJ-HAIL-2026-X)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                        )

                        OutlinedTextField(
                            value = descInput,
                            onValueChange = { descInput = it },
                            label = { Text("الوصف الميداني ومبادرته") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                        )

                        OutlinedTextField(
                            value = budgetInput,
                            onValueChange = { budgetInput = it },
                            label = { Text("الميزانية المخصصة (ريال)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                        )

                        OutlinedTextField(
                            value = waterInput,
                            onValueChange = { waterInput = it },
                            label = { Text("تخصيص المياه المستدامة سنوياً (م³)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                        )

                        OutlinedTextField(
                            value = contractorInput,
                            onValueChange = { contractorInput = it },
                            label = { Text("الشركة المقاولة المنفذة") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                        )

                        Button(
                            onClick = {
                                if (nameInput.isNotEmpty()) {
                                    viewModel.createProject(
                                        name = nameInput,
                                        code = codeInput,
                                        description = descInput,
                                        district = districtInput,
                                        gpsBoundary = "27.5211, 41.6811",
                                        hotspotId = "hotspot_1",
                                        interventionType = "Nature-First",
                                        budget = budgetInput.toDoubleOrNull() ?: 1000000.0,
                                        waterAllocation = waterInput.toDoubleOrNull() ?: 5000.0,
                                        startDate = "2026-08-01",
                                        endDate = "2027-02-28",
                                        ownerOrg = "أمانة منطقة حائل",
                                        contractorId = "user_contractor_1", // Default demo contractor
                                        contractorName = contractorInput,
                                        projectManager = managerInput,
                                        controlZone = "حي النقرة الشمالي"
                                    )
                                    showCreateForm = false
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_project_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = MintAccent, contentColor = DarkCharcoal),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("اعتماد وإدراج المشروع فورا", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Main Row (Title + Create Button for Operators)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("المشاريع والمبادرات النشطة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                if (user?.role == "platform_operator" || user?.role == "government_admin") {
                    Button(
                        onClick = { showCreateForm = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent, contentColor = DarkCharcoal),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("create_project_trigger")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("مشروع جديد", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Project List
        if (pList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("لا توجد مشاريع مسندة إليك حالياً.", fontSize = 12.sp, color = TextGray)
                }
            }
        } else {
            items(pList) { p ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectProject(p.id) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(p.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextLight)
                                Text("كود: ${p.code}", fontSize = 10.sp, color = TextGray)
                            }
                            Surface(
                                color = when (p.status) {
                                    "Execution" -> ForestGreen
                                    "Field Verification" -> WaterBlue
                                    else -> Gray700
                                },
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = p.status,
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Divider(color = BorderColor, modifier = Modifier.padding(vertical = 12.dp))

                        // Responsive details Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("الميزانية", fontSize = 9.sp, color = TextGray)
                                Text("${String.format("%,.0f", p.budget)} ريال", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("مياه الري سنوياً", fontSize = 9.sp, color = TextGray)
                                Text("${String.format("%,.0f", p.waterAllocation)} م³", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("المقاول المنفذ", fontSize = 9.sp, color = TextGray)
                                Text(p.contractorName, fontSize = 11.sp, color = MintAccent, maxLines = 1)
                            }
                        }

                        // Progress Indicator
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("نسبة الإنجاز الفعلي للمبادرة", fontSize = 10.sp, color = TextGray)
                                Text("${p.progressPercent}%", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MintAccent)
                            }
                            LinearProgressIndicator(
                                progress = p.progressPercent / 100f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                color = MintAccent,
                                trackColor = BorderColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProjectDetailView(project: Project, viewModel: ClimateViewModel, onBack: () -> Unit) {
    var selectedTab by remember { mutableStateFlowOf("Overview") }
    val user by viewModel.currentUser.collectAsState()
    var commentInput by remember { mutableStateFlowOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Back Button
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.clickable { onBack() }
            ) {
                Icon(Icons.Default.ArrowForward, contentDescription = "عودة", tint = MintAccent)
                Text("العودة لقائمة المشاريع والمبادرات", fontSize = 13.sp, color = MintAccent, fontWeight = FontWeight.Bold)
            }
        }

        // Project Header Detail
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(project.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextLight)
                    Text(project.description, fontSize = 12.sp, color = TextGray, modifier = Modifier.padding(top = 4.dp))
                    
                    Divider(color = BorderColor, modifier = Modifier.padding(vertical = 12.dp))

                    // Dynamic Kanban status transition controller (Visible to Gov/Operator)
                    if (user?.role == "platform_operator" || user?.role == "government_admin") {
                        Text("مسار العمليات وحالة المشروع الحالية:", fontSize = 11.sp, color = TextGray)
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                        ) {
                            val workflows = listOf("Detected", "AI Analysis", "Technical Review", "Approved", "Execution", "Field Verification", "Completed")
                            items(workflows) { state ->
                                val isCurrent = project.status == state
                                Button(
                                    onClick = { viewModel.updateProjectStatus(project.id, state) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isCurrent) MintAccent else Gray800,
                                        contentColor = if (isCurrent) DarkCharcoal else TextLight
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.testTag("status_btn_$state")
                                ) {
                                    Text(state, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tabs Menu Selector
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val tabs = listOf("Overview", "Tasks", "Comments", "Approvals", "Budgets")
                items(tabs) { tab ->
                    val isSel = selectedTab == tab
                    Surface(
                        color = if (isSel) ForestGreen else CardBackground,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (isSel) MintAccent else BorderColor),
                        modifier = Modifier.clickable { selectedTab = tab }
                    ) {
                        Text(
                            text = when (tab) {
                                "Overview" -> "نظرة عامة"
                                "Tasks" -> "المهام الميدانية"
                                "Comments" -> "التعليقات"
                                "Approvals" -> "الاعتمادات"
                                "Budgets" -> "الميزانية الموزعة"
                                else -> tab
                            },
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            color = if (isSel) MintAccent else TextLight
                        )
                    }
                }
            }
        }

        // Dynamic Tab Content Loader
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    when (selectedTab) {
                        "Overview" -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("تفاصيل المبادرة العامة والبيئية", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("الحي والمربع: حي ${project.district}", fontSize = 12.sp, color = TextLight)
                                Text("نوع التدخل الموصى به: ${project.interventionType}", fontSize = 12.sp, color = TextLight)
                                Text("مدير المشروع بالأمانة: ${project.projectManager}", fontSize = 12.sp, color = TextLight)
                                Text("المقاول المنفذ للموقع: ${project.contractorName}", fontSize = 12.sp, color = MintAccent)
                                Text("منطقة التحكم المعيارية (Control Zone): ${project.controlZone}", fontSize = 12.sp, color = TextLight)
                            }
                        }
                        "Tasks" -> {
                            val array = JSONArray(project.tasksJson)
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("المهام الميدانية وخطة التنفيذ", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                if (array.length() == 0) {
                                    Text("لا توجد مهام مدرجة بعد.", fontSize = 12.sp, color = TextGray)
                                } else {
                                    for (i in 0 until array.length()) {
                                        val obj = array.getJSONObject(i)
                                        val task = obj.getString("task")
                                        val status = obj.getString("status")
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
                                                Icon(
                                                    imageVector = if (status == "completed") Icons.Default.CheckCircle else Icons.Default.Circle,
                                                    contentDescription = null,
                                                    tint = if (status == "completed") MintAccent else TextGray
                                                )
                                                Text(task, fontSize = 12.sp, color = TextLight)
                                            }
                                            Text(
                                                text = if (status == "completed") "مكتملة" else "قيد العمل",
                                                fontSize = 11.sp,
                                                color = if (status == "completed") MintAccent else HeatWarning
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        "Comments" -> {
                            val array = JSONArray(project.commentsJson)
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("النقاش والتعليقات الميدانية", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                
                                for (i in 0 until array.length()) {
                                    val obj = array.getJSONObject(i)
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(DarkCharcoal, RoundedCornerShape(8.dp))
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(obj.getString("user"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MintAccent)
                                            Text(obj.getString("time"), fontSize = 9.sp, color = TextGray)
                                        }
                                        Text(obj.getString("comment"), fontSize = 12.sp, color = TextLight, modifier = Modifier.padding(top = 4.dp))
                                    }
                                }

                                // Add Comment Form
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = commentInput,
                                        onValueChange = { commentInput = it },
                                        placeholder = { Text("أدخل تعليقاً ميدانياً...", fontSize = 11.sp) },
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextLight, unfocusedTextColor = TextLight)
                                    )
                                    Button(
                                        onClick = {
                                            if (commentInput.isNotEmpty()) {
                                                viewModel.addProjectComment(project.id, user?.name ?: "system", commentInput)
                                                commentInput = ""
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("إرسال", fontSize = 11.sp, color = DarkCharcoal, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        "Approvals" -> {
                            val array = JSONArray(project.approvalsJson)
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("سجل الموافقات والاعتمادات الإدارية", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                if (array.length() == 0) {
                                    Text("لا توجد اعتمادات مسجلة للطلب بعد.", fontSize = 12.sp, color = TextGray)
                                } else {
                                    for (i in 0 until array.length()) {
                                        val obj = array.getJSONObject(i)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(obj.getString("step"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text("معتمد من قبل: ${obj.getString("approvedBy")}", fontSize = 10.sp, color = TextGray)
                                            }
                                            Text(obj.getString("date"), fontSize = 11.sp, color = MintAccent)
                                        }
                                    }
                                }
                            }
                        }
                        "Budgets" -> {
                            val array = JSONArray(project.budgetItemsJson)
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("توزيع واعتمادات البنود المالية", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                if (array.length() == 0) {
                                    Text("لا توجد بنود ميزانية مفصلة بعد.", fontSize = 12.sp, color = TextGray)
                                } else {
                                    for (i in 0 until array.length()) {
                                        val obj = array.getJSONObject(i)
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                                                .padding(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(obj.getString("item"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text("التخصيص: ${String.format("%,.0f", obj.getDouble("allocated"))} ريال", fontSize = 11.sp, color = MintAccent)
                                            }
                                            Text("المنصرف الفعلي: ${String.format("%,.0f", obj.getDouble("spent"))} ريال", fontSize = 10.sp, color = TextGray, modifier = Modifier.padding(top = 2.dp))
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
}
