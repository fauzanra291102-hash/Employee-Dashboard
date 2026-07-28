package com.nobby.dashboard.ui.widget

import android.content.Intent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateIntAsState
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nobby.dashboard.data.remote.FasrData
import com.nobby.dashboard.ui.itemCard.formatRupiah
import com.nobby.dashboard.ui.screen.ShimmerBox
import com.nobby.dashboard.ui.screen.WhiteCard
import com.nobby.dashboard.web.WebViewActivity

@Composable
fun FasrWidget(
    data: FasrData?,
    isLoading: Boolean
) {

    val context = LocalContext.current

    WhiteCard(padding = 16.dp) {

        Column(
            modifier = Modifier.animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // =========================
            // 🔹 HEADER
            // =========================
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {

                Row(verticalAlignment = Alignment.CenterVertically) {

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            "FASR",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Finance Accounting Service Request",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                TextButton(
                    onClick = {
                        val intent = Intent(context, WebViewActivity::class.java)
                        intent.putExtra("url", "https://nobby.bond/fasr")
                        intent.putExtra("title", "FASR")
                        context.startActivity(intent)
                    }
                ) {
                    Text("Lihat")
                }
            }

            // =========================
            // 🔹 LOADING
            // =========================
            if (isLoading || data == null) {

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

                    repeat(2) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ShimmerBox(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(70.dp)
                            )
                            ShimmerBox(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(70.dp)
                            )
                        }
                    }

                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    )
                }

            } else {

                val totalAll = data.request + data.confirmed + data.terima + data.pay + data.paid + data.closed
                val progress = if (totalAll == 0) 0f else data.closed.toFloat() / totalAll.toFloat()
                val maxKategori = data.categories.maxOfOrNull { it.total } ?: 1

                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {

                    // =========================
                    // 🔥 PROGRESS
                    // =========================
                    Column {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Progress Penyelesaian")

                            Text(
                                "${(progress * 100).toInt()}%",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.LightGray.copy(alpha = 0.3f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .height(8.dp)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }

                    // =========================
                    // 🔥 STATUS GRID
                    // =========================
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FasrStatCard("Request", data.request, Color(0xFF42A5F5), Modifier.weight(1f))
                            FasrStatCard("Confirmed", data.confirmed, Color(0xFFFFA726), Modifier.weight(1f))
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FasrStatCard("Terima", data.terima, Color(0xFFAB47BC), Modifier.weight(1f))
                            FasrStatCard("Pay", data.pay, Color(0xFFEF5350), Modifier.weight(1f))
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FasrStatCard("Paid", data.paid, Color(0xFF26A69A), Modifier.weight(1f))
                            FasrStatCard("Closed", data.closed, Color(0xFF2E7D32), Modifier.weight(1f))
                        }
                    }

                    // =========================
                    // 💰 TOTAL BIAYA (HERO)
                    // =========================
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                                    )
                                )
                            )
                            .padding(14.dp)
                    ) {

                        Column {

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.AttachMoney,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )

                                Spacer(modifier = Modifier.width(6.dp))

                                Text("Total Biaya")
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                "Rp ${formatRupiah(data.total_biaya)}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // =========================
                    // ⚠️ ALERT
                    // =========================
                    if (data.pending > 0) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFEBEE))
                                .padding(12.dp)
                        ) {

                            Row(verticalAlignment = Alignment.CenterVertically) {

                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color(0xFFD32F2F)
                                )

                                Spacer(modifier = Modifier.width(6.dp))

                                Text(
                                    "${data.pending} request belum selesai",
                                    color = Color(0xFFD32F2F),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // =========================
                    // 📊 CATEGORY (MINI CHART)
                    // =========================
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                        Text(
                            "Top Kategori",
                            style = MaterialTheme.typography.labelMedium
                        )

                        data.categories.take(3).forEach {
                            FasrCategoryItem(it.nama_kategori, it.total, maxKategori)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FasrStatCard(
    title: String,
    value: Int,
    color: Color,
    modifier: Modifier = Modifier
) {

    val animatedValue by animateIntAsState(
        targetValue = value,
        animationSpec = tween(600),
        label = ""
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Circle,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column {
            Text(title, style = MaterialTheme.typography.labelSmall, color = color)

            Text(
                animatedValue.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
fun FasrCategoryItem(name: String, total: Int, max: Int) {

    val ratio = if (max == 0) 0f else total.toFloat() / max.toFloat()

    Column {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(name)
            Text(total.toString(), fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.LightGray.copy(alpha = 0.3f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio)
                    .height(6.dp)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}