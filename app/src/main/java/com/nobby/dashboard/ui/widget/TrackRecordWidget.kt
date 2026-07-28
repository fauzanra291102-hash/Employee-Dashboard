package com.nobby.dashboard.ui.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.nobby.dashboard.ui.screen.SectionHeader
import com.nobby.dashboard.ui.screen.TrackRoutes
import com.nobby.dashboard.ui.screen.WhiteCard

@Composable
fun TrackRecordWidget(
    nik: String?,
    isLoadingTrack: Boolean,
    misconducts: String,
    accomplishment: String,
    sertifikat: String,
    assessments: String,
    navController: NavHostController
) {
    WhiteCard(padding = 16.dp) {

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            SectionHeader("Track Record Karyawan")

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .padding(top = 8.dp)
            ) {

                item {
                    ActionCardWithCount(
                        "Misconducts",
                        Icons.Default.Warning,
                        count = if (isLoadingTrack) "..." else misconducts
                    ) {
                        if (!nik.isNullOrBlank()) {
                            navController.navigate("${TrackRoutes.Misconduct}/$nik")
                        }
                    }
                }

                item {
                    ActionCardWithCount(
                        "Accomplishment",
                        Icons.Default.EmojiEvents,
                        count = if (isLoadingTrack) "..." else accomplishment
                    ) {
                        if (!nik.isNullOrBlank()) {
                            navController.navigate("${TrackRoutes.Accomplishment}/$nik")
                        }
                    }
                }

                item {
                    ActionCardWithCount(
                        "Certificate",
                        Icons.Default.Badge,
                        count = if (isLoadingTrack) "..." else sertifikat
                    ) {
                        if (!nik.isNullOrBlank()) {
                            navController.navigate("${TrackRoutes.Certificate}/$nik")
                        }
                    }
                }

                item {
                    ActionCardWithCount(
                        "Assessments",
                        Icons.Default.Assessment,
                        count = if (isLoadingTrack) "..." else assessments
                    ) {
                        if (!nik.isNullOrBlank()) {
                            navController.navigate("${TrackRoutes.Assessments}/$nik")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActionCardWithCount(
    title: String,
    icon: ImageVector,
    count: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(50)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = count,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    icon,
                    contentDescription = title,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    title,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
            }
        }
    }
}

