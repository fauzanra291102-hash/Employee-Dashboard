package com.nobby.dashboard.ui.widget

import android.content.Intent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nobby.dashboard.data.remote.MarcomSummaryData
import com.nobby.dashboard.ui.screen.ShimmerBox
import com.nobby.dashboard.ui.screen.WhiteCard
import com.nobby.dashboard.web.WebViewActivity

@Composable
fun MarcomSRWidget(
    data: MarcomSummaryData?,
    isLoading: Boolean
) {

    val context = LocalContext.current

    WhiteCard(padding = 16.dp) {

        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // 🔹 HEADER
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    "Marcom Service Request",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                TextButton(
                    onClick = {
                        val intent = Intent(context, WebViewActivity::class.java)
                        intent.putExtra("url", "https://nobby.bond/marcomsr")
                        intent.putExtra("title", "Marcom SR")
                        context.startActivity(intent)
                    }
                ) {
                    Text("Lihat")
                }
            }

            // 🔹 LOADING
            if (isLoading || data == null) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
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

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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

                androidx.compose.animation.AnimatedVisibility(
                    visible = !isLoading,
                    enter = fadeIn(tween(500)) +
                            slideInVertically { it / 3 } +
                            scaleIn(initialScale = 0.95f),
                    exit = fadeOut()
                ) {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {

                        // 🔥 STATUS ROW
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            MarcomStatCard(
                                title = "On Process",
                                value = data.on_process.toString(),
                                color = Color(0xFFFF9800),
                                modifier = Modifier.weight(1f)
                            )

                            MarcomStatCard(
                                title = "Confirmed",
                                value = data.confirmed.toString(),
                                color = Color(0xFF4CAF50),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (data.deadline_near > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFFFEBEE))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    "⚠️ ${data.deadline_near} request mendekati deadline",
                                    color = Color(0xFFD32F2F),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                "Kategori",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            data.categories.take(4).forEach { kategori ->
                                MarcomCategoryItem(
                                    name = kategori.nama_kategori,
                                    total = kategori.total
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MarcomStatCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(14.dp)
    ) {

        Column {

            Text(
                title,
                style = MaterialTheme.typography.labelMedium,
                color = color
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
fun MarcomCategoryItem(
    name: String,
    total: Int
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            name,
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            total.toString(),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}