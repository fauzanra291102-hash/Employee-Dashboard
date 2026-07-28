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
import androidx.compose.material.icons.filled.Assessment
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
import com.nobby.dashboard.data.remote.PaItem
import com.nobby.dashboard.ui.screen.WhiteCard
import com.nobby.dashboard.web.WebViewActivity
import kotlin.collections.forEach

@Composable
fun PaWidget(
    data: List<PaItem>,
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
                    Icons.Default.Assessment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    "Performance Appraisal",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.weight(1f))

                TextButton(
                    onClick = {
                        val intent = Intent(context, WebViewActivity::class.java)
                        intent.putExtra("url", "https://nobby-official.com/pa")
                        intent.putExtra("title", "Performance Appraisal")
                        context.startActivity(intent)
                    }
                ) {
                    Text("Lihat")
                }
            }

            // 🔥 CONTENT
            when {
                isLoading -> {
                    repeat(2) { PaSkeleton() }
                }

                data.isEmpty() -> {
                    Text("Belum ada data PA")
                }

                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        data.forEach {
                            PaItemCard(it)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PaItemCard(item: PaItem) {

    val scoreColor = when {
        item.nilai_ratarata >= 90 -> Color(0xFF4CAF50)
        item.nilai_ratarata >= 75 -> Color(0xFFFF9800)
        else -> Color(0xFFF44336)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(14.dp)
    ) {

        // 🔹 HEADER
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(item.periode, fontWeight = FontWeight.Bold)

            Text(
                item.kategori_nilai,
                color = scoreColor,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            item.jenis_pa,
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 🔥 SCORE SECTION
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {

            Column {
                Text("Nilai", style = MaterialTheme.typography.labelSmall)
                Text(
                    item.nilai_ratarata.toString(),
                    fontWeight = FontWeight.Bold,
                    color = scoreColor
                )
            }

            Column {
                Text("KPI", style = MaterialTheme.typography.labelSmall)
                Text(
                    item.nilai_kpi.toString(),
                    fontWeight = FontWeight.Bold
                )
            }

            Column {
                Text("Kuadran", style = MaterialTheme.typography.labelSmall)
                Text(
                    item.kuadran_kompetensi,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun PaSkeleton() {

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
            .height(90.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Gray.copy(alpha = alpha))
    )
}