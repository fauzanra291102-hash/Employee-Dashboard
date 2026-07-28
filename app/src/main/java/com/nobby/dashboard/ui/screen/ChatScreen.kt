package com.nobby.dashboard.ui.screen

import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.nobby.dashboard.data.remote.ApiClient
import com.nobby.dashboard.data.remote.ChatDetail
import com.nobby.dashboard.data.remote.ChatMessage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    navController: NavHostController,
    nik: String,
    kodeChat: String
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var messageText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var isSending by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var messages by remember { mutableStateOf<List<ChatDetail>>(emptyList()) }

    val listState = rememberLazyListState()
    var firstLoad by remember { mutableStateOf(true) }

    suspend fun loadChatDetail() {
        try {
            if (firstLoad) isLoading = true
            errorMessage = null

            val response = ApiClient.api.getChatDetail(kodeChat)
            if (response.status == "success") {
                messages = response.data
                firstLoad = false
            } else {
                errorMessage = "Gagal memuat chat"
            }
        } catch (e: Exception) {
            errorMessage = "Tidak dapat terhubung ke server"
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(kodeChat) {
        while (true) {
            loadChatDetail()
            delay(5000)
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        containerColor = Color(0xFFF6F9FA),
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                PrimaryColor,
                                PrimaryColor.copy(alpha = 0.8f)
                            )
                        )
                    )
            ) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Nobby Chat",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            Box(modifier = Modifier.weight(1f)) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        ChatBubbleModern(
                            message = msg.toChatMessage(nik)
                        )
                    }
                }

                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = PrimaryColor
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

            ChatInputBarModern(
                text = messageText,
                onTextChange = { messageText = it },
                isSending = isSending,
                onSend = {
                    if (messageText.isNotBlank() && !isSending) {
                        scope.launch {
                            try {
                                isSending = true
                                val response = ApiClient.api.sendChat(
                                    kodeChat = kodeChat,
                                    comment = messageText,
                                    nik = nik
                                )

                                if (response.isSuccessful &&
                                    response.body()?.status == "success"
                                ) {
                                    messageText = ""
                                    delay(300)
                                    loadChatDetail()
                                } else {
                                    errorMessage =
                                        response.body()?.message ?: "Gagal mengirim pesan"
                                }
                            } catch (e: Exception) {
                                errorMessage = "Tidak dapat mengirim pesan"
                            } finally {
                                isSending = false
                            }
                        }
                    }
                }
            )
        }
    }
}

/* =========================
   CHAT BUBBLE MODERN
   ========================= */

@Composable
fun ChatBubbleModern(message: ChatMessage) {
    val context = LocalContext.current
    var showFullImage by remember { mutableStateOf(false) }

    val bubbleColor = if (message.isMe)
        PrimaryColor
    else
        Color.White

    val textColor = if (message.isMe)
        Color.White
    else
        Color.Black

    val alignment = if (message.isMe)
        Alignment.End
    else
        Alignment.Start

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = bubbleColor,
            shadowElevation = 3.dp
        ) {
            Column(modifier = Modifier.padding(12.dp)) {

                message.text?.let {
                    Text(
                        text = it,
                        color = textColor
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                message.imageUrl?.let { url ->
                    val isPdf = url.lowercase().endsWith(".pdf")
                    if (isPdf) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF0F0F0))
                                .clickable {
                                    downloadAndOpenPdf(
                                        context,
                                        url,
                                        message.fileName ?: "file.pdf"
                                    )
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "PDF",
                                tint = Color.Red,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = message.fileName ?: "Download PDF",
                                color = Color.Black
                            )
                        }
                    } else {
                        AsyncImage(
                            model = url,
                            contentDescription = "Image",
                            modifier = Modifier
                                .size(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showFullImage = true },
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                Text(
                    text = message.time,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (message.isMe)
                        Color.White.copy(alpha = 0.7f)
                    else
                        Color.Gray,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }

    if (showFullImage && message.imageUrl != null) {
        Dialog(onDismissRequest = { showFullImage = false }) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable { showFullImage = false },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = message.imageUrl,
                    contentDescription = "Full Image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.9f)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

@Composable
fun ChatInputBarModern(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    isSending: Boolean
) {
    Surface(
        tonalElevation = 6.dp,
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextField(
                value = text,
                onValueChange = onTextChange,
                placeholder = { Text("Ketik pesan...") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(25.dp),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF5F7FA),
                    unfocusedContainerColor = Color(0xFFF5F7FA),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            val scale by animateFloatAsState(
                targetValue = if (isSending) 0.9f else 1f
            )

            FloatingActionButton(
                onClick = { if (!isSending) onSend() },
                modifier = Modifier
                    .size(48.dp)
                    .scale(scale),
                containerColor = PrimaryColor
            ) {
                Crossfade(targetState = isSending) { sending ->
                    if (sending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Icon(Icons.Default.Send, contentDescription = null)
                    }
                }
            }
        }
    }
}

fun ChatDetail.toChatMessage(myNik: String): ChatMessage {
    val imageFullUrl = if (image_path.isNotBlank()) {
        ApiClient.FILE_BASE_URL + image_path
    } else null

    return ChatMessage(
        id = id,
        text = komentar.ifBlank { null },
        imageUrl = imageFullUrl,
        fileName = file_name.ifBlank { null },
        isMe = user_input == myNik,
        time = formatChatTime(tgl_detail)
    )
}

fun formatChatTime(raw: String): String {
    return try {
        val input = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val output = SimpleDateFormat("HH:mm", Locale.getDefault())
        output.format(input.parse(raw)!!)
    } catch (e: Exception) {
        raw
    }
}

/* =========================
   PDF HANDLER
   ========================= */

fun downloadAndOpenPdf(context: Context, url: String, fileName: String) {
    val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)

    if (!file.exists()) {
        val request = DownloadManager.Request(Uri.parse(url))
            .setTitle(fileName)
            .setDescription("Downloading PDF...")
            .setDestinationUri(file.toUri())
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)

        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        dm.enqueue(request)

        Toast.makeText(context, "Downloading PDF...", Toast.LENGTH_SHORT).show()
    } else {
        openPdf(context, file)
    }
}

fun openPdf(context: Context, file: File) {
    val uri: Uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        file
    )

    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/pdf")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No PDF viewer installed", Toast.LENGTH_SHORT).show()
    }
}
