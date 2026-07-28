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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.nobby.dashboard.data.remote.ApiClient.api
import com.nobby.dashboard.data.remote.MisconductItem
import com.nobby.dashboard.ui.screen.WhiteCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisconductScreen(
    navController: NavController,
    nik: String
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // ================= STATE =================
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var data by remember { mutableStateOf<List<MisconductItem>>(emptyList()) }

    var search by remember { mutableStateOf("") }
    var selectedItem by remember { mutableStateOf<MisconductItem?>(null) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    // ================= API =================
    fun loadData() {
        scope.launch {
            try {
                loading = true
                error = null
                val res = api.getMisconduct(nik)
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
                item.sanksi.contains(search, true) ||
                item.departemen.contains(search, true)
    }

    // ================= UI =================
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Misconducts") },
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
                        placeholder = { Text("Cari cabang, dept, kronologi, sanksi...") },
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
                            Text("Tidak ada data misconduct")
                        }
                    }
                }

                else -> {
                    // ================= LIST =================
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredData) { item ->
                            MisconductCard(item) {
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
                MisconductDetailSheet(
                    item = selectedItem!!,
                    context = context
                )
            }
        }
    }
}

// ================= CARD =================
@Composable
fun MisconductCard(
    item: MisconductItem,
    onClick: () -> Unit
) {
    val statusText: String
    val statusColor: Color

    when {
        item.sanksi.isNotBlank() -> {
            statusText = "SANKSI"
            statusColor = MaterialTheme.colorScheme.error
        }
        item.potensi_kerugian.isNotBlank() -> {
            statusText = "KERUGIAN"
            statusColor = Color(0xFFFF9800)
        }
        else -> {
            statusText = "NORMAL"
            statusColor = MaterialTheme.colorScheme.primary
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        WhiteCard(padding = 16.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(item.tanggal, fontWeight = FontWeight.Bold)
                    Text(
                        statusText,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text("Cabang: ${item.cabang}")
                Text("Dept: ${item.departemen}")

                Text(
                    item.kronologi,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// ================= DETAIL SHEET =================
@Composable
fun MisconductDetailSheet(
    item: MisconductItem,
    context: android.content.Context
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "Detail Misconduct",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Divider()

        DetailRow("Tanggal", item.tanggal)
        DetailRow("Cabang", item.cabang)
        DetailRow("Departemen", item.departemen)
        DetailRow("Jabatan", item.level)
        DetailRow("Kronologi", item.kronologi)
        DetailRow("Potensi Kerugian", item.potensi_kerugian)
        DetailRow("Sanksi", item.sanksi)
        DetailRow("Pertanggungjawaban", item.pertanggungjawaban)
        DetailRow("Di-update Oleh", item.user_update)
        DetailRow("Tgl Update", item.tgl_update)

        if (!item.path_file.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(item.path_file))
                    context.startActivity(intent)
                }
            ) {
                Text("Buka File Lampiran")
            }
        }
    }
}

// ================= HELPER =================
@Composable
fun DetailRow(
    label: String,
    value: String
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(
            value.ifBlank { "-" },
            fontWeight = FontWeight.Medium
        )
    }
}
