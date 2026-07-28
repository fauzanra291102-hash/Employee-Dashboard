package com.nobby.dashboard.ui.widget

import android.content.Intent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nobby.dashboard.data.remote.CheckupResponse
import com.nobby.dashboard.data.remote.RecentItem
import com.nobby.dashboard.ui.screen.WhiteCard
import com.nobby.dashboard.web.WebViewActivity

@Composable
fun CheckupAssetWidget(
    data: CheckupResponse?,
    isLoading: Boolean
) {

    val context = LocalContext.current

    WhiteCard(padding = 16.dp) {

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    Icons.Default.Inventory2,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    "Check Up Asset",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.weight(1f))

                TextButton(
                    onClick = {
                        val intent = Intent(context, WebViewActivity::class.java)
                        intent.putExtra("url", "https://nobby.bond/checkupasset")
                        intent.putExtra("title", "Event")
                        context.startActivity(intent)
                    }
                ) {
                    Text("Lihat")
                }
            }

            when {
                isLoading -> {
                    repeat(2) { CheckupSkeleton() }
                }

                data == null -> {
                    Text("Tidak ada data")
                }

                else -> {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        SummaryItem("Total", data.summary.total)
                        SummaryItem("Baik", data.summary.baik)
                        SummaryItem("Masalah", data.summary.bermasalah)
                    }

                    if (
                        data.alert.qr_error > 0 ||
                        data.alert.tidak_terdaftar > 0 ||
                        data.alert.kondisi_buruk > 0
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFF3E0))
                                .padding(10.dp)
                        ) {

                            Text(
                                "⚠️ Perhatian",
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            if (data.alert.qr_error > 0)
                                Text("QR tidak sesuai: ${data.alert.qr_error}")

                            if (data.alert.tidak_terdaftar > 0)
                                Text("Asset tidak terdaftar: ${data.alert.tidak_terdaftar}")

                            if (data.alert.kondisi_buruk > 0)
                                Text("Kondisi buruk: ${data.alert.kondisi_buruk}")
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                        Text(
                            "Aktivitas Terakhir",
                            fontWeight = FontWeight.SemiBold
                        )

                        data.recent.take(5).forEach {
                            CheckupItem(it)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryItem(title: String, value: Int) {

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            value.toString(),
            fontWeight = FontWeight.Bold
        )

        Text(
            title,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
fun CheckupItem(item: RecentItem) {

    val kondisiColor = when (item.kondisi.uppercase()) {
        "BAIK" -> Color(0xFF4CAF50)
        "CUKUP BAIK" -> Color(0xFFFFC107)
        else -> Color(0xFFF44336)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(10.dp)
    ) {

        Text(
            item.nama_asset,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(item.lokasi, style = MaterialTheme.typography.labelSmall)

            Text(
                item.kondisi,
                color = kondisiColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CheckupSkeleton() {

    val shimmer = rememberInfiniteTransition()
    val alpha by shimmer.animateFloat(
        0.3f, 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Gray.copy(alpha = alpha))
    )
}