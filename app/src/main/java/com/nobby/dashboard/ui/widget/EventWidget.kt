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
import androidx.compose.material.icons.filled.Event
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
import com.nobby.dashboard.data.remote.EventItem
import com.nobby.dashboard.ui.screen.WhiteCard
import com.nobby.dashboard.web.WebViewActivity
import kotlin.collections.forEach

@Composable
fun EventWidget(
    data: List<EventItem>,
    isLoading: Boolean
) {

    val context = LocalContext.current

    WhiteCard(padding = 16.dp) {

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {

            // 🔹 HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    Icons.Default.Event,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    "Event Berjalan",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.weight(1f))

                TextButton(
                    onClick = {
                        val intent = Intent(context, WebViewActivity::class.java)
                        intent.putExtra("url", "https://www.nobby-official.co.id/companyprofile")
                        intent.putExtra("title", "Event")
                        context.startActivity(intent)
                    }
                ) {
                    Text("Lihat")
                }
            }

            // 🔥 CONTENT
            when {
                isLoading -> {
                    repeat(2) { EventSkeleton() }
                }

                data.isEmpty() -> {
                    Text("Tidak ada event berjalan")
                }

                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        data.forEach {
                            EventItemCard(it)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventItemCard(item: EventItem) {

    val statusColor = when (item.status) {
        "ONGOING" -> Color(0xFF4CAF50)
        "UPCOMING" -> Color(0xFFFF9800)
        else -> Color.Gray
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(14.dp)
    ) {

        Text(
            item.nama_event,
            fontWeight = FontWeight.Bold,
            maxLines = 2
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            item.kategori_event,
            style = MaterialTheme.typography.labelSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {

            Column {
                Text("Periode", style = MaterialTheme.typography.labelSmall)
                Text("${item.tgl_mulai} s/d ${item.tgl_akhir}")
            }

            Column(horizontalAlignment = Alignment.End) {
                Text("Sisa", style = MaterialTheme.typography.labelSmall)
                Text("${item.sisa_hari} hari")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 🔥 Statistik
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {

            val stat = item.statistik

            Text("👁 ${stat?.views ?: 0}")
            Text("❤️ ${stat?.likes ?: 0}")
            Text("💬 ${stat?.komentar ?: 0}")
            Text("🔄 ${stat?.share ?: 0}")
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 🔥 Status
        Text(
            item.status,
            color = statusColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun EventSkeleton() {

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
            .height(110.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Gray.copy(alpha = alpha))
    )
}