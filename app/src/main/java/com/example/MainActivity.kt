package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: ClimateViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Dashboard) }
                
                // Track detail selection states to support drill-down easily
                var selectedHotspotId by remember { mutableStateOf<String?>(null) }
                var selectedProjectId by remember { mutableStateOf<String?>(null) }
                var selectedTreeId by remember { mutableStateOf<String?>(null) }

                LayoutFrame(
                    viewModel = viewModel,
                    currentScreen = currentScreen,
                    onNavigate = { screen ->
                        selectedHotspotId = null
                        selectedProjectId = null
                        selectedTreeId = null
                        currentScreen = screen
                    }
                ) { innerPadding ->
                    val modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)

                    when (currentScreen) {
                        is Screen.Login -> LoginScreen(viewModel = viewModel)
                        is Screen.Dashboard -> DashboardScreen(viewModel = viewModel) { target ->
                            currentScreen = target
                        }
                        is Screen.Hotspots, is Screen.HotspotDetail -> {
                            HotspotsScreen(
                                viewModel = viewModel,
                                onNavigate = { target -> currentScreen = target },
                                selectedHotspotId = selectedHotspotId,
                                onSelectHotspot = { id ->
                                    selectedHotspotId = id
                                }
                            )
                        }
                        is Screen.Vulnerability -> VulnerabilityScreen(viewModel = viewModel)
                        is Screen.DataQuality -> DataQualityScreen(viewModel = viewModel)
                        is Screen.Sensors -> SensorsScreen(viewModel = viewModel)
                        is Screen.InvestmentOptimizer -> InvestmentOptimizerScreen(viewModel = viewModel)
                        is Screen.InterventionsSimulator -> InterventionsSimulatorScreen(viewModel = viewModel)
                        is Screen.Projects, is Screen.ProjectDetail -> {
                            ProjectsScreen(
                                viewModel = viewModel,
                                onNavigate = { target -> currentScreen = target },
                                selectedProjectId = selectedProjectId,
                                onSelectProject = { id ->
                                    selectedProjectId = id
                                }
                            )
                        }
                        is Screen.Operations -> ProjectsScreen(
                            viewModel = viewModel,
                            onNavigate = { target -> currentScreen = target },
                            selectedProjectId = selectedProjectId,
                            onSelectProject = { id ->
                                selectedProjectId = id
                            }
                        )
                        is Screen.Field -> FieldScreen(viewModel = viewModel)
                        is Screen.Impact -> ImpactScreen(viewModel = viewModel)
                        is Screen.ClimateMemory -> ClimateMemoryScreen(viewModel = viewModel)
                        is Screen.Canopy, is Screen.TreeDetail -> {
                            CanopyScreen(
                                viewModel = viewModel,
                                selectedTreeId = selectedTreeId,
                                onSelectTree = { id ->
                                    selectedTreeId = id
                                }
                            )
                        }
                        is Screen.Shade -> ShadeScreen(viewModel = viewModel)
                        is Screen.HeatEvent -> HeatEventScreen(viewModel = viewModel)
                        is Screen.Copilot -> ClimateCopilotScreen(viewModel = viewModel)
                        is Screen.AdminUsers -> AdminUsersScreen(viewModel = viewModel)
                        is Screen.AdminRequests -> AdminRequestsScreen(viewModel = viewModel)
                        is Screen.AdminAudit -> AdminAuditScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
