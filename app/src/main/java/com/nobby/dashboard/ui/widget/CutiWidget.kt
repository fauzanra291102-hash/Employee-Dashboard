package com.nobby.dashboard.ui.widget

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.HolidayVillage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nobby.dashboard.ui.screen.LeaveMode
import com.nobby.dashboard.ui.screen.SectionHeader
import com.nobby.dashboard.ui.screen.WhiteCard

@Composable
fun CutiWidget(
    leaveMode: LeaveMode,
    leaveData: List<Pair<String, String>>,
    isLoading: Boolean,
    onSwitchMode: () -> Unit
) {

    WhiteCard(padding = 16.dp) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // 🔁 Header (switch CUTI / HLT)
            LeaveHeader(
                mode = leaveMode,
                onSwitch = onSwitchMode
            )

            // 📊 Grid data cuti
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.height(250.dp)
            ) {

                items(leaveData.size) { index ->

                    CutiInfoCard(
                        title = leaveData[index].first,
                        value = if (isLoading) "..." else leaveData[index].second,
                        icon = if (leaveMode == LeaveMode.CUTI)
                            Icons.Default.EventNote
                        else
                            Icons.Default.HolidayVillage
                    )
                }
            }
        }
    }
}

@Composable
fun LeaveHeader(
    mode: LeaveMode,
    onSwitch: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SectionHeader(
            if (mode == LeaveMode.CUTI) "Informasi Cuti" else "Informasi HLT"
        )

        Spacer(modifier = Modifier.weight(1f))

        OutlinedButton(
            onClick = onSwitch,
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(
                if (mode == LeaveMode.CUTI) "HLT" else "CUTI",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun CutiInfoCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
            .then(
                if (onClick != null) Modifier.clickable { onClick() } else Modifier
            ),
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 2.dp,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, contentDescription = null)
            Column {
                Text(
                    title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}