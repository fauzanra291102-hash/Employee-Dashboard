package com.nobby.dashboard.ui.trackrecord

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.nobby.dashboard.data.remote.ApiClient.api
import com.nobby.dashboard.data.remote.AssessmentItem
import com.nobby.dashboard.ui.screen.WhiteCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssessmentsScreen(
    navController: NavController,
    nik: String
) {

    val scope = rememberCoroutineScope()

    // ================= STATE =================
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var data by remember { mutableStateOf<List<AssessmentItem>>(emptyList()) }

    var search by remember { mutableStateOf("") }
    var selectedItem by remember { mutableStateOf<AssessmentItem?>(null) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    // ================= API =================
    fun loadData() {
        scope.launch {
            try {
                loading = true
                error = null
                val res = api.getAssessments(nik)
                if (res.status == "success") {
                    data = res.data
                } else {
                    error = "Gagal memuat data assessment"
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
        item.judul.contains(search, true) ||
                item.cabang.contains(search, true) ||
                item.level.contains(search, true) ||
                item.nilai.contains(search, true)
    }

    // ================= UI =================
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Assessments") },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.popBackStack()
                    }) {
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
                        placeholder = { Text("Cari judul, cabang, level, nilai...") },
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
                            Text("Tidak ada data assessment")
                        }
                    }
                }

                else -> {
                    // ================= LIST =================
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredData) { item ->
                            AssessmentCard(item) {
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
                AssessmentDetailSheet(item = selectedItem!!)
            }
        }
    }
}

// ================= CARD =================
@Composable
fun AssessmentCard(
    item: AssessmentItem,
    onClick: () -> Unit
) {
    WhiteCard(padding = 16.dp) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
        ) {
            Text(item.judul, fontWeight = FontWeight.Bold)

            Text(
                "${item.cabang} • ${item.level}",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                "Tanggal: ${item.tgl_input}",
                style = MaterialTheme.typography.labelSmall
            )

            Text(
                "Nilai: ${item.nilai}",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ================= DETAIL SHEET =================
@Composable
fun AssessmentDetailSheet(item: AssessmentItem) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Detail Assessment",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Divider()

        AssessmentDetailRow("Judul", item.judul)
        AssessmentDetailRow("Cabang", item.cabang)
        AssessmentDetailRow("Level", item.level)
        AssessmentDetailRow("Nilai", item.nilai)
        AssessmentDetailRow("Tanggal Input", item.tgl_input)
        AssessmentDetailRow("Di-update Oleh", item.user_update)
        AssessmentDetailRow("Tanggal Update", item.tgl_update)
    }
}

// ================= REUSABLE ROW =================
@Composable
fun AssessmentDetailRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(value.ifBlank { "-" }, fontWeight = FontWeight.Medium)
    }
}
