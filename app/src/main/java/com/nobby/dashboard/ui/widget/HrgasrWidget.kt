package com.nobby.dashboard.ui.widget

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nobby.dashboard.data.remote.HrgasrData
import com.nobby.dashboard.data.remote.HrgasrItem
import com.nobby.dashboard.ui.screen.ShimmerBox
import com.nobby.dashboard.ui.screen.WhiteCard

@Composable
fun HrgasrWidget(
    data: HrgasrData?,
    isLoading: Boolean
) {

    WhiteCard(padding = 16.dp) {

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // 🔹 HEADER
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.BusinessCenter,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        "HRGA Service Request",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Monitoring request HRGA",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShimmerBox(modifier = Modifier
                            .weight(1f)
                            .height(80.dp))
                        ShimmerBox(modifier = Modifier
                            .weight(1f)
                            .height(80.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShimmerBox(modifier = Modifier
                            .weight(1f)
                            .height(80.dp))
                        ShimmerBox(modifier = Modifier
                            .weight(1f)
                            .height(80.dp))
                    }
                }

            } else {

                androidx.compose.animation.AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(500)) +
                            slideInVertically { it / 3 } +
                            scaleIn(initialScale = 0.96f)
                ) {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {

                        // 🔥 TOTAL
                        Text(
                            "Total Request: ${data.total}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // 🔥 GRID KATEGORI
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            HrgasrCategoryCard("Pengadaan", data.categories.PENGADAAN, Modifier.weight(1f))
                            HrgasrCategoryCard("Perbaikan", data.categories.PERBAIKAN, Modifier.weight(1f))
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            HrgasrCategoryCard("Reimburse", data.categories.REIMBURSE, Modifier.weight(1f))
                            HrgasrCategoryCard("UPD", data.categories.UPD, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HrgasrCategoryCard(
    title: String,
    item: HrgasrItem,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(12.dp)
    ) {

        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            Text(
                title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                item.total.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Divider()

            // 🔥 BREAKDOWN
            Text("Req: ${item.request}", style = MaterialTheme.typography.labelSmall)
            Text("Conf: ${item.confirmed}", style = MaterialTheme.typography.labelSmall)
            Text("OnPro: ${item.onprocess}", style = MaterialTheme.typography.labelSmall)
        }
    }
}