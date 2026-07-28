package com.nobby.dashboard.ui.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nobby.dashboard.data.remote.Karyawan
import com.nobby.dashboard.ui.itemCard.formatTTL
import com.nobby.dashboard.ui.screen.DetailGrid
import com.nobby.dashboard.ui.screen.SectionMini
import com.nobby.dashboard.ui.screen.ShimmerBox
import com.nobby.dashboard.ui.screen.WhiteCard
import com.nobby.dashboard.ui.screen.safe
import com.nobby.dashboard.web.WebViewActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun BiodataWidget(
    profileData: Karyawan?,
    isLoading: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        BiodataCard(
            karyawan = profileData,
            isLoading = isLoading
        )

        BiodataDetailCard(
            karyawan = profileData,
            isLoading = isLoading
        )
    }
}

@Composable
fun BioRow(
    label: String,
    value: String?,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            value ?: "-",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
            color = if (highlight)
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun BiodataCard(
    karyawan: Karyawan?,
    isLoading: Boolean
) {
    val context = LocalContext.current

    WhiteCard(padding = 16.dp) {

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Badge,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Biodata Karyawan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.weight(1f))

                TextButton(
                    onClick = {
                        val intent = Intent(context, WebViewActivity::class.java)
                        intent.putExtra("url", "https://nobby-official.com/biodata")
                        intent.putExtra("title", "Update Biodata")
                        context.startActivity(intent)
                    }
                ) {
                    Text("Edit")
                }
            }

            Divider()

            if (isLoading) {
                Text("Memuat biodata...", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else if (karyawan == null) {
                Text("Data biodata tidak tersedia", color = MaterialTheme.colorScheme.error)
            } else {

                BioRow("NIK", karyawan.nik)
                BioRow("Cabang", karyawan.nama_cabang)
                BioRow("Departemen", karyawan.nama_departemen)
                BioRow("Atasan", karyawan.nama_atasan)
                BioRow("Email", karyawan.email)
                BioRow("No. Telp", karyawan.telp1)
            }
        }
    }
}

@Composable
fun BiodataDetailCard(
    karyawan: Karyawan?,
    isLoading: Boolean
) {
    var expanded by remember { mutableStateOf(false) }

    WhiteCard(padding = 0.dp) {

        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .animateContentSize() // 🔥 INI KUNCI UTAMA
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // 🔥 HEADER
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Column {
                    Text(
                        "Biodata Detail",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        if (expanded) "Tap untuk tutup detail"
                        else "Tap untuk lihat data karyawan",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null
                )
            }

            // 🔥 TANPA AnimatedVisibility
            if (expanded) {

                if (isLoading || karyawan == null) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ShimmerBox(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(20.dp)
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ShimmerBox(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(60.dp)
                                )
                                ShimmerBox(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(60.dp)
                                )
                            }
                        }
                    }

                } else {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        SectionMini("Informasi Pekerjaan")
                        DetailGrid(
                            "Tanggal Gabung" to safe(karyawan.tgl_gabung),
                            "Masa Kerja" to calculateMasaKerja(karyawan.tgl_gabung),
                            "Cabang" to safe(karyawan.nama_cabang),
                            "Departemen" to safe(karyawan.nama_departemen),
                            "Level" to safe(karyawan.nama_level),
                            "Atasan" to safe(karyawan.nama_atasan),
                            "Status" to safe(karyawan.status)
                        )

                        SectionMini("Data Pribadi")
                        DetailGrid(
                            "Jenis Kelamin" to safe(karyawan.kelamin),
                            "TTL" to formatTTL(
                                karyawan.tempat_lahir,
                                karyawan.tgl_lahir
                            ),
                            "Pendidikan" to safe(karyawan.pendidikan),
                            "Marital" to safe(karyawan.marital),
                            "Alamat" to safe(karyawan.alamat),
                            "Provinsi" to safe(karyawan.provinsi)
                        )

                        MapLocationRow(
                            label = "Lokasi Alamat",
                            coordinates = safe(karyawan.koordinat_alamat)
                        )

                        SectionMini("Kontak")
                        DetailGrid(
                            "Telepon" to listOfNotNull(
                                karyawan.telp1,
                                karyawan.telp2
                            ).joinToString(" / ").ifBlank { "-" },
                            "Email" to safe(karyawan.email),
                            "Email Slip" to safe(karyawan.emailslip)
                        )

                        SectionMini("Identitas & Bank")
                        DetailGrid(
                            "KTP" to safe(karyawan.ktp),
                            "KK" to safe(karyawan.kk),
                            "Rekening" to safe(karyawan.rekening),
                            "Atas Nama" to safe(karyawan.atas_nama),
                            "Bank" to safe(karyawan.kode_bank)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MapLocationRow(
    label: String,
    coordinates: String
) {
    val context = LocalContext.current
    val parsed = remember(coordinates) {
        parseCoordinate(coordinates)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = parsed != null) {
                parsed?.let { (lat, lng) ->
                    openGoogleMaps(context, lat, lng)
                }
            }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(
                text = coordinates,
                color = if (parsed != null) MaterialTheme.colorScheme.primary else Color.Gray
            )
        }

        if (parsed != null) {
            Icon(
                imageVector = Icons.Default.Map,
                contentDescription = "Buka Maps",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

fun openGoogleMaps(context: Context, lat: Double, lng: Double) {
    val url = "https://www.google.com/maps/search/?api=1&query=$lat,$lng"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))

    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Tidak ada aplikasi Maps / Browser", Toast.LENGTH_SHORT).show()
    }
}

fun parseCoordinate(coord: String?): Pair<Double, Double>? {
    if (coord.isNullOrBlank() || coord == "-") return null

    return try {
        val clean = coord.replace(" ", "")
        val parts = clean.split(",")

        if (parts.size != 2) return null

        val lat = parts[0].toDouble()
        val lng = parts[1].toDouble()

        Pair(lat, lng)
    } catch (e: Exception) {
        null
    }
}

fun calculateMasaKerja(tglGabung: String?): String {
    if (tglGabung.isNullOrBlank()) return "-"

    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val start = sdf.parse(tglGabung) ?: return "-"
        val now = Calendar.getInstance()

        val startCal = Calendar.getInstance().apply { time = start }

        var years = now.get(Calendar.YEAR) - startCal.get(Calendar.YEAR)
        var months = now.get(Calendar.MONTH) - startCal.get(Calendar.MONTH)

        if (months < 0) {
            years--
            months += 12
        }

        "${years} tahun ${months} bulan"
    } catch (e: Exception) {
        "-"
    }
}