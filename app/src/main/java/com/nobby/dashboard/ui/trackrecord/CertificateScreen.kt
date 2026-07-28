package com.nobby.dashboard.ui.trackrecord

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.nobby.dashboard.data.remote.ApiClient.api
import com.nobby.dashboard.data.remote.SertifikatItem
import com.nobby.dashboard.ui.screen.WhiteCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CertificateScreen(
    navController: NavController,
    nik: String
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // ================= STATE =================
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var data by remember { mutableStateOf<List<SertifikatItem>>(emptyList()) }

    var search by remember { mutableStateOf("") }
    var selectedItem by remember { mutableStateOf<SertifikatItem?>(null) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    // ================= API =================
    fun loadData() {
        scope.launch {
            try {
                loading = true
                error = null
                val res = api.getSertifikat(nik)
                if (res.status == "success") {
                    data = res.data
                } else {
                    error = "Gagal memuat data sertifikat"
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
        item.deskripsi.contains(search, true) ||
                item.user_update.contains(search, true)
    }

    // ================= UI =================
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Certificates") },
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
                        placeholder = { Text("Cari deskripsi atau user update...") },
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
                            Text("Tidak ada sertifikat")
                        }
                    }
                }

                else -> {
                    // ================= LIST =================
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredData) { item ->
                            Box(
                                modifier = Modifier.clickable {
                                    selectedItem = item
                                }
                            ) {
                                CertificateCard(item)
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
                CertificateDetailSheet(
                    item = selectedItem!!,
                    context = context
                )
            }
        }
    }
}

// ================= CARD =================
@Composable
fun CertificateCard(item: SertifikatItem) {
    WhiteCard(padding = 16.dp) {
        Column {
            Text(
                text = item.deskripsi,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )

            Spacer(Modifier.height(8.dp))

            CertDetailRow("Tanggal Sertifikat", item.tgl_sertifikat)
            CertDetailRow("Di-update oleh", item.user_update)
        }
    }
}

// ================= DETAIL SHEET =================
@Composable
fun CertificateDetailSheet(
    item: SertifikatItem,
    context: android.content.Context
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    ) {

        Text(
            "Detail Sertifikat",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        CertDetailRow("Tanggal Sertifikat", item.tgl_sertifikat)
        CertDetailRow("Deskripsi", item.deskripsi)
        CertDetailRow("Di-update oleh", item.user_update)
        CertDetailRow("Tgl Update", item.tgl_update)

        Spacer(Modifier.height(16.dp))

        if (!item.gambar.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(item.gambar)
                        )
                        context.startActivity(intent)
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Image, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Buka Sertifikat",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ================= SAFE DETAIL ROW =================
@Composable
fun CertDetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(value, fontWeight = FontWeight.Medium)
    }
}
