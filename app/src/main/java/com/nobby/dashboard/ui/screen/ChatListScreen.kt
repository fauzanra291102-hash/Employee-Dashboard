package com.nobby.dashboard.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.google.accompanist.placeholder.material.placeholder
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.nobby.dashboard.data.remote.ApiClient
import com.nobby.dashboard.data.remote.ChatHeaderItem
import com.nobby.dashboard.data.remote.ChatItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

private val PageBg = Color(0xFFF6F8F9)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
    navController: NavHostController,
    nik: String
) {
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var chatHeaders by remember { mutableStateOf<List<ChatHeaderItem>>(emptyList()) }

    val scope = rememberCoroutineScope()

    suspend fun loadChats() {
        try {
            isLoading = true
            errorMessage = null

            val response = ApiClient.api.getChatHeaders(nik)

            if (response.status == "success") {
                chatHeaders = response.data
            } else {
                errorMessage = "Gagal memuat daftar chat"
            }

        } catch (e: Exception) {
            errorMessage = "Tidak dapat terhubung ke server"
            e.printStackTrace()
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(nik) {
        while (true) {
            loadChats()
            delay(10_000)
        }
    }

    val swipeState = rememberSwipeRefreshState(isRefreshing = isLoading)

    Scaffold(
        containerColor = PageBg,

        // 🔥 TOPBAR GRADIENT
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                PrimaryColor,
                                PrimaryColor.copy(alpha = 0.7f)
                            )
                        )
                    )
            ) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            "Chats",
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

        SwipeRefresh(
            state = swipeState,
            onRefresh = { scope.launch { loadChats() } },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            Box(modifier = Modifier.fillMaxSize()) {

                if (isLoading && chatHeaders.isEmpty()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        repeat(6) {
                            ShimmerChatItem()
                        }
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {

                    items(chatHeaders, key = { it.id }) { header ->

                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + slideInVertically { it / 2 }
                        ) {
                            ModernChatItem(
                                chat = header.toChatItem(),
                                onOpenChat = {
                                    navController.navigate("chat_detail/${header.id}/$nik")
                                },
                                onManageChat = {
                                    navController.navigate("chat_manage/${header.id}/$nik")
                                }
                            )
                        }
                    }
                }

                // 🔥 EMPTY STATE
                AnimatedVisibility(
                    visible = chatHeaders.isEmpty() && !isLoading && errorMessage == null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {

                        Icon(
                            Icons.Default.ChatBubbleOutline,
                            contentDescription = null,
                            tint = PrimaryColor.copy(alpha = 0.6f),
                            modifier = Modifier.size(48.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            "Belum ada chat",
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 🔥 ERROR STATE
                AnimatedVisibility(
                    visible = errorMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Text(
                        errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun ModernChatItem(
    chat: ChatItem,
    onOpenChat: () -> Unit,
    onManageChat: () -> Unit
) {

    var pressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        label = ""
    )

    // 🔥 RANDOM AVATAR COLOR (STABLE)
    val avatarColor = remember(chat.id) {
        listOf(
            Color(0xFF6C63FF),
            Color(0xFF00C9A7),
            Color(0xFFFF6F91),
            Color(0xFFFFA351),
            Color(0xFF4D96FF)
        ).random()
    }

    // 🔥 AMBIL INISIAL NAMA
    val initial = chat.name
        .trim()
        .split(" ")
        .mapNotNull { it.firstOrNull()?.toString() }
        .take(2)
        .joinToString("")
        .uppercase()

    Surface(
        onClick = {
            pressed = true
            onOpenChat()
        },
        shape = RoundedCornerShape(22.dp),
        tonalElevation = 2.dp,
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        color = Color.White
    ) {

        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // 🔥 AVATAR
            Box(
                modifier = Modifier.size(54.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .border(2.dp, avatarColor.copy(alpha = 0.5f), CircleShape)
                        .background(avatarColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {

                    // 🔥 INISIAL (lebih hidup daripada icon)
                    Text(
                        text = initial,
                        color = avatarColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                if (chat.online) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4CAF50))
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {

                Text(
                    chat.name,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    chat.lastMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = avatarColor.copy(alpha = 0.12f)
            ) {
                Text(
                    chat.time,
                    style = MaterialTheme.typography.labelSmall,
                    color = avatarColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            IconButton(
                onClick = onManageChat,
                modifier = Modifier
                    .size(40.dp)
                    .border(
                        1.dp,
                        avatarColor.copy(alpha = 0.4f),
                        CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = null,
                    tint = avatarColor
                )
            }
        }
    }
}

@Composable
fun ShimmerChatItem() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .placeholder(true)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {

            Box(
                modifier = Modifier
                    .height(14.dp)
                    .fillMaxWidth(0.6f)
                    .placeholder(true)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .height(12.dp)
                    .fillMaxWidth(0.8f)
                    .placeholder(true)
            )
        }
    }
}

fun ChatHeaderItem.toChatItem(): ChatItem {
    return ChatItem(
        id = id,
        name = name.ifBlank { "CHAT" },
        lastMessage = lastMessage ?: "Belum ada pesan",
        time = formatChatTime(time),
        online = false
    )
}

fun formatChatTime(raw: String?): String {
    if (raw.isNullOrBlank()) return ""

    return try {
        val input = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val output = SimpleDateFormat("HH:mm", Locale.getDefault())
        output.format(input.parse(raw)!!)
    } catch (e: Exception) {
        raw
    }
}
