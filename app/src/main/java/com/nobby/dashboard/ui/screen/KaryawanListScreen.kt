package com.nobby.dashboard.ui.screen

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.nobby.dashboard.data.remote.ApiClient
import com.nobby.dashboard.data.remote.KaryawanListItem
import com.nobby.dashboard.ui.theme.DashboardPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KaryawanListScreen(
    navController: NavHostController
) {
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    var allEmployees by remember { mutableStateOf<List<KaryawanListItem>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }

    val background = MaterialTheme.colorScheme.background

    suspend fun fetchEmployees() {
        try {
            isLoading = true
            error = null

            val res = ApiClient.api.getKaryawanList()

            if (res.status == "success") {
                allEmployees = res.data
            } else {
                error = "Gagal memuat data karyawan"
                allEmployees = emptyList()
            }
        } catch (e: Exception) {
            Log.e("EMP", "Fetch error", e)
            error = "Tidak bisa terhubung ke server"
            allEmployees = emptyList()
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        fetchEmployees()
    }

    val filteredEmployees = remember(searchQuery, allEmployees) {
        if (searchQuery.isBlank()) allEmployees
        else allEmployees.filter {
            it.nama.contains(searchQuery, true) ||
                    it.nik.contains(searchQuery, true)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Daftar Karyawan",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = PrimaryColor
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DashboardPrimary.copy(alpha = 0.05f),
                            background
                        )
                    )
                )
        ) {

            // 🔍 SEARCH
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(6.dp),
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, null, tint = DashboardPrimary)
                    Spacer(modifier = Modifier.width(8.dp))

                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Cari nama atau NIK...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = DashboardPrimary)
                    }
                }

                error != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(error!!, color = MaterialTheme.colorScheme.error)
                    }
                }

                filteredEmployees.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Tidak ada karyawan ditemukan")
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 32.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredEmployees) { emp ->
                            EmployeeRow(emp) {
                                navController.navigate("karyawan_detail/${emp.nik}")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmployeeRow(
    karyawan: KaryawanListItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DashboardPrimary.copy(alpha = 0.15f),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = DashboardPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    karyawan.nama,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "NIK: ${karyawan.nik}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                karyawan.departemen,
                style = MaterialTheme.typography.labelMedium,
                color = DashboardPrimary
            )
        }
    }
}
