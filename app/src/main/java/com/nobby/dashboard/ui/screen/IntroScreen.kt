package com.nobby.dashboard.ui.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.nobby.dashboard.data.pref.AuthPref
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.nobby.dashboard.R

@Composable
fun IntroScreen(navController: NavHostController) {

    val context = LocalContext.current

    var isLoggedIn by remember { mutableStateOf(false) }
    var userName by remember { mutableStateOf("") }

    // 🔥 Animations
    val logoScale = remember { Animatable(0.6f) }
    val logoOffset = remember { Animatable(100f) }
    val contentAlpha = remember { Animatable(0f) }

    // 🔥 Floating effect (infinite)
    val infinite = rememberInfiniteTransition(label = "")
    val floatY by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = ""
    )

    // 🔥 Background animation
    val bgAnim by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = ""
    )

    LaunchedEffect(Unit) {

        val kodeAkun = AuthPref.getKodeAkun(context)

        if (kodeAkun != null && !AuthPref.isLoginExpired(context)) {
            isLoggedIn = true
            userName = AuthPref.getNama(context) ?: "User"
        }

        // 🔥 SEQUENCE ANIMATION (biar cinematic)
        launch {
            logoScale.animateTo(
                1f,
                animationSpec = tween(800, easing = FastOutSlowInEasing)
            )
        }

        launch {
            logoOffset.animateTo(
                0f,
                animationSpec = tween(800, easing = FastOutSlowInEasing)
            )
        }

        delay(500)

        contentAlpha.animateTo(
            1f,
            animationSpec = tween(700)
        )

        delay(2000)

        // 🔥 Navigate
        if (isLoggedIn) {
            navController.navigate("dashboard") {
                popUpTo("intro") { inclusive = true }
            }
        } else {
            AuthPref.logout(context)
            navController.navigate("login") {
                popUpTo("intro") { inclusive = true }
            }
        }
    }

    // =========================
    // UI
    // =========================
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f * (0.5f + bgAnim)),
                        MaterialTheme.colorScheme.background
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // 🔥 GLOW BACKGROUND (biar premium)
            Box(
                contentAlignment = Alignment.Center
            ) {

                Box(
                    modifier = Modifier
                        .size(260.dp)
                        .graphicsLayer {
                            alpha = 0.25f
                            scaleX = 1.2f + (bgAnim * 0.1f)
                            scaleY = 1.2f + (bgAnim * 0.1f)
                        }
                        .blur(60.dp)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                            shape = CircleShape
                        )
                )

                // 🔥 LOGO
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                            translationY = logoOffset.value + floatY
                        }
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logonobby),
                        contentDescription = "Logo Nobby",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .aspectRatio(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 🔥 TEXT AREA
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = contentAlpha.value
                }
            ) {

                if (isLoggedIn) {

                    Text(
                        "Welcome Back 👋",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        userName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        "Ready to continue your work 🚀",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                } else {

                    Text(
                        "Nobby Dashboard",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        "All in one dashboard experience",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // 🔥 MODERN LOADING (lebih halus)
                CircularProgressIndicator(
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}