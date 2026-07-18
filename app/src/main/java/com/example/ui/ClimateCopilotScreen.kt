package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SmartToy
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClimateCopilotScreen(viewModel: ClimateViewModel) {
    val messages by viewModel.copilotMessages.collectAsState()
    val isLoading by viewModel.isAiLoading.collectAsState()
    var messageText by remember { mutableStateFlowOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // AI Header Notice
        Card(
            colors = CardDefaults.cardColors(containerColor = ForestGreen),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.SmartToy, contentDescription = null, tint = MintAccent, modifier = Modifier.size(36.dp))
                Column {
                    Text("مساعد حائل المناخي الذكي 🌴", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("اطرح أي استفسار مناخي وسيجيبك المساعد استناداً لمعلومات الحساسات الحقيقية والمشاريع.", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                }
            }
        }

        // Conversational Message Stream
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                .background(CardBackground)
                .padding(12.dp)
        ) {
            if (messages.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🤖 أهلاً بك! أنا مساعد حائل المناخي.", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextLight)
                    Text("يمكنك سؤالي عن البؤر الأكثر حرجاً، مواقع زراعة الأشجار، أو استهلاك شبكات الري.", fontSize = 11.sp, color = TextGray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages) { msg ->
                        val sender = msg.optString("sender")
                        val text = msg.optString("text")
                        val isUser = sender == "user"

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isUser) ForestGreen else DarkCharcoal
                                ),
                                shape = RoundedCornerShape(
                                    topStart = 12.dp,
                                    topEnd = 12.dp,
                                    bottomStart = if (isUser) 12.dp else 0.dp,
                                    bottomEnd = if (isUser) 0.dp else 12.dp
                                ),
                                border = if (isUser) null else BorderStroke(1.dp, BorderColor),
                                modifier = Modifier.widthIn(max = 280.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(text = text, fontSize = 13.sp, color = if (isUser) Color.White else TextLight)
                                    
                                    // Display structured metadata for AI messages
                                    if (!isUser) {
                                        val confidence = msg.optString("confidence")
                                        val sources = msg.optString("sources")
                                        val actions = msg.optString("actions")
                                        val approval = msg.optBoolean("approval")

                                        if (confidence.isNotEmpty()) {
                                            Divider(color = BorderColor, modifier = Modifier.padding(vertical = 8.dp))
                                            Text("🎯 دقة البيانات: $confidence", fontSize = 10.sp, color = MintAccent, fontWeight = FontWeight.Bold)
                                        }
                                        if (sources.isNotEmpty()) {
                                            Text("🗄️ المصدر: $sources", fontSize = 10.sp, color = TextGray)
                                        }
                                        if (actions.isNotEmpty()) {
                                            Text("💡 الإجراء: $actions", fontSize = 10.sp, color = MintAccent)
                                        }
                                        if (approval) {
                                            Surface(
                                                color = Color(0x30EF4444),
                                                shape = RoundedCornerShape(4.dp),
                                                modifier = Modifier.padding(top = 4.dp)
                                            ) {
                                                Text("⚠️ يتطلب مراجعة بشرية معتمدة", fontSize = 8.sp, color = Color.Red, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x80111413)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MintAccent)
                }
            }
        }

        // Text Input Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = messageText,
                onValueChange = { messageText = it },
                placeholder = { Text("اطرح سؤالاً على المساعد المناخي...", fontSize = 12.sp) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MintAccent,
                    unfocusedBorderColor = BorderColor,
                    focusedTextColor = TextLight,
                    unfocusedTextColor = TextLight
                )
            )
            IconButton(
                onClick = {
                    if (messageText.isNotEmpty()) {
                        viewModel.askClimateCopilot(messageText)
                        messageText = ""
                    }
                },
                modifier = Modifier
                    .background(MintAccent, RoundedCornerShape(8.dp))
                    .testTag("chat_send_button")
            ) {
                Icon(Icons.Default.Send, contentDescription = "إرسال", tint = DarkCharcoal)
            }
        }
    }
}
