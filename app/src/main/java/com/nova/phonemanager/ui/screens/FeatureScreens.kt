package com.nova.phonemanager.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nova.phonemanager.data.repository.*
import kotlinx.coroutines.launch

@Composable
fun CleanerScreen(scanner: StorageScannerRepository) {
    val scope = rememberCoroutineScope()
    var cacheKb by remember { mutableLongStateOf(scanner.getAppCacheBytes() / 1024) }
    var largeFiles by remember { mutableStateOf<List<ScannedFile>>(emptyList()) }
    var status by remember { mutableStateOf("Ready to scan.") }

    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Smart Junk Cleaner", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Text("App Cache: $cacheKb KB", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {
                val freed = scanner.clearAppCache()
                cacheKb = scanner.getAppCacheBytes() / 1024
                status = "Cleared ${freed / 1024} KB of app cache."
            }) { Text("Clean App Cache") }
            OutlinedButton(onClick = {
                scope.launch {
                    status = "Scanning files > 50MB..."
                    largeFiles = scanner.findLargeFiles(50L * 1024 * 1024)
                    status = "Found ${largeFiles.size} large files."
                }
            }) { Text("Scan >50MB") }
        }
        Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(largeFiles) { file ->
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(file.name, modifier = Modifier.weight(1f), maxLines = 1)
                        Text("${file.sizeBytes / (1024 * 1024)} MB", fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
fun BatteryScreen(battery: BatterySnapshot) {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Battery Manager", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Charge Level: ${battery.levelPercent}%", style = MaterialTheme.typography.titleMedium)
                Text("Temperature: ${battery.temperatureC} °C")
                Text("Voltage: ${battery.voltageMv} mV")
                Text("Source: ${battery.chargePlug}")
                Text("Health Status: ${battery.healthLabel}")
                Text(
                    "Note: History is recorded locally only while NOVA is open to save battery.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun PerformanceScreen(ram: RamSnapshot, thermalStatus: String, cpuTempC: Float?) {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Performance & Thermal", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Total RAM: ${ram.totalBytes / (1024 * 1024)} MB")
                Text("Used RAM: ${ram.usedBytes / (1024 * 1024)} MB (${ram.usagePercent}%)")
                Text("Available RAM: ${ram.availableBytes / (1024 * 1024)} MB")
                Text("Memory Pressure: ${if (ram.isLowMemory) "High" else "Normal"}")
                Text("Thermal Status: $thermalStatus")
                Text("CPU Temp: ${cpuTempC?.let { "%.1f °C".format(it) } ?: "Unavailable (OS Restricted)"}")
            }
        }
    }
}

@Composable
fun ToolsScreen(appRepo: AppManagerRepository, networkRepo: NetworkRepository) {
    val scope = rememberCoroutineScope()
    val wifi = remember { networkRepo.getWifiSnapshot() }
    var speedResult by remember { mutableStateOf<String?>(null) }
    var apps by remember { mutableStateOf<List<InstalledAppInfo>>(emptyList()) }

    LaunchedEffect(Unit) { apps = appRepo.getInstalledApps(includeSystem = false) }

    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Tools & Utilities", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Network: ${wifi.transportLabel}", fontWeight = FontWeight.Medium)
                if (wifi.linkSpeedMbps != null) {
                    Text("Link Speed: ${wifi.linkSpeedMbps} Mbps | ${wifi.frequencyMhz} MHz | ${wifi.rssiDbm} dBm")
                }
                Button(onClick = {
                    scope.launch {
                        speedResult = "Testing..."
                        speedResult = try {
                            val r = networkRepo.runDownloadSpeedTest()
                            "Ping: ${r.pingMs} ms | Download: %.2f Mbps".format(r.downloadMbps)
                        } catch (e: Exception) {
                            "Speed test failed: ${e.message}"
                        }
                    }
                }) { Text("Run Speed Test (Online)") }
                if (speedResult != null) Text(speedResult!!, style = MaterialTheme.typography.bodySmall)
            }
        }

        Text("Installed User Apps (${apps.size})", style = MaterialTheme.typography.titleMedium)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(apps) { app ->
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(app.label, modifier = Modifier.weight(1f), maxLines = 1)
                        TextButton(onClick = { appRepo.openAppSettings(app.packageName) }) { Text("Settings") }
                    }
                }
            }
        }
    }
}
