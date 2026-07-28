package com.nobby.dashboard.ui.preview

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nobby.dashboard.ui.theme.DashboardPrimary
import androidx.compose.ui.platform.LocalContext

class DocumentPreviewActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val url = intent.getStringExtra("url") ?: ""
        val title = intent.getStringExtra("title") ?: "Preview Dokumen"

        setContent {
            MaterialTheme {
                PreviewScreen(
                    url = url,
                    title = title,
                    onBack = { finish() }
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewScreen(
    url: String,
    title: String,
    onBack: () -> Unit
) {
    var isLoading by remember { mutableStateOf(true) }

    val context = LocalContext.current

    Scaffold(
        topBar = {
            Surface(
                shadowElevation = 8.dp,
                color = DashboardPrimary
            ) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            title,
                            color = Color.White,
                            maxLines = 1
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            // Open in browser
                            val intent = android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse(url)
                            )
                            context.startActivity(intent)
                        }) {
                            Icon(
                                Icons.Default.OpenInBrowser,
                                contentDescription = "Open Browser",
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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F7F9))
        ) {

            AnimatedVisibility(
                visible = isLoading,
                modifier = Modifier.align(Alignment.Center)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = DashboardPrimary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Memuat dokumen...", color = Color.Gray)
                }
            }

            PreviewWebView(
                url = url,
                onPageLoaded = { isLoading = false }
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PreviewWebView(
    url: String,
    onPageLoaded: () -> Unit
) {
    androidx.compose.ui.viewinterop.AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {

                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        onPageLoaded()
                    }
                }

                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true

                    builtInZoomControls = true
                    displayZoomControls = false
                    setSupportZoom(true)

                    loadWithOverviewMode = true
                    useWideViewPort = true
                }

                setInitialScale(0)

                // 🧠 SMART PREVIEW (PDF vs IMAGE)
                if (url.endsWith(".pdf", true)) {
                    loadUrl("https://docs.google.com/gview?embedded=true&url=$url")
                } else {
                    loadUrl(url)
                }
            }
        }
    )
}


