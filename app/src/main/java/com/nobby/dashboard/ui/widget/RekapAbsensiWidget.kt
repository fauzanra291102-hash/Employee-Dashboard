package com.nobby.dashboard.ui.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nobby.dashboard.data.remote.RekapAbsensiItem
import com.nobby.dashboard.data.remote.RekapAbsensiSummary
import com.nobby.dashboard.ui.screen.ShimmerBox
import com.nobby.dashboard.ui.screen.WhiteCard

@Composable
fun RekapAbsensiWidget(
    data: List<RekapAbsensiItem>,
    summary: RekapAbsensiSummary?,
    isLoading: Boolean
) {
    WhiteCard(padding = 16.dp) {

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

            // 🔹 HEADER
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.ListAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Column {
                    Text(
                        "Rekap Absen Bulanan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Untuk seluruh karyawan",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 🔹 LOADING
            if (isLoading) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(3) {
                        ShimmerBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp)
                        )
                    }
                }
            } else {

                // 🔹 SUMMARY CARDS
                summary?.let {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        SummaryCard("Karyawan", it.total_karyawan.toString(), Icons.Default.People)
                        SummaryCard("Telat", it.total_telat.toString(), Icons.Default.AccessTime)
                        SummaryCard("Ijin", it.total_ijin.toString(), Icons.Default.EventAvailable)
                        SummaryCard("Sakit", it.total_sakit.toString(), Icons.Default.LocalHospital)
                        SummaryCard("Cuti", it.total_cuti.toString(), Icons.Default.BeachAccess)
                        SummaryCard("Alpha", it.total_alpha.toString(), Icons.Default.Close)
                    }
                }

                Divider()

                // 🔹 LIST KARYAWAN
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 400.dp) // agar tidak terlalu panjang
                ) {
                    items(data) { item ->
                        RekapAbsensiItemCard(item)
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryCard(label: String, value: String, icon: ImageVector) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
            .padding(12.dp)
            .width(120.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun RekapAbsensiItemCard(item: RekapAbsensiItem) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.nama ?: "-", fontWeight = FontWeight.SemiBold)
                Text("${item.nik ?: "-"} • ${item.cabang ?: "-"} • ${item.jabatan ?: "-"}", style = MaterialTheme.typography.labelSmall)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 🔹 ABSENSI SUMMARY
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            AbsensiChip("Masuk", item.jumlah_finger ?: 0.0)
            AbsensiChip("Telat", item.telat ?: 0.0)
            AbsensiChip("Ijin", item.ijin ?: 0.0)
            AbsensiChip("Sakit", item.sakit ?: 0.0)
            AbsensiChip("Cuti", (item.cuti_tahunan ?: 0.0) + (item.cuti_khusus ?: 0.0))
            AbsensiChip("Alpha", (item.tidak_absen_masuk ?: 0.0) + (item.tidak_absen_pulang ?: 0.0))
        }
    }
}

@Composable
fun AbsensiChip(label: String, value: Double) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text("$label: ${value.toInt()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
    }
}