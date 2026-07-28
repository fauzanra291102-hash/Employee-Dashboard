import com.nobby.dashboard.data.remote.ApiClient
import com.nobby.dashboard.data.session.SessionFile
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(navController: NavHostController) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var nik by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var activationCode by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var isSuccess by remember { mutableStateOf(false) }

    val primary = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface

    // 🔥 ANIMATION STATES (REFINED)
    val contentAlpha = remember { Animatable(1f) }
    val contentScale = remember { Animatable(1f) }
    val rippleScale = remember { Animatable(0f) }
    val rippleAlpha = remember { Animatable(0f) }
    val iconScale = remember { Animatable(0.9f) }
    val iconAlpha = remember { Animatable(0f) }
    val buttonScale = remember { Animatable(1f) }

    // 🔥 AUTO LOGIN
    LaunchedEffect(Unit) {
        val session = SessionFile.read(context)
        if (session != null && SessionFile.isSessionValid(context)) {
            SessionFile.updateLastOpen(context)
            navController.navigate("dashboard") {
                popUpTo("login") { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = contentAlpha.value
                    scaleX = contentScale.value
                    scaleY = contentScale.value
                }
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // LOGO
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(primary.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Dashboard,
                    null,
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Nobby Dashboard",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                "Kelola semua dalam satu tempat",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            // CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(10.dp),
                colors = CardDefaults.cardColors(containerColor = surface)
            ) {

                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    Text(
                        "Masuk ke akun",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )

                    OutlinedTextField(
                        value = nik,
                        onValueChange = { nik = it },
                        label = { Text("NIK") },
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    if (passwordVisible)
                                        Icons.Default.Visibility
                                    else
                                        Icons.Default.VisibilityOff,
                                    null
                                )
                            }
                        },
                        visualTransformation =
                            if (passwordVisible) VisualTransformation.None
                            else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = activationCode,
                        onValueChange = { activationCode = it.uppercase() },
                        label = { Text("Kode Aktivasi") },
                        leadingIcon = {
                            Icon(Icons.Default.VpnKey, null)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    errorMessage?.let {
                        Text(
                            it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    // BUTTON
                    Button(
                        onClick = {

                            if (nik.isBlank() || password.isBlank() || activationCode.isBlank()) {
                                errorMessage = "NIK, Password, dan Kode Aktivasi wajib diisi"
                                return@Button
                            }

                            isLoading = true
                            errorMessage = null

                            scope.launch {

                                // subtle press
                                buttonScale.animateTo(0.95f, tween(120))
                                buttonScale.animateTo(1f, tween(160))

                                try {
                                    val response = ApiClient.api.login(nik, password)

                                    if (response.status == "success") {

                                        SessionFile.save(
                                            context,
                                            nik,
                                            response.canBroadcast,
                                            response.aktifBroadcast,
                                            response.departemen,
                                            response.kode_cabang
                                        )

                                        isLoading = false
                                        isSuccess = true
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                                        // 🔥 STEP 1: FADE CONTENT (smooth)
                                        launch {
                                            contentAlpha.animateTo(0f, tween(500))
                                        }

                                        launch {
                                            contentScale.animateTo(0.96f, tween(500))
                                        }

                                        // 🔥 STEP 2: RIPPLE (soft, elegant)
                                        launch {
                                            rippleAlpha.animateTo(1f, tween(300))
                                            rippleScale.animateTo(
                                                18f,
                                                tween(1200, easing = LinearOutSlowInEasing)
                                            )
                                        }

                                        // 🔥 STEP 3: ICON FADE IN (clean)
                                        launch {
                                            delay(250)
                                            iconAlpha.animateTo(1f, tween(400))
                                            iconScale.animateTo(
                                                1f,
                                                spring(
                                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                                    stiffness = Spring.StiffnessLow
                                                )
                                            )
                                        }

                                        delay(1400)

                                        navController.navigate("dashboard") {
                                            popUpTo("login") { inclusive = true }
                                        }

                                    } else {
                                        isLoading = false
                                        errorMessage = response.message
                                    }

                                } catch (e: Exception) {
                                    isLoading = false
                                    errorMessage = "Gagal terhubung ke server"
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .graphicsLayer {
                                scaleX = buttonScale.value
                                scaleY = buttonScale.value
                            },
                        enabled = !isLoading && !isSuccess,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        when {
                            isLoading -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            }

                            isSuccess -> {
                                Icon(Icons.Default.Check, null, tint = Color.White)
                            }

                            else -> {
                                Text("Masuk", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        if (isSuccess) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                // soft expanding background
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .graphicsLayer {
                            scaleX = rippleScale.value
                            scaleY = rippleScale.value
                            alpha = rippleAlpha.value
                        }
                        .background(primary.copy(alpha = 0.9f), CircleShape)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        alpha = iconAlpha.value
                    }
                ) {

                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .size(64.dp)
                            .graphicsLayer {
                                scaleX = iconScale.value
                                scaleY = iconScale.value
                            }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        "Login berhasil",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}