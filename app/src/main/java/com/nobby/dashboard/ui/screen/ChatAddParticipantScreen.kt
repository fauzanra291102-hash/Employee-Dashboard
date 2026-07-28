package com.nobby.dashboard.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.nobby.dashboard.data.remote.ApiClient
import kotlinx.coroutines.launch

// =====================
// BRAND COLOR
// =====================
internal val PrimaryColor = Color(0xFF199FA0)
private val SoftBg = Color(0xFFF2FBFA)

// =====================
// DATA MODEL
// =====================
data class SelectableUser(
    val nik: String,
    val name: String,
    val selected: Boolean = false
)

enum class ParticipantType {
    KARYAWAN,
    CABANG
}

// =====================
// TEXT FIELD STYLE
// =====================
@Composable
fun whiteTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PrimaryColor,
    unfocusedBorderColor = Color.LightGray,
    focusedLabelColor = PrimaryColor,
    unfocusedLabelColor = Color.Gray,
    cursorColor = PrimaryColor,
    focusedTextColor = Color.Black,
    unfocusedTextColor = Color.Black,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White
)

// =====================
// MAIN SCREEN
// =====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatAddParticipantScreen(
    navController: NavHostController,
    kodeChat: String,
    nik: String
) {
    val scope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var users by remember { mutableStateOf<List<SelectableUser>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }

    var participantType by remember { mutableStateOf<ParticipantType?>(null) }

    var expandedType by remember { mutableStateOf(false) }
    var expandedSecond by remember { mutableStateOf(false) }

    var selectedCabang by remember { mutableStateOf<String?>(null) }
    var cabangList by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }

    // =====================
    // API LOADERS
    // =====================
    suspend fun loadKaryawanList() {
        try {
            isLoading = true
            errorMessage = null

            val body = ApiClient.api
                .getChatParticipants(nik, "KARYAWAN", "")

            if (body.status == "success") {
                users = body.data.map {
                    SelectableUser(
                        nik = it.nik ?: "",
                        name = it.nama ?: "Tanpa Nama"
                    )
                }
            } else {
                errorMessage = "Gagal memuat karyawan"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            errorMessage = "Tidak dapat terhubung ke server"
        } finally {
            isLoading = false
        }
    }

    suspend fun loadCabangList() {
        try {
            isLoading = true
            errorMessage = null

            val body = ApiClient.api.getCabangList()

            if (body.status == "success") {
                cabangList = body.data.map {
                    it.kode_cabang to it.nama_cabang
                }
            } else {
                errorMessage = "Gagal memuat daftar cabang"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            errorMessage = "Tidak dapat terhubung ke server"
        } finally {
            isLoading = false
        }
    }

    // =====================
    // RELOAD ON TYPE CHANGE
    // =====================
    LaunchedEffect(participantType) {
        users = emptyList()
        searchQuery = ""
        selectedCabang = null

        when (participantType) {
            ParticipantType.KARYAWAN -> loadKaryawanList()
            ParticipantType.CABANG -> loadCabangList()
            else -> {}
        }
    }

    val filteredUsers = users.filter {
        it.name.contains(searchQuery, true) ||
                it.nik.contains(searchQuery, true)
    }

    val selectedCount = users.count { it.selected }

    // =====================
    // UI
    // =====================
    Scaffold(
        containerColor = SoftBg,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Tambah Peserta", fontWeight = FontWeight.Bold, color = Color.White)
                        Text(
                            when {
                                participantType == ParticipantType.KARYAWAN ->
                                    "$selectedCount dipilih"
                                participantType == ParticipantType.CABANG && selectedCabang != null ->
                                    "Semua karyawan akan ditambahkan"
                                else -> "Pilih tipe peserta"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = PrimaryColor
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    scope.launch {
                        try {
                            isLoading = true

                            when (participantType) {
                                ParticipantType.KARYAWAN -> {
                                    val selectedUsers = users.filter { it.selected }
                                    if (selectedUsers.isEmpty()) {
                                        errorMessage = "Pilih minimal 1 karyawan"
                                        return@launch
                                    }

                                    ApiClient.api.addChatParticipants(
                                        kodeChat = kodeChat,
                                        userInput = nik,
                                        type = "KARYAWAN",
                                        nikList = selectedUsers.map { it.nik }
                                    )
                                }

                                ParticipantType.CABANG -> {
                                    if (selectedCabang == null) {
                                        errorMessage = "Pilih cabang terlebih dahulu"
                                        return@launch
                                    }

                                    ApiClient.api.addChatParticipants(
                                        kodeChat = kodeChat,
                                        userInput = nik,
                                        type = "CABANG",
                                        kodeCabang = selectedCabang
                                    )
                                }

                                else -> return@launch
                            }

                            navController.popBackStack()
                        } catch (e: Exception) {
                            e.printStackTrace()
                            errorMessage = "Gagal menambahkan peserta"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                icon = {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                },
                text = {
                    Text("Tambah", color = Color.White, fontWeight = FontWeight.SemiBold)
                },
                containerColor = PrimaryColor,
                elevation = FloatingActionButtonDefaults.elevation(8.dp),
                shape = RoundedCornerShape(18.dp)
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(SoftBg)
        ) {

            // 🔷 TYPE CARD
            Surface(
                shape = RoundedCornerShape(20.dp),
                tonalElevation = 6.dp,
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    Text(
                        "Metode Penambahan",
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryColor
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ExposedDropdownMenuBox(
                        expanded = expandedType,
                        onExpandedChange = { expandedType = !expandedType }
                    ) {
                        OutlinedTextField(
                            value = when (participantType) {
                                ParticipantType.KARYAWAN -> "By Karyawan"
                                ParticipantType.CABANG -> "By Cabang"
                                else -> ""
                            },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Pilih Tipe Peserta") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedType)
                            },
                            colors = whiteTextFieldColors(),
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = expandedType,
                            onDismissRequest = { expandedType = false },
                            containerColor = Color.White
                        ) {
                            DropdownMenuItem(
                                text = { Text("By Karyawan") },
                                onClick = {
                                    participantType = ParticipantType.KARYAWAN
                                    expandedType = false
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("By Cabang") },
                                onClick = {
                                    participantType = ParticipantType.CABANG
                                    expandedType = false
                                }
                            )
                        }
                    }
                }
            }

            // 🏢 CABANG CARD
            if (participantType == ParticipantType.CABANG) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    tonalElevation = 4.dp,
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        Text(
                            "Pilih Cabang",
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryColor
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        ExposedDropdownMenuBox(
                            expanded = expandedSecond,
                            onExpandedChange = { expandedSecond = !expandedSecond }
                        ) {
                            OutlinedTextField(
                                value = cabangList
                                    .firstOrNull { it.first == selectedCabang }
                                    ?.let { "${it.first} - ${it.second}" } ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Cabang") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSecond)
                                },
                                colors = whiteTextFieldColors(),
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )

                            ExposedDropdownMenu(
                                expanded = expandedSecond,
                                onDismissRequest = { expandedSecond = false },
                                containerColor = Color.White
                            ) {
                                cabangList.forEach { (kode, nama) ->
                                    DropdownMenuItem(
                                        text = { Text("$kode - $nama") },
                                        onClick = {
                                            selectedCabang = kode
                                            expandedSecond = false
                                        }
                                    )
                                }
                            }
                        }

                        if (selectedCabang != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Semua karyawan di cabang ini akan otomatis ditambahkan ke chat",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }

            // 🔍 SEARCH
            if (participantType == ParticipantType.KARYAWAN && users.isNotEmpty()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = {
                        Icon(Icons.Default.Search, null, tint = PrimaryColor)
                    },
                    placeholder = { Text("Cari peserta...") },
                    singleLine = true,
                    colors = whiteTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                )
            }

            // =====================
            // LIST AREA
            // =====================
            Box(modifier = Modifier.fillMaxSize()) {

                if (participantType == ParticipantType.KARYAWAN) {
                    LazyColumn(
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredUsers, key = { it.nik }) { user ->
                            SelectableUserItem(user) {
                                users = users.map {
                                    if (it.nik == user.nik) {
                                        it.copy(selected = !it.selected)
                                    } else {
                                        it
                                    }
                                }
                            }
                        }
                    }
                }

                if (participantType == null) {
                    Text(
                        "Pilih metode penambahan peserta terlebih dahulu",
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.Gray
                    )
                }

                if (isLoading) {
                    CircularProgressIndicator(
                        color = PrimaryColor,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                errorMessage?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

// =====================
// USER ITEM
// =====================
@Composable
fun SelectableUserItem(
    user: SelectableUser,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = if (user.selected) 8.dp else 3.dp,
        modifier = Modifier.fillMaxWidth(),
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier.size(52.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            if (user.selected)
                                PrimaryColor
                            else
                                PrimaryColor.copy(alpha = 0.1f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = if (user.selected) Color.White else PrimaryColor
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    user.name,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    "NIK: ${user.nik}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }

            Checkbox(
                checked = user.selected,
                onCheckedChange = { onClick() },
                colors = CheckboxDefaults.colors(
                    checkedColor = PrimaryColor,
                    uncheckedColor = Color.Gray,
                    checkmarkColor = Color.White
                )
            )
        }
    }
}
