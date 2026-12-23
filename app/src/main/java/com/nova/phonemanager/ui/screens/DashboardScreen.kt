package com.nova.phonemanager.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nova.phonemanager.data.repository.BatterySnapshot
import com.nova.phonemanager.data.repository.RamSnapshot
import com.nova.phonemanager.data.repository.StorageSnapshot

@Composable
fun DashboardScreen(
    deviceName: String,
    ram: RamSnapshot,
    storage: StorageSnapshot,
    battery: BatterySnapshot,
    thermalStatus: String,
    cpuTempC: Float?,
    junkBytes: Long,
    boostMessage: String?,
    onSmartBoostClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("NOVA PHONE MANAGER", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(deviceName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricRingCard("RAM", ram.usagePercent, "${ram.availableBytes / (1024 * 1024)} MB free", Modifier.weight(1f))
            MetricRingCard("Storage", storage.usagePercent, "${storage.availableBytes / (1024 * 1024 * 1024)} GB free", Modifier.weight(1f))
        }

        Button(
            onClick = onSmartBoostClick,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("SMART BOOST", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        if (boostMessage != null) {
            Text(boostMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
        }

        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TelemetryRow("Battery", "${battery.levelPercent}% (${battery.chargePlug})")
                TelemetryRow("Battery Temp", "${battery.temperatureC} °C")
                TelemetryRow("CPU Temp", cpuTempC?.let { "%.1f °C".format(it) } ?: "Unavailable (OS Restricted)")
                TelemetryRow("Thermal Status", thermalStatus)
                TelemetryRow("App Cache Junk", "${junkBytes / 1024} KB")
            }
        }
    }
}

@Composable
private fun MetricRingCard(title: String, percent: Int, subtitle: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(progress = { percent / 100f }, modifier = Modifier.size(72.dp), strokeWidth = 7.dp)
                Text("$percent%", fontWeight = FontWeight.Bold)
            }
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TelemetryRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}
