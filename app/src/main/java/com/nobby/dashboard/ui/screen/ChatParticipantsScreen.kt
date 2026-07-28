package com.nobby.dashboard.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.nobby.dashboard.data.session.SessionFile
import com.nobby.dashboard.data.remote.ApiClient
import kotlinx.coroutines.launch

data class ChatParticipant(
    val nik: String,
    val nama: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatParticipantsScreen(
    navController: NavHostController,
    kodeChat: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var participants by remember { mutableStateOf<List<ChatParticipant>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showConfirmDialog by remember { mutableStateOf(false) }
    var selectedParticipant by remember { mutableStateOf<ChatParticipant?>(null) }

    val primaryColor = Color(0xFF199FA0)

    fun loadParticipants() {
        scope.launch {
            try {
                isLoading = true
                errorMessage = null

                val response = ApiClient.api.getChatPeserta(kodeChat)
                if (response.status == "success") {
                    participants = response.data.map {
                        ChatParticipant(
                            nik = it.nik ?: "",
                            nama = it.nama ?: "Tanpa Nama"
                        )
                    }
                } else {
                    errorMessage = "Gagal memuat peserta"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage = "Tidak dapat terhubung ke server"
            } finally {
                isLoading = false
            }
        }
    }

    suspend fun removeParticipant(nik: String) {
        try {
            isLoading = true
            errorMessage = null

            val session = SessionFile.read(context)
            val userInput = session?.first ?: ""

            if (userInput.isBlank()) {
                errorMessage = "Session login tidak ditemukan"
                return
            }

            val response = ApiClient.api.removeChatParticipant(
                kodeChat = kodeChat,
                nik = nik,
                userInput = userInput
            )

            if (response.status == "success") {
                participants = participants.filterNot { it.nik == nik }
            } else {
                errorMessage = response.message
            }
        } catch (e: Exception) {
            e.printStackTrace()
            errorMessage = "Gagal mengeluarkan peserta"
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(kodeChat) {
        loadParticipants()
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Peserta Chat",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            "${participants.size} peserta",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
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
                    containerColor = primaryColor
                )
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F7F9))
        ) {

            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(participants, key = { it.nik }) { participant ->
                    ParticipantCard(
                        participant = participant,
                        primaryColor = primaryColor,
                        onRemove = {
                            selectedParticipant = participant
                            showConfirmDialog = true
                        }
                    )
                }
            }

            AnimatedVisibility(
                visible = isLoading,
                modifier = Modifier.align(Alignment.Center)
            ) {
                CircularProgressIndicator(color = primaryColor)
            }

            if (!isLoading && participants.isEmpty()) {
                Text(
                    "Belum ada peserta",
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            errorMessage?.let { msg ->
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                ) {
                    Text(msg)
                }
            }
        }
    }

    if (showConfirmDialog && selectedParticipant != null) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            removeParticipant(selectedParticipant!!.nik)
                            showConfirmDialog = false
                        }
                    }
                ) {
                    Text("Keluarkan", color = primaryColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Batal")
                }
            },
            title = { Text("Konfirmasi") },
            text = {
                Text("Keluarkan ${selectedParticipant!!.nama} dari chat?")
            }
        )
    }
}

@Composable
fun ParticipantCard(
    participant: ChatParticipant,
    primaryColor: Color,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                Icons.Default.Person,
                contentDescription = null,
                tint = primaryColor,
                modifier = Modifier.size(28.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    participant.nama,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "NIK: ${participant.nik}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }

            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Remove",
                    tint = Color.Red
                )
            }
        }
    }
}
