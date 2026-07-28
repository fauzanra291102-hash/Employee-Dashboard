package com.nobby.dashboard.ui.widget

import android.content.Intent
import android.util.Log
import android.widget.Toast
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
import com.nobby.dashboard.ui.screen.AttendanceStorage.getSyncPassword
import com.nobby.dashboard.ui.screen.ShimmerBox
import com.nobby.dashboard.ui.screen.WhiteCard
import com.nobby.dashboard.web.WebViewActivity

@Composable
fun ITServiceWidget(
    confirmed: String,
    onProcess: String,
    isLoading: Boolean
) {

    val context = LocalContext.current

    WhiteCard(padding = 16.dp) {

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // 🔹 Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    "IT Service Request",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                TextButton(
                    onClick = {

                        val sync = getSyncPassword(context)

                        if (sync == null) {
                            Toast.makeText(
                                context,
                                "Silakan Sync Password terlebih dahulu",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@TextButton
                        }

                        val pass = sync.first
                        val pass2 = sync.second

                        Log.d("SYNC", "pass = $pass")
                        Log.d("SYNC", "pass2 = $pass2")

                        val intent = Intent(context, WebViewActivity::class.java)
                        intent.putExtra("url", "https://nobbymember.com/nobby3/issuereport/")
                        intent.putExtra("title", "IT Service Request")
                        intent.putExtra("useDashboardColor", true)

                        // nanti kalau dibutuhkan di WebViewActivity
                        intent.putExtra("pass", pass)
                        intent.putExtra("pass2", pass2)

                        context.startActivity(intent)
                    }
                ) {
                    Text("Lihat")
                }
            }

            // 🔹 Content
            if (isLoading) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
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

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {

                    ITStatCard(
                        title = "Confirmed",
                        value = confirmed,
                        color = Color(0xFF4CAF50),
                        modifier = Modifier.weight(1f)
                    )

                    ITStatCard(
                        title = "On Process",
                        value = onProcess,
                        color = Color(0xFFFF9800),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun ITStatCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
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