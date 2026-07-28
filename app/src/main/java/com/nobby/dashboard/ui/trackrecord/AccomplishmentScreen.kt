package com.nobby.dashboard.ui.trackrecord

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.nobby.dashboard.data.remote.AccomplishmentItem
import com.nobby.dashboard.data.remote.ApiClient.api
import com.nobby.dashboard.ui.screen.WhiteCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccomplishmentScreen(
    navController: NavController,
    nik: String
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // ================= STATE =================
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var data by remember { mutableStateOf<List<AccomplishmentItem>>(emptyList()) }

    var search by remember { mutableStateOf("") }
    var selectedItem by remember { mutableStateOf<AccomplishmentItem?>(null) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    // ================= API =================
    fun loadData() {
        scope.launch {
            try {
                loading = true
                error = null
                val res = api.getAccomplishment(nik)
                if (res.status == "success") {
                    data = res.data
                } else {
                    error = "Gagal memuat data"
                }
            } catch (e: Exception) {
                error = e.localizedMessage
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(nik) {
        loadData()
    }

    // ================= FILTER =================
    val filteredData = data.filter { item ->
        item.kronologi.contains(search, true) ||
                item.cabang.contains(search, true) ||
                item.reward.contains(search, true) ||
                item.departemen.contains(search, true)
    }

    // ================= UI =================
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Accomplishments") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {

            // ================= HEADER =================
            WhiteCard(padding = 16.dp) {
                Column {
                    Text("NIK", style = MaterialTheme.typography.labelSmall)
                    Text(nik, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(12.dp))

            // ================= SEARCH =================
            WhiteCard(padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, null)
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Cari cabang, dept, kronologi, reward...") },
                        singleLine = true
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // ================= STATUS =================
            when {
                loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                error != null -> {
                    WhiteCard(padding = 16.dp) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(error!!, color = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = { loadData() }) {
                                Text("Retry")
                            }
                        }
                    }
                }

                filteredData.isEmpty() -> {
                    WhiteCard(padding = 16.dp) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Tidak ada data accomplishment")
                        }
                    }
                }

                else -> {
                    // ================= LIST =================
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredData) { item ->
                            AccomplishmentCard(item) {
                                selectedItem = item
                            }
                        }
                    }
                }
            }
        }

        // ================= BOTTOM SHEET =================
        if (selectedItem != null) {
            ModalBottomSheet(
                onDismissRequest = { selectedItem = null },
                sheetState = sheetState
            ) {
                AccomplishmentDetailSheet(
                    item = selectedItem!!,
                    context = context
                )
            }
        }
    }
}

// ================= CARD =================
@Composable
fun AccomplishmentCard(
    item: AccomplishmentItem,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier.clickable { onClick() }
    ) {
        WhiteCard(padding = 16.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(item.tanggal, style = MaterialTheme.typography.labelSmall)
                    Text(item.departemen, style = MaterialTheme.typography.labelSmall)
                }

                Text(
                    item.kronologi,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.SemiBold
                )

                if (item.reward.isNotBlank()) {
                    Text(
                        "Reward: ${item.reward}",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    "Cabang: ${item.cabang}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// ================= DETAIL SHEET =================
@Composable
fun AccomplishmentDetailSheet(
    item: AccomplishmentItem,
    context: android.content.Context
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text("Detail Accomplishment", style = MaterialTheme.typography.titleMedium)

        AccomplishmentDetailRow("Tanggal", item.tanggal)
        AccomplishmentDetailRow("Cabang", item.cabang)
        AccomplishmentDetailRow("Departemen", item.departemen)
        AccomplishmentDetailRow("Level", item.level)
        AccomplishmentDetailRow("Kronologi", item.kronologi)
        AccomplishmentDetailRow("Reward", item.reward)
        AccomplishmentDetailRow("Di-update oleh", item.user_update)
        AccomplishmentDetailRow("Tgl Update", item.tgl_update)

        if (!item.path_file.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(item.path_file))
                    context.startActivity(intent)
                }
            ) {
                Text("Buka File")
            }
        }
    }
}

// ================= REUSABLE =================
@Composable
fun AccomplishmentDetailRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(value, fontWeight = FontWeight.Medium)
    }
}
