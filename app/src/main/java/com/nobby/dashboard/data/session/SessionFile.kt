package com.nobby.dashboard.data.session

import android.content.Context
import android.util.Base64
import java.io.File

object SessionFile {

    private const val FILE_NAME = "session.nobby"
    private const val TIME_FILE = "session_time.nobby"

    private const val TWO_MONTHS_MS = 60L * 24 * 60 * 60 * 1000 // 60 hari

    data class Quintuple<A, B, C, D, E>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D,
        val fifth: E
    )

    // =====================
    // EXISTING METHOD (AMAN)
    // =====================
    fun save(
        context: Context,
        nik: String,
        canBroadcast: String,
        aktifBroadcast: String,
        departemen: String,
        kodeCabang: String
    ) {
        val data = "$nik|$canBroadcast|$aktifBroadcast|$departemen|$kodeCabang"

        val encoded = Base64.encodeToString(
            data.toByteArray(),
            Base64.NO_WRAP
        )

        File(context.filesDir, FILE_NAME).writeText(encoded)

        updateLastOpen(context)
    }

    fun read(context: Context): Quintuple<String, String, String, String, String>? {
        return try {
            val file = File(context.filesDir, FILE_NAME)
            if (!file.exists()) return null

            val encoded = file.readText()
            val decoded = String(Base64.decode(encoded, Base64.DEFAULT))

            val parts = decoded.split("|")

            when (parts.size) {
                // Session lama: nik
                1 -> Quintuple(
                    parts[0],
                    "N",
                    "N",
                    "",
                    ""
                )

                // Session lama: nik | canBroadcast
                2 -> Quintuple(
                    parts[0],
                    parts[1],
                    "N",
                    "",
                    ""
                )

                // Session lama: nik | canBroadcast | aktifBroadcast
                3 -> Quintuple(
                    parts[0],
                    parts[1],
                    parts[2],
                    "",
                    ""
                )

                // Session lama: nik | canBroadcast | aktifBroadcast | departemen
                4 -> Quintuple(
                    parts[0],
                    parts[1],
                    parts[2],
                    parts[3],
                    ""
                )

                // Session baru: nik | canBroadcast | aktifBroadcast | departemen | kodeCabang
                5 -> Quintuple(
                    parts[0],
                    parts[1],
                    parts[2],
                    parts[3],
                    parts[4]
                )

                else -> null
            }

        } catch (e: Exception) {
            null
        }
    }

    fun clear(context: Context) {
        File(context.filesDir, FILE_NAME).delete()
        File(context.filesDir, TIME_FILE).delete()
    }

    // =====================
    // 🔥 METHOD BARU
    // =====================

    fun updateLastOpen(context: Context) {
        val timeFile = File(context.filesDir, TIME_FILE)
        timeFile.writeText(System.currentTimeMillis().toString())
    }

    fun isSessionValid(context: Context): Boolean {
        val session = read(context) ?: return false

        val timeFile = File(context.filesDir, TIME_FILE)
        if (!timeFile.exists()) return false

        val lastOpen = timeFile.readText().toLongOrNull() ?: return false
        val now = System.currentTimeMillis()

        val isValid = (now - lastOpen) <= TWO_MONTHS_MS

        if (!isValid) {
            clear(context)
        }

        return isValid
    }
}
