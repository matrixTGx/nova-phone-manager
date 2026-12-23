package com.nova.phonemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.nova.phonemanager.ui.screens.*
import com.nova.phonemanager.ui.theme.NovaTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as NovaApp).container

        setContent {
            val isDark by container.preferencesManager.isDarkTheme.collectAsState(initial = true)
            NovaTheme(darkTheme = isDark) {
                NovaRoot(container)
            }
        }
    }
}

@Composable
private fun NovaRoot(container: com.nova.phonemanager.di.AppContainer) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val metrics = container.systemMetricsRepository
    val scanner = container.storageScannerRepository

    var ram by remember { mutableStateOf(metrics.getRamSnapshot()) }
    var storage by remember { mutableStateOf(metrics.getStorageSnapshot()) }
    var battery by remember { mutableStateOf(metrics.getBatterySnapshot()) }
    var thermal by remember { mutableStateOf(metrics.getThermalStatusLabel()) }
    var cpuTemp by remember { mutableStateOf(metrics.getCpuTemperatureC()) }
    var junkBytes by remember { mutableLongStateOf(scanner.getAppCacheBytes()) }
    var boostMsg by remember { mutableStateOf<String?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                ram = metrics.getRamSnapshot()
                storage = metrics.getStorageSnapshot()
                battery = metrics.getBatterySnapshot()
                thermal = metrics.getThermalStatusLabel()
                cpuTemp = metrics.getCpuTemperatureC()
                junkBytes = scanner.getAppCacheBytes()
                delay(3000L)
            }
        }
    }

    val tabs = listOf(
        "Home" to Icons.Default.Home,
        "Cleaner" to Icons.Default.CleaningServices,
        "Battery" to Icons.Default.BatteryStd,
        "Perf" to Icons.Default.Speed,
        "Tools" to Icons.Default.Build
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { idx, (label, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> DashboardScreen(
                    deviceName = metrics.getDeviceName(),
                    ram = ram,
                    storage = storage,
                    battery = battery,
                    thermalStatus = thermal,
                    cpuTempC = cpuTemp,
                    junkBytes = junkBytes,
                    boostMessage = boostMsg,
                    onSmartBoostClick = {
                        val freed = scanner.clearAppCache()
                        junkBytes = scanner.getAppCacheBytes()
                        ram = metrics.getRamSnapshot()
                        boostMsg = "Smart Boost complete: cleared ${freed / 1024} KB cache. Memory pressure: ${if (ram.isLowMemory) "High" else "Normal"}."
                    }
                )
                1 -> CleanerScreen(scanner)
                2 -> BatteryScreen(battery)
                3 -> PerformanceScreen(ram, thermal, cpuTemp)
                4 -> ToolsScreen(container.appManagerRepository, container.networkRepository)
            }
        }
    }
}
