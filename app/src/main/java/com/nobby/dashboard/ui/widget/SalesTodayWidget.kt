package com.nobby.dashboard.ui.widget

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nobby.dashboard.data.remote.SalesCabang2
import com.nobby.dashboard.ui.itemCard.formatRupiah2
import com.nobby.dashboard.ui.screen.WhiteCard

enum class SalesFilter {
    DAILY,
    MONTHLY,
    YEARLY
}

enum class SalesPeriod {
    THIS_MONTH,
    PREVIOUS_MONTH
}

enum class SalesRankingType {
    VALUE,
    NOTA
}

enum class SalesSortType {
    CABANG,
    VALUE,
    TARGET,
    ACHIEVEMENT,
    NOTA
}

@Composable
fun SalesTodayWidget(
    rankingSales: List<SalesCabang2>,
    isLoading: Boolean = false,
    onFilterChanged: (SalesFilter, SalesPeriod) -> Unit
) {
    var filter by remember {
        mutableStateOf(SalesFilter.DAILY)
    }

    var period by remember {
        mutableStateOf(SalesPeriod.THIS_MONTH)
    }

    var rankingType by remember {
        mutableStateOf(SalesRankingType.VALUE)
    }

    var showAll by remember {
        mutableStateOf(false)
    }

    var showTop5 by rememberSaveable { mutableStateOf(false) }
    var showBottom5 by rememberSaveable { mutableStateOf(false) }

    var sortType by rememberSaveable { mutableStateOf(SalesSortType.VALUE) }
    var ascending by rememberSaveable { mutableStateOf(false) }

    val data = remember(rankingSales) {
        rankingSales
    }

    val sortedData = remember(data, sortType, ascending) {
        when (sortType) {
            SalesSortType.CABANG ->
                if (ascending)
                    data.sortedBy { it.namaCabang }
                else
                    data.sortedByDescending { it.namaCabang }

            SalesSortType.VALUE ->
                if (ascending)
                    data.sortedBy { it.totalSales }
                else
                    data.sortedByDescending { it.totalSales }

            SalesSortType.NOTA ->
                if (ascending)
                    data.sortedBy { it.totalNota }
                else
                    data.sortedByDescending { it.totalNota }

            SalesSortType.TARGET ->
                if (ascending)
                    data.sortedBy { it.targetSales }
                else
                    data.sortedByDescending { it.targetSales }

            SalesSortType.ACHIEVEMENT ->
                if (ascending)
                    data.sortedBy { it.achievement }
                else
                    data.sortedByDescending { it.achievement }
        }
    }

    val totalSales = data.sumOf { it.totalSales }

    val totalNota = data.sumOf { it.totalNota.toLong() }

    val totalTarget = data.sumOf { it.targetSales }

    val totalAchievement =
        if (totalTarget == 0L)
            0.0
        else
            ((totalSales.toDouble() / totalTarget.toDouble()) * 100)

    val total =
        if (rankingType == SalesRankingType.VALUE)
            totalSales
        else
            totalNota

    WhiteCard(padding = 18.dp) {

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@WhiteCard
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    Icons.Default.ShowChart,
                    null,
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.width(10.dp))

                Column {

                    Text(
                        "Ranking Sales",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Per Cabang",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .3f))
                    .padding(4.dp)
            ) {

                listOf(
                    "Harian" to SalesFilter.DAILY,
                    "Bulanan" to SalesFilter.MONTHLY,
                    "Tahunan" to SalesFilter.YEARLY
                ).forEach { (title, value) ->

                    val selected = filter == value

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected)
                                    MaterialTheme.colorScheme.primary
                                else
                                    Color.Transparent
                            )
                            .clickable {
                                filter = value
                                onFilterChanged(filter, period)
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            title,
                            color = if (selected)
                                Color.White
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )

                    }

                }

            }

            Text(
                "Periode",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    .padding(3.dp)
            ) {

                listOf(
                    "On Going" to SalesPeriod.THIS_MONTH,
                    "Previous" to SalesPeriod.PREVIOUS_MONTH
                ).forEach { (title, value) ->

                    val selected = period == value

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (selected)
                                    MaterialTheme.colorScheme.primary
                                else
                                    Color.Transparent
                            )
                            .clickable {
                                period = value
                                onFilterChanged(filter, period)
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = title,
                            color = if (selected)
                                Color.White
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )

                    }
                }
            }

            Text(
                "Kategori",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    .padding(3.dp)
            ) {

                listOf(
                    "Value" to SalesRankingType.VALUE,
                    "Nota" to SalesRankingType.NOTA
                ).forEach { (title, value) ->

                    val selected = rankingType == value

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (selected)
                                    MaterialTheme.colorScheme.primary
                                else
                                    Color.Transparent
                            )
                            .clickable {
                                rankingType = value
                            }
                            .padding(vertical = 7.dp), // sebelumnya 10.dp
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = title,
                            color = if (selected)
                                Color.White
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )

                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = .08f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp)
            ) {

                if (rankingType == SalesRankingType.VALUE) {

                    if (filter == SalesFilter.DAILY) {

                        Text(
                            "Total Sales",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            "Rp ${formatRupiah2(totalSales)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.primary
                        )

                    } else {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            Column {

                                Text(
                                    "Total Sales",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    "Rp ${formatRupiah2(totalSales)}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )

                            }

                            Column(
                                horizontalAlignment = Alignment.End
                            ) {

                                Text(
                                    "Target",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    "Rp ${formatRupiah2(totalTarget)}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                )

                            }

                        }

                        Spacer(Modifier.height(12.dp))

                        val progressColor =
                            if (totalAchievement >= 100)
                                Color(0xFF4CAF50)
                            else
                                Color(0xFFFF9800)

                        LinearProgressIndicator(
                            progress = {
                                (totalAchievement / 100f)
                                    .toFloat()
                                    .coerceIn(0f, 1f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = progressColor,
                            trackColor = Color(0xFFE0E0E0)
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "Achievement ${String.format("%.2f", totalAchievement)}%",
                            fontWeight = FontWeight.SemiBold,
                            color =
                                if (totalAchievement >= 100)
                                    Color(0xFF2E7D32)
                                else
                                    MaterialTheme.colorScheme.primary
                        )

                    }

                } else {

                    Text(
                        "Total Nota",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        totalNota.toString(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                }

            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showTop5 = !showTop5 }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "🏆 Top 5",
                    fontWeight = FontWeight.Bold
                )

                Icon(
                    imageVector = if (showTop5)
                        Icons.Default.KeyboardArrowUp
                    else
                        Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(showTop5) {
                Column {

                    data.take(5).forEachIndexed { index, item ->

                        TopSalesItemModern(
                            item = item,
                            rank = index + 1,
                            rankingType = rankingType,
                            filter = filter
                        )

                        if (index != 4) {
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showBottom5 = !showBottom5 }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "📉 Bottom 5",
                    fontWeight = FontWeight.Bold
                )

                Icon(
                    imageVector = if (showBottom5)
                        Icons.Default.KeyboardArrowUp
                    else
                        Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(showBottom5) {
                Column {

                    data.takeLast(5).forEachIndexed { index, item ->

                        TopSalesItemModern(
                            item = item,
                            rank = index + 1,
                            rankingType = rankingType,
                            filter = filter
                        )

                        if (index != 4) {
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                }
            }

            TextButton(
                onClick = {
                    showAll = !showAll
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {

                Text(
                    if (showAll) "Tutup"
                    else "Lihat Semua"
                )

            }

            AnimatedVisibility(showAll) {

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        // Cabang
                        SortHeader(
                            text = "Cabang",
                            modifier = Modifier.weight(1.5f),
                            selected = sortType == SalesSortType.CABANG,
                            ascending = ascending
                        ) {
                            ascending =
                                if (sortType == SalesSortType.CABANG) !ascending else true
                            sortType = SalesSortType.CABANG
                        }

                        // Sales
                        SortHeader(
                            text = "Sales",
                            modifier = Modifier.weight(1f),
                            selected = sortType == SalesSortType.VALUE,
                            ascending = ascending
                        ) {
                            ascending =
                                if (sortType == SalesSortType.VALUE) !ascending else false
                            sortType = SalesSortType.VALUE
                        }

                        when (filter) {

                            SalesFilter.DAILY -> {

                                SortHeader(
                                    text = "Nota",
                                    modifier = Modifier.weight(.7f),
                                    selected = sortType == SalesSortType.NOTA,
                                    ascending = ascending
                                ) {
                                    ascending =
                                        if (sortType == SalesSortType.NOTA) !ascending else false
                                    sortType = SalesSortType.NOTA
                                }

                            }

                            SalesFilter.MONTHLY,
                            SalesFilter.YEARLY -> {

                                SortHeader(
                                    text = "Target",
                                    modifier = Modifier.weight(1f),
                                    selected = sortType == SalesSortType.TARGET,
                                    ascending = ascending
                                ) {
                                    ascending =
                                        if (sortType == SalesSortType.TARGET) !ascending else false
                                    sortType = SalesSortType.TARGET
                                }

                                SortHeader(
                                    text = "%",
                                    modifier = Modifier.weight(.7f),
                                    selected = sortType == SalesSortType.ACHIEVEMENT,
                                    ascending = ascending
                                ) {
                                    ascending =
                                        if (sortType == SalesSortType.ACHIEVEMENT) !ascending else false
                                    sortType = SalesSortType.ACHIEVEMENT
                                }

                            }

                        }

                    }

                    HorizontalDivider()

                    sortedData.forEach { item ->

                        SalesItem(
                            item = item,
                            filter = filter
                        )

                    }

                }

            }

        }

    }

}

@Composable
fun TopSalesItemModern(
    item: SalesCabang2,
    rank: Int,
    rankingType: SalesRankingType,
    filter: SalesFilter
) {

    val bgColor = when (rank) {
        1 -> Color(0xFFFFF8E1)
        2 -> Color(0xFFF3F4F6)
        3 -> Color(0xFFFFF3E0)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val achievementColor =
        if (item.achievement >= 100)
            Color(0xFF2E7D32)
        else
            Color(0xFFE65100)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(12.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "#$rank",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = item.namaCabang,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )

            }

            when (rankingType) {

                SalesRankingType.VALUE -> {

                    if (filter == SalesFilter.DAILY) {

                        Text(
                            text = "Rp ${formatRupiah2(item.totalSales)}",
                            fontWeight = FontWeight.Bold
                        )

                    } else {

                        Text(
                            text = "${String.format("%.1f", item.achievement)}%",
                            fontWeight = FontWeight.Bold,
                            color = achievementColor
                        )

                    }

                }

                SalesRankingType.NOTA -> {

                    Text(
                        text = "${item.totalNota} Nota",
                        fontWeight = FontWeight.Bold
                    )

                }

            }

        }

        if (
            rankingType == SalesRankingType.VALUE &&
            filter != SalesFilter.DAILY
        ) {

            Spacer(Modifier.height(10.dp))

            val progressColor = if (item.achievement >= 100)
                Color(0xFF4CAF50)
            else
                Color(0xFFFF9800)

            LinearProgressIndicator(
                progress = {
                    (item.achievement / 100f)
                        .toFloat()
                        .coerceAtMost(1f)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = progressColor,
                trackColor = Color(0xFFE0E0E0)
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Column {

                    Text(
                        "Sales",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        "Rp ${formatRupiah2(item.totalSales)}",
                        fontWeight = FontWeight.Bold
                    )

                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {

                    Text(
                        "Target",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        "Rp ${formatRupiah2(item.targetSales)}",
                        fontWeight = FontWeight.Bold
                    )

                }

            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = when {
                    item.selisihTarget > 0 ->
                        "Kurang Rp ${formatRupiah2(item.selisihTarget)} menuju target"

                    item.selisihTarget < 0 ->
                        "Melebihi target Rp ${formatRupiah2(kotlin.math.abs(item.selisihTarget))}"

                    else ->
                        "🎉 Target tercapai"
                },
                style = MaterialTheme.typography.labelSmall,
                color = achievementColor
            )

        }

    }

}

@Composable
fun SalesItem(
    item: SalesCabang2,
    filter: SalesFilter
) {

    val achievementColor = when {
        item.achievement >= 100 -> Color(0xFF2E7D32)
        item.achievement >= 80 -> Color(0xFFF9A825)
        else -> Color(0xFFC62828)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Cabang
        Text(
            text = item.namaCabang,
            modifier = Modifier.weight(1.5f),
            fontSize = 13.sp,
            maxLines = 1
        )

        // Sales
        Text(
            text = formatRupiah2(item.totalSales),
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )

        if (filter == SalesFilter.DAILY) {

            // Nota
            Text(
                text = item.totalNota.toString(),
                modifier = Modifier.weight(.7f),
                textAlign = TextAlign.End,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

        } else {

            // Target
            Text(
                text = formatRupiah2(item.targetSales),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            // Achievement
            Text(
                text =
                    if (item.achievement % 1 == 0.0)
                        "${item.achievement.toInt()}%"
                    else
                        "${String.format("%.1f", item.achievement)}%",
                modifier = Modifier.weight(.7f),
                textAlign = TextAlign.End,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = achievementColor
            )

        }

    }

}

@Composable
fun SortHeader(
    text: String,
    modifier: Modifier = Modifier,
    selected: Boolean,
    ascending: Boolean,
    onClick: () -> Unit
) {

    Row(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {

        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected)
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (selected) {

            Spacer(Modifier.width(2.dp))

            Icon(
                imageVector =
                    if (ascending)
                        Icons.Default.KeyboardArrowUp
                    else
                        Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }

    }

}