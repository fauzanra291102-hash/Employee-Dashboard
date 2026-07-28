package com.nobby.dashboard.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.nobby.dashboard.data.remote.ApiClient
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatManageScreen(
    navController: NavHostController,
    nik: String,
    kodeChat: String
) {
    var chatName by remember { mutableStateOf("") }
    var showEditDialog by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    var isClosing by remember { mutableStateOf(false) }
    var showCloseDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    suspend fun saveChatTitle(
        kodeChat: String,
        newTitle: String,
        nik: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val response = ApiClient.api.updateChatTitle(
                kodeChat = kodeChat,
                judul = newTitle,
                userUpdate = nik
            )
            if (response.status == "success") onSuccess() else onError(response.message)
        } catch (e: Exception) {
            onError("Tidak dapat terhubung ke server")
        }
    }

    suspend fun closeChat(
        kodeChat: String,
        nik: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val response = ApiClient.api.closeChat(
                kodeChat = kodeChat,
                nik = nik
            )

            if (response.status == "success") {
                onSuccess()
            } else {
                onError(response.message)
            }
        } catch (e: Exception) {
            onError("Tidak dapat terhubung ke server")
        }
    }

    val actions = listOf(
        ManageAction(
            "Edit Chat",
            "Ubah nama chat",
            Icons.Default.Edit
        ) { showEditDialog = true },

        ManageAction(
            "Tambah Peserta",
            "Undang anggota",
            Icons.Default.PersonAdd
        ) { navController.navigate("chat_add_participant/$kodeChat/$nik") },

        ManageAction(
            "Lihat Peserta",
            "Daftar anggota",
            Icons.Default.Group
        ) { navController.navigate("chat_participants/$kodeChat") }
    )

    Scaffold(
        containerColor = Color(0xFFF2F8F8),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Manage Chat",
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // 🔷 HEADER CARD
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PrimaryColor,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Chat,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "Chat Control Panel",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        "Kode Chat: $kodeChat",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // 🔲 GRID MENU
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(actions) { action ->
                    ManageGridCard(action)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = { showCloseDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = PrimaryColor,
                    containerColor = Color.White
                ),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = SolidColor(PrimaryColor.copy(alpha = 0.4f))
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Lock, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Closed Chat", fontWeight = FontWeight.SemiBold)
            }
        }

        // ✏️ EDIT DIALOG
        if (showEditDialog) {
            AlertDialog(
                onDismissRequest = { showEditDialog = false },
                title = {
                    Text("Edit Nama Chat", fontWeight = FontWeight.Bold)
                },
                text = {
                    OutlinedTextField(
                        value = chatName,
                        onValueChange = { chatName = it },
                        placeholder = { Text("Masukkan nama chat baru") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (chatName.isBlank()) return@TextButton
                            scope.launch {
                                saveChatTitle(
                                    kodeChat, chatName, nik,
                                    onSuccess = { showEditDialog = false },
                                    onError = { println(it) }
                                )
                            }
                        }
                    ) {
                        Text("Simpan", color = PrimaryColor)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditDialog = false }) {
                        Text("Batal")
                    }
                },
                shape = RoundedCornerShape(18.dp),
                containerColor = Color.White
            )
        }

        if (showCloseDialog) {
            AlertDialog(
                onDismissRequest = { showCloseDialog = false },
                title = {
                    Text("Tutup Chat", fontWeight = FontWeight.Bold)
                },
                text = {
                    Text("Chat yang sudah ditutup tidak bisa dikirim pesan lagi. Yakin ingin melanjutkan?")
                },
                confirmButton = {
                    TextButton(
                        enabled = !isClosing,
                        onClick = {
                            scope.launch {
                                isClosing = true
                                closeChat(
                                    kodeChat = kodeChat,
                                    nik = nik,
                                    onSuccess = {
                                        isClosing = false
                                        showCloseDialog = false
                                        navController.popBackStack("chat/$nik", false)
                                    },
                                    onError = {
                                        isClosing = false
                                        errorMessage = it
                                    }
                                )
                            }
                        }
                    ) {
                        if (isClosing) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text("Tutup", color = Color.Red)
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCloseDialog = false }) {
                        Text("Batal")
                    }
                },
                shape = RoundedCornerShape(18.dp),
                containerColor = Color.White
            )
        }
    }
}

// 🔹 DATA MODEL ACTION
data class ManageAction(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val onClick: () -> Unit
)

// 🔹 GRID CARD UI
@Composable
fun ManageGridCard(action: ManageAction) {
    Surface(
        onClick = action.onClick,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 6.dp,
        shadowElevation = 4.dp,
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        PrimaryColor.copy(alpha = 0.15f),
                        RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    action.icon,
                    contentDescription = null,
                    tint = PrimaryColor,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    action.title,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    action.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
