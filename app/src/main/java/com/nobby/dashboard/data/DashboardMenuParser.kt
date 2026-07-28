package com.nobby.dashboard.data.parser

import com.nobby.dashboard.data.remote.ApiClient
import com.nobby.dashboard.data.remote.Division
import com.nobby.dashboard.data.remote.MenuItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

private const val MENU_FILE = "dashboard_menu.dat"

suspend fun parseDashboardDat(): List<Division> = withContext(Dispatchers.IO) {
    val divisions = mutableListOf<Division>()

    val fullUrl = ApiClient.BASE_URL + MENU_FILE
    val lines = URL(fullUrl)
        .readText()
        .lines()

    var currentDivision: String? = null
    val currentMenus = mutableListOf<MenuItem>()

    for (line in lines) {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) continue

        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            currentDivision?.let {
                divisions.add(
                    Division(it, currentMenus.toList())
                )
                currentMenus.clear()
            }
            currentDivision = trimmed
                .removePrefix("[")
                .removeSuffix("]")
        } else {
            val parts = trimmed.split("|")
            if (parts.size == 2) {
                currentMenus.add(
                    MenuItem(
                        title = parts[0].trim(),
                        url = parts[1].trim()
                    )
                )
            }
        }
    }

    currentDivision?.let {
        divisions.add(
            Division(it, currentMenus.toList())
        )
    }

    divisions
}