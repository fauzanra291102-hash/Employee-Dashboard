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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nobby.dashboard.data.remote.ElearningData
import com.nobby.dashboard.data.remote.ElearningItem
import com.nobby.dashboard.ui.itemCard.formatDate
import com.nobby.dashboard.ui.screen.ShimmerBox
import com.nobby.dashboard.ui.screen.WhiteCard
import com.nobby.dashboard.web.WebViewActivity

@Composable
fun ElearningWidget(
    data: ElearningData?,
    isLoading: Boolean
) {

    val context = LocalContext.current

    WhiteCard(padding = 16.dp) {

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // 🔹 HEADER
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {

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
                            Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Column {
                        Text(
                            "E-Learning",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Modul pembelajaran terbaru",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                TextButton(
                    onClick = {
                        val intent = Intent(context, WebViewActivity::class.java)
                        intent.putExtra("url", "https://www.nobby.bond/elearning")
                        intent.putExtra("title", "ELearning")
                        context.startActivity(intent)
                    }
                ) {
                    Text("Lihat")
                }
            }

            // 🔹 LOADING
            if (isLoading) {

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                    )

                    repeat(2) {
                        ShimmerBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(70.dp)
                        )
                    }
                }

            } else {

                if (data == null) {

                    Text(
                        "Tidak ada data e-learning 😶",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                } else {

                    // 🔥 SUMMARY CHIP
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ElearningChip("IM", data.im, Modifier.weight(1f))
                            ElearningChip("SOP", data.sop, Modifier.weight(1f))
                            ElearningChip("Materi", data.materi, Modifier.weight(1f))
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ElearningChip("Tutorial", data.tutorial, Modifier.weight(1f))
                            ElearningChip("Lainnya", data.lainnya, Modifier.weight(1f))
                            ElearningChip("SK", data.sk, Modifier.weight(1f))
                        }
                    }

                    Divider()

                    // 🔥 LATEST LIST
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        data.latest.forEach { item ->

                            ElearningItemCard(item)

                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ElearningChip(
    label: String,
    count: Int,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$label\n$count",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun ElearningItemCard(item: ElearningItem) {

    val icon = when (item.jenis_modul.uppercase()) {
        "SOP" -> Icons.Default.Description
        "IM" -> Icons.Default.MenuBook
        "MATERI TRAINING" -> Icons.Default.School
        "TUTORIAL/GUIDELINE" -> Icons.Default.PlayCircle
        "SK" -> Icons.Default.Gavel
        else -> Icons.Default.Folder
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(12.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {

                Text(
                    item.judul,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )

                Text(
                    item.jenis_modul,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            item.deskripsi,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                formatDate(item.tgl_input),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                item.inisial,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}