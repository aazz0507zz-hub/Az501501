package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayoutFrame(
    viewModel: ClimateViewModel,
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val configuration = LocalConfiguration.current
    val isTabletOrDesktop = configuration.screenWidthDp >= 768

    if (currentUser == null) {
        LoginScreen(viewModel = viewModel)
        return
    }

    val user = currentUser!!
    val navItems = getAuthorizedNavItems(user.role)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(MintAccent)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cloud,
                                contentDescription = null,
                                tint = DarkCharcoal,
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.Center)
                            )
                        }
                        Column {
                            Text(
                                text = "مساعد حائل المناخي",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextLight
                            )
                            Text(
                                text = currentScreen.titleAr,
                                fontSize = 11.sp,
                                color = MintAccent
                            )
                        }
                    }
                },
                actions = {
                    // Role badges and user profile
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Surface(
                            color = when (user.role) {
                                "platform_operator" -> ForestGreen
                                "government_admin" -> WaterBlue
                                else -> HeatWarning
                            },
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = when (user.role) {
                                    "platform_operator" -> "مشغل المنصة"
                                    "government_admin" -> "مدير حكومي"
                                    "contractor_admin" -> "مقاول منفذ"
                                    else -> reqBadge(user.role)
                                },
                                fontSize = 11.sp,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        IconButton(
                            onClick = { viewModel.logout() },
                            modifier = Modifier.testTag("logout_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ExitToApp,
                                contentDescription = "تسجيل خروج",
                                tint = Color.Red
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkCharcoal,
                    titleContentColor = TextLight
                )
            )
        },
        bottomBar = {
            if (!isTabletOrDesktop) {
                NavigationBar(
                    containerColor = CardBackground,
                    contentColor = TextLight
                ) {
                    val mobileItems = listOf(
                        Screen.Dashboard,
                        Screen.Hotspots,
                        Screen.Field,
                        Screen.Copilot
                    )
                    mobileItems.forEach { screen ->
                        NavigationBarItem(
                            selected = currentScreen.route.split("/").first() == screen.route.split("/").first(),
                            onClick = { onNavigate(screen) },
                            icon = {
                                Icon(
                                    imageVector = getScreenIcon(screen),
                                    contentDescription = screen.titleAr
                                )
                            },
                            label = { Text(screen.titleAr, fontSize = 9.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DarkCharcoal,
                                selectedTextColor = MintAccent,
                                unselectedIconColor = TextGray,
                                unselectedTextColor = TextGray,
                                indicatorColor = MintAccent
                            )
                        )
                    }
                }
            }
        },
        containerColor = DarkCharcoal
    ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize()) {
            // Sidebar for Large Screens
            if (isTabletOrDesktop) {
                Box(
                    modifier = Modifier
                        .width(260.dp)
                        .fillMaxHeight()
                        .padding(top = innerPadding.calculateTopPadding())
                        .background(CardBackground)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "أقسام المنصة الرئيسية",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextGray,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(navItems) { screen ->
                                val isSelected = currentScreen.route.split("/").first() == screen.route.split("/").first()
                                Surface(
                                    color = if (isSelected) ForestGreen else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onNavigate(screen) }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = getScreenIcon(screen),
                                            contentDescription = null,
                                            tint = if (isSelected) MintAccent else TextGray,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = screen.titleAr,
                                            fontSize = 13.sp,
                                            color = if (isSelected) Color.White else TextLight,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }
                        
                        // Footer: Current user info
                        Divider(color = BorderColor, modifier = Modifier.padding(vertical = 8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ForestGreen)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = MintAccent,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                            Column {
                                Text(user.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextLight)
                                Text(user.email, fontSize = 10.sp, color = TextGray)
                            }
                        }
                    }
                }
            }

            // Screen Content Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(
                        top = innerPadding.calculateTopPadding(),
                        bottom = if (isTabletOrDesktop) 0.dp else innerPadding.calculateBottomPadding()
                    )
                    .background(DarkCharcoal)
            ) {
                content(innerPadding)
            }
        }
    }
}

fun getScreenIcon(screen: Screen) = when (screen) {
    Screen.Dashboard -> Icons.Default.Dashboard
    Screen.Hotspots, Screen.HotspotDetail -> Icons.Default.Whatshot
    Screen.Vulnerability -> Icons.Default.AccessibilityNew
    Screen.DataQuality -> Icons.Default.CheckCircle
    Screen.Sensors -> Icons.Default.Sensors
    Screen.InvestmentOptimizer -> Icons.Default.TrendingUp
    Screen.InterventionsSimulator -> Icons.Default.Science
    Screen.Projects, Screen.ProjectDetail -> Icons.Default.Assignment
    Screen.Operations -> Icons.Default.ViewKanban
    Screen.Field -> Icons.Default.Map
    Screen.Impact -> Icons.Default.Assessment
    Screen.ClimateMemory -> Icons.Default.AutoStories
    Screen.Canopy, Screen.TreeDetail -> Icons.Default.NaturePeople
    Screen.Shade -> Icons.Default.WbSunny
    Screen.HeatEvent -> Icons.Default.Warning
    Screen.Copilot -> Icons.Default.SmartToy
    Screen.AdminUsers -> Icons.Default.ManageAccounts
    Screen.AdminRequests -> Icons.Default.GroupAdd
    Screen.AdminAudit -> Icons.Default.Shield
    else -> Icons.Default.Star
}

fun getAuthorizedNavItems(role: String): List<Screen> {
    val items = mutableListOf<Screen>()
    items.add(Screen.Dashboard)
    items.add(Screen.Hotspots)
    items.add(Screen.Vulnerability)
    items.add(Screen.DataQuality)
    items.add(Screen.Sensors)
    items.add(Screen.InvestmentOptimizer)
    items.add(Screen.InterventionsSimulator)
    items.add(Screen.Projects)
    items.add(Screen.Operations)
    items.add(Screen.Field)
    items.add(Screen.Impact)
    items.add(Screen.ClimateMemory)
    items.add(Screen.Canopy)
    items.add(Screen.Shade)
    items.add(Screen.HeatEvent)
    items.add(Screen.Copilot)

    if (role == "platform_operator" || role == "government_admin") {
        items.add(Screen.AdminUsers)
        items.add(Screen.AdminRequests)
        items.add(Screen.AdminAudit)
    }
    return items
}

fun reqBadge(role: String) = when (role) {
    "contractor_engineer" -> "مهندس مقاول"
    "project_manager" -> "مدير المشروع"
    "field_supervisor" -> "مشرف ميداني"
    else -> "مستخدم"
}
