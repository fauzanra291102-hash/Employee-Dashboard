package com.nobby.dashboard

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.nobby.dashboard.navigation.AppNav

@Composable
fun NobbyApp() {
    MaterialTheme {
        val navController = rememberNavController()
        AppNav(navController)
    }
}