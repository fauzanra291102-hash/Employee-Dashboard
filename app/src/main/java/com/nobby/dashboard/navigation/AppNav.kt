package com.nobby.dashboard.navigation

import LoginScreen
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.nobby.dashboard.ui.screen.AuthGateScreen
import com.nobby.dashboard.ui.screen.ChatAddParticipantScreen
import com.nobby.dashboard.ui.screen.ChatListScreen
import com.nobby.dashboard.ui.screen.ChatManageScreen
import com.nobby.dashboard.ui.screen.ChatParticipantsScreen
import com.nobby.dashboard.ui.screen.ChatScreen
import com.nobby.dashboard.ui.screen.DashboardScreen
import com.nobby.dashboard.ui.screen.IntroScreen
import com.nobby.dashboard.ui.screen.KaryawanListScreen
import com.nobby.dashboard.ui.screen.TrackRoutes
import com.nobby.dashboard.ui.screen.WebViewScreen
import com.nobby.dashboard.ui.trackrecord.AccomplishmentScreen
import com.nobby.dashboard.ui.trackrecord.AssessmentsScreen
import com.nobby.dashboard.ui.trackrecord.CertificateScreen
import com.nobby.dashboard.ui.trackrecord.MisconductScreen

@Composable
fun AppNav(navController: NavHostController) {

    NavHost(
        navController = navController,
        startDestination = "auth_gate"
    ) {

        // 🔐 Cek apakah sudah login / punya session
        composable("auth_gate") {
            AuthGateScreen(navController)
        }

        composable("intro") {
            IntroScreen(navController)
        }

        // 👤 Halaman Login
        composable("login") {
            LoginScreen(navController)
        }

        // 🏠 Dashboard
        composable("dashboard") {
            DashboardScreen(navController)
        }

        // 🌐 WEBVIEW SCREEN
        composable(
            route = "webview?title={title}&url={url}",
            arguments = listOf(
                navArgument("title") { type = NavType.StringType },
                navArgument("url") { type = NavType.StringType }
            )
        ) { backStackEntry ->

            val title = backStackEntry.arguments?.getString("title") ?: ""
            val url = backStackEntry.arguments?.getString("url") ?: ""

            WebViewScreen(
                navController = navController,
                title = title,
                url = url
            )
        }

        composable("misconduct/{nik}") { backStackEntry ->
            MisconductScreen(
                navController = navController,
                nik = backStackEntry.arguments?.getString("nik") ?: ""
            )
        }

        composable("accomplishment/{nik}") { backStackEntry ->
            AccomplishmentScreen(
                navController = navController,
                nik = backStackEntry.arguments?.getString("nik") ?: ""
            )
        }

        composable("certificate/{nik}") { backStackEntry ->
            CertificateScreen(
                navController = navController,
                nik = backStackEntry.arguments?.getString("nik") ?: ""
            )
        }

        composable("assessments/{nik}") { backStackEntry ->
            AssessmentsScreen(
                navController = navController,
                nik = backStackEntry.arguments?.getString("nik") ?: ""
            )
        }

        composable("chat/{nik}") { backStackEntry ->
            ChatListScreen(
                navController,
                nik = backStackEntry.arguments?.getString("nik") ?: ""
            )
        }

        composable("chat_detail/{kodeChat}/{nik}") { backStackEntry ->
            ChatScreen(
                navController = navController,
                nik = backStackEntry.arguments?.getString("nik") ?: "",
                kodeChat = backStackEntry.arguments?.getString("kodeChat") ?: ""
            )
        }

        composable("chat_manage/{kodeChat}/{nik}") { backStackEntry ->
            ChatManageScreen(
                navController = navController,
                nik = backStackEntry.arguments?.getString("nik") ?: "",
                kodeChat = backStackEntry.arguments?.getString("kodeChat") ?: ""
            )
        }

        composable("chat_add_participant/{kodeChat}/{nik}") { backStackEntry ->
            ChatAddParticipantScreen(
                navController = navController,
                kodeChat = backStackEntry.arguments?.getString("kodeChat") ?: "",
                nik = backStackEntry.arguments?.getString("nik") ?: ""
            )
        }

        composable("chat_participants/{kodeChat}") { backStackEntry ->
            val kodeChat = backStackEntry.arguments?.getString("kodeChat") ?: ""
            ChatParticipantsScreen(navController = navController, kodeChat = kodeChat)
        }

        composable("karyawan_list") {
            KaryawanListScreen(navController)
        }
    }
}
