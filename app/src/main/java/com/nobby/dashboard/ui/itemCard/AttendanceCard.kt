package com.nobby.dashboard.ui.itemCard

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nobby.dashboard.data.remote.AbsensiData
import com.nobby.dashboard.data.remote.AttendanceDetail

@Composable
fun AttendanceContent(attendanceData: AbsensiData?) {

    val today = remember {
        java.text.SimpleDateFormat(
            "EEEE, dd MMMM yyyy",
            java.util.Locale("id", "ID")
        ).format(java.util.Date())
    }

    val status = attendanceData?.ket_akhir ?: "Selesai"

    val checkIn = attendanceData?.waktu_in ?: "07:48"
    val checkOut = attendanceData?.waktu_out ?: "17:12"

    val statusColor = when (status) {
        "Belum Absen" -> Color(0xFFE53935)
        "Sudah Absen Masuk" -> Color(0xFFFF9800)
        "Selesai" -> Color(0xFF43A047)
        else -> MaterialTheme.colorScheme.primary
    }

    val checkInStatus = remember(checkIn) {

        if (checkIn == "--:--") {
            "Belum Absen"
        } else {

            val jam = checkIn.substringBefore(":").toInt()
            val menit = checkIn.substringAfter(":").toInt()

            if (jam < 8 || (jam == 8 && menit == 0)) {
                "✓ Tepat Waktu"
            } else {
                "⚠ Telat"
            }
        }
    }

    val checkOutStatus = remember(checkOut) {

        if (checkOut == "--:--") {
            "Belum Pulang"
        } else {

            val jam = checkOut.substringBefore(":").toInt()
            val menit = checkOut.substringAfter(":").toInt()

            if (jam < 17) {
                "⚠ Pulang Lebih Awal"
            } else if (jam == 17 && menit == 0) {
                "✓ Pulang Tepat Waktu"
            } else {
                "✓ Pulang Sesuai Jadwal"
            }
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    Icons.Default.FactCheck,
                    contentDescription = null,
                    tint = statusColor
                )

            }

            Column {

                Text(
                    "Kehadiran Hari Ini",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    today,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

            }

        }

        HorizontalDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Column {

                Text(
                    "Masuk",
                    style = MaterialTheme.typography.labelMedium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    checkIn,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    checkInStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (checkInStatus.contains("Telat"))
                        Color(0xFFE65100)
                    else
                        Color(0xFF2E7D32)
                )

            }

            Column(
                horizontalAlignment = Alignment.End
            ) {

                Text(
                    "Pulang",
                    style = MaterialTheme.typography.labelMedium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    checkOut,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    checkOutStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (checkOutStatus.contains("Awal"))
                        Color(0xFFD32F2F)
                    else
                        Color(0xFF2E7D32)
                )

            }

        }
    }
}

@Composable
fun AttendanceSkeleton() {

    val shimmer = rememberInfiniteTransition()
    val alpha by shimmer.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        )
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color.Gray.copy(alpha = alpha))
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SkeletonBox(width = 120.dp, alpha = alpha)
                SkeletonBox(width = 80.dp, alpha = alpha)
            }
        }

        Divider()

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                SkeletonBox(60.dp, alpha)
                SkeletonBox(40.dp, alpha)
            }
            Column {
                SkeletonBox(60.dp, alpha)
                SkeletonBox(40.dp, alpha)
            }
        }

        Divider()

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            SkeletonBox(100.dp, alpha)
            SkeletonBox(60.dp, alpha)
        }
    }
}

@Composable
fun SkeletonBox(width: Dp, alpha: Float) {
    Box(
        modifier = Modifier
            .height(12.dp)
            .width(width)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.Gray.copy(alpha = alpha))
    )
}

@Composable
fun AttendanceStatCard(
    title: String,
    value: Int,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Composable
fun AttendanceDetailCard(
    item: AttendanceDetail
) {

    val statusColor = when (item.status) {
        "Masuk" -> Color(0xFF4CAF50)
        "Telat" -> Color(0xFFFF9800)
        "Izin" -> Color(0xFF2196F3)
        "Cuti" -> Color(0xFF009688)
        "Pulang Cepat" -> Color(0xFF9C27B0)
        else -> Color.Gray
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(52.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(statusColor)
            )

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    item.date,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    item.day,
                    color = Color.Gray
                )
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {

                Surface(
                    color = statusColor.copy(alpha = .12f),
                    shape = RoundedCornerShape(50)
                ) {

                    Text(
                        item.status,
                        color = statusColor,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 4.dp
                        ),
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    item.time,
                    fontWeight = FontWeight.SemiBold
                )

                if (item.note.isNotBlank()) {

                    Text(
                        item.note,
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}