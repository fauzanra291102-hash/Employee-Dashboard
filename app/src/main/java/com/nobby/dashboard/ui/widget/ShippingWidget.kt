package com.nobby.dashboard.ui.widget

import android.content.Intent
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
import com.nobby.dashboard.data.remote.ShippingSummaryData
import com.nobby.dashboard.ui.screen.ShimmerBox
import com.nobby.dashboard.ui.screen.WhiteCard
import com.nobby.dashboard.web.WebViewActivity

@Composable
fun ShippingWidget(
    data: ShippingSummaryData?,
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

                Column {
                    Text(
                        "Shipping",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Distribusi pengiriman bulan ini",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                TextButton(
                    onClick = {
                        val intent = Intent(context, WebViewActivity::class.java)
                        intent.putExtra("url", "https://nobby.bond/shipping")
                        intent.putExtra("title", "Shipping")
                        context.startActivity(intent)
                    }
                ) {
                    Text("Lihat")
                }
            }

            // 🔹 LOADING
            if (isLoading || data == null) {

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        repeat(2) {
                            ShimmerBox(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(60.dp)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        repeat(2) {
                            ShimmerBox(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(60.dp)
                            )
                        }
                    }
                }

            } else {

                // 🔥 STATUS GRID
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ShippingStatCard(
                            title = "Prepare",
                            value = data.prepare.toString(),
                            color = Color(0xFF4CAF50), // Bisa ganti warna biar beda dari Diterima
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        ShippingStatCard(
                            title = "Packing",
                            value = data.packing.toString(),
                            color = Color(0xFF42A5F5),
                            modifier = Modifier.weight(1f)
                        )

                        ShippingStatCard(
                            title = "OTW",
                            value = data.otw.toString(),
                            color = Color(0xFFFF9800),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        ShippingStatCard(
                            title = "Diterima",
                            value = data.diterima.toString(),
                            color = Color(0xFF4CAF50),
                            modifier = Modifier.weight(1f)
                        )

                        ShippingStatCard(
                            title = "Sampai",
                            value = data.sampai.toString(),
                            color = Color(0xFF2E7D32),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 🔥 WARNING TERLAMBAT
                if (data.terlambat > 0) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFFEBEE))
                            .padding(12.dp)
                    ) {
                        Text(
                            "⚠️ ${data.terlambat} pengiriman terlambat",
                            color = Color(0xFFD32F2F),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // 🔥 SUMMARY
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column {
                        Text(
                            "Total Qty",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            data.total_qty.toString(),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column {
                        Text(
                            "Total Berat",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            "${data.total_berat} kg",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 🔥 TOP EKSPEDISI
                if (data.top_ekspedisi.isNotEmpty()) {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {

                        Text(
                            "Top Ekspedisi",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        data.top_ekspedisi.take(3).forEach { ekspedisi ->

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {

                                Text(ekspedisi.nama_ekspedisi)

                                Text(
                                    ekspedisi.total.toString(),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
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
fun ShippingStatCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {

//    LaunchedEffect(Unit) {
//        scale.animateTo(
//            1f,
//            animationSpec = spring(
//                dampingRatio = 0.6f,
//                stiffness = 200f
//            )
//        )
//    }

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