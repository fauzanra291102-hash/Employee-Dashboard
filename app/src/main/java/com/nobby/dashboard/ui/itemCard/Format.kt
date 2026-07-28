package com.nobby.dashboard.ui.itemCard

import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDate(dateString: String?): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val date = parser.parse(dateString ?: "")
        formatter.format(date ?: Date())
    } catch (e: Exception) {
        "-"
    }
}

fun formatRupiah(number: Double): String {
    val format = DecimalFormat("#,###")
    return format.format(number)
}

fun formatTanggal(tgl: String): String {
    return try {
        val input = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val output = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id"))
        output.format(input.parse(tgl)!!)
    } catch (e: Exception) {
        tgl
    }
}

fun formatRupiah2(value: Long): String {
    val format = NumberFormat.getNumberInstance(Locale("in", "ID"))
    return format.format(value)
}

fun formatTTL(tempat: String?, tanggal: String?): String {
    return listOfNotNull(
        tempat?.takeIf { it.isNotBlank() },
        tanggal?.takeIf { it.isNotBlank() }
    ).joinToString(", ").ifBlank { "-" }
}

fun formatDateIndo(dateStr: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val outputFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
        val date = inputFormat.parse(dateStr)
        outputFormat.format(date!!)
    } catch (e: Exception) {
        dateStr
    }
}