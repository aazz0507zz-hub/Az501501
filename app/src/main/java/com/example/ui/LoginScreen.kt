package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun LoginScreen(viewModel: ClimateViewModel) {
    var emailInput by remember { mutableStateFlowOf("") }
    var passwordInput by remember { mutableStateFlowOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkCharcoal, Color(0xFF0F1E16))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header Logo / Mascot
            Surface(
                color = ForestGreen,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "🌴",
                        fontSize = 32.sp
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "مساعد حائل المناخي الذكي",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextLight,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Hail Climate Copilot",
                    fontSize = 14.sp,
                    color = MintAccent,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "منصة اتخاذ القرار ودعم مبادرات الاستدامة والتشجير",
                    fontSize = 11.sp,
                    color = TextGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Input Fields
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    label = { Text("البريد الإلكتروني") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = MintAccent) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MintAccent,
                        unfocusedBorderColor = BorderColor,
                        focusedLabelColor = MintAccent,
                        unfocusedLabelColor = TextGray,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight
                    )
                )

                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = { Text("كلمة المرور") },
                    visualTransformation = PasswordVisualTransformation(),
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MintAccent) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MintAccent,
                        unfocusedBorderColor = BorderColor,
                        focusedLabelColor = MintAccent,
                        unfocusedLabelColor = TextGray,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight
                    )
                )
            }

            // Login Button
            Button(
                onClick = {
                    if (emailInput.isNotEmpty()) {
                        viewModel.login(emailInput)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("login_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MintAccent, contentColor = DarkCharcoal),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("تسجيل الدخول الآمن", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            // Warning Notice
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0x15EF4444)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "🔒 بيئة تجريبية آمنة (Demo Environment)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = HeatCritical
                    )
                    Text(
                        text = "Demo Account – Change Password Before Production",
                        fontSize = 9.sp,
                        color = TextGray,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Quick Login Accounts
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "اختر حساباً تجريبياً للدخول السريع:",
                    fontSize = 11.sp,
                    color = TextGray
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DemoAccountChip(
                        email = "A1@a.com",
                        label = "الشركة المشغلة",
                        modifier = Modifier.weight(1f)
                    ) {
                        emailInput = "A1@a.com"
                        passwordInput = "Aa12345"
                        viewModel.login("A1@a.com")
                    }
                    DemoAccountChip(
                        email = "A2@a.com",
                        label = "مدير الأمانة",
                        modifier = Modifier.weight(1f)
                    ) {
                        emailInput = "A2@a.com"
                        passwordInput = "Aa12345"
                        viewModel.login("A2@a.com")
                    }
                    DemoAccountChip(
                        email = "a3@a.com",
                        label = "المقاول المنفذ",
                        modifier = Modifier.weight(1f)
                    ) {
                        emailInput = "a3@a.com"
                        passwordInput = "Aa12345"
                        viewModel.login("a3@a.com")
                    }
                }
            }
        }
    }
}

@Composable
fun DemoAccountChip(
    email: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = CardBackground,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, BorderColor),
        modifier = modifier
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MintAccent)
            Text(email, fontSize = 9.sp, color = TextGray)
        }
    }
}

// Helpers to make sure we don't have import conflicts
fun <T> mutableStateFlowOf(value: T) = mutableStateOf(value)
