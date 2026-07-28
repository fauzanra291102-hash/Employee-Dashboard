package com.nobby.dashboard.ui.screen

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.nobby.dashboard.data.remote.ApiClient
import com.nobby.dashboard.data.remote.Division
import com.nobby.dashboard.data.remote.Karyawan
import com.nobby.dashboard.data.session.SessionFile
import com.nobby.dashboard.ui.theme.DashboardPrimary
import com.nobby.dashboard.ui.theme.DashboardWhite
import com.nobby.dashboard.web.WebViewActivity
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import com.nobby.dashboard.data.remote.CalendarNote
import kotlinx.coroutines.launch
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material.icons.filled.Chat
import androidx.compose.foundation.lazy.items
import com.nobby.dashboard.data.remote.EmployeeDocument
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import com.nobby.dashboard.data.remote.UpdateWidgetRequest
import com.nobby.dashboard.data.remote.UserWidget
import com.nobby.dashboard.data.remote.Widget
import com.nobby.dashboard.data.remote.WidgetPosition
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import com.nobby.dashboard.data.remote.MarcomSummaryData
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.BeachAccess
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nobby.dashboard.data.remote.AbsensiData
import com.nobby.dashboard.data.remote.AllKaryawan
import com.nobby.dashboard.data.remote.AppSummaryData
import com.nobby.dashboard.data.remote.AttendanceDetail
import com.nobby.dashboard.data.remote.CheckupResponse
import com.nobby.dashboard.data.remote.ElearningData
import com.nobby.dashboard.data.remote.FasrData
import com.nobby.dashboard.data.remote.HrgasrData
import com.nobby.dashboard.data.remote.ProgressData
import com.nobby.dashboard.data.remote.ShippingSummaryData
import com.nobby.dashboard.data.remote.Departemen
import com.nobby.dashboard.data.remote.DevProject
import com.nobby.dashboard.data.remote.EventItem
import com.nobby.dashboard.data.remote.HistToko
import com.nobby.dashboard.data.remote.LeaveItem
import com.nobby.dashboard.data.remote.MasterWidget
import com.nobby.dashboard.data.remote.MeetingItem
import com.nobby.dashboard.data.remote.PaItem
import com.nobby.dashboard.data.remote.RekapAbsensiItem
import com.nobby.dashboard.data.remote.RekapAbsensiItem2
import com.nobby.dashboard.data.remote.RekapAbsensiSummary
import com.nobby.dashboard.data.remote.RekapAbsensiSummary2
import com.nobby.dashboard.data.remote.SalesCabang2
import com.nobby.dashboard.data.remote.TrainingItem
import com.nobby.dashboard.data.remote.WidgetDept
import com.nobby.dashboard.ui.itemCard.AttendanceContent
import com.nobby.dashboard.ui.itemCard.AttendanceDetailCard
import com.nobby.dashboard.ui.itemCard.AttendanceSkeleton
import com.nobby.dashboard.ui.itemCard.AttendanceStatCard
import com.nobby.dashboard.ui.screen.AttendanceStorage.readSyncPasswordFile
import com.nobby.dashboard.ui.screen.AttendanceStorage.saveSyncPasswordFile
import com.nobby.dashboard.ui.widget.AppLauncherWidget
import com.nobby.dashboard.ui.widget.BiodataWidget
import com.nobby.dashboard.ui.widget.CalendarWidget
import com.nobby.dashboard.ui.widget.CheckupAssetWidget
import com.nobby.dashboard.ui.widget.CutiWidget
import com.nobby.dashboard.ui.widget.DevHistoryWidget
import com.nobby.dashboard.ui.widget.DocumentsWidget
import com.nobby.dashboard.ui.widget.ElearningWidget
import com.nobby.dashboard.ui.widget.EventWidget
import com.nobby.dashboard.ui.widget.FasrWidget
import com.nobby.dashboard.ui.widget.HistTokoWidget
import com.nobby.dashboard.ui.widget.HrgasrWidget
import com.nobby.dashboard.ui.widget.ITServiceWidget
import com.nobby.dashboard.ui.widget.LeaveWidget
import com.nobby.dashboard.ui.widget.MarcomSRWidget
import com.nobby.dashboard.ui.widget.MeetingWidget
import com.nobby.dashboard.ui.widget.MenuWidget
import com.nobby.dashboard.ui.widget.PaWidget
import com.nobby.dashboard.ui.widget.ProgressReportWidget
import com.nobby.dashboard.ui.widget.RekapAbsensiWidget
import com.nobby.dashboard.ui.widget.SalesFilter
import com.nobby.dashboard.ui.widget.SalesPeriod
import com.nobby.dashboard.ui.widget.SalesTodayWidget
import com.nobby.dashboard.ui.widget.ShippingWidget
import com.nobby.dashboard.ui.widget.TrackRecordWidget
import com.nobby.dashboard.ui.widget.TrainingWidget
import com.nobby.dashboard.ui.widget.UsersStatWidget


object TrackRoutes {
    const val Misconduct = "misconduct"
    const val Accomplishment = "accomplishment"
    const val Certificate = "certificate"
    const val Assessments = "assessments"
}

object AttendanceStorage {

    private const val PREF_NAME = "attendance_prefs"
    private const val KEY_CHECKIN = "check_in"
    private const val KEY_CHECKOUT = "check_out"
    private const val KEY_DATE = "date"
    private const val PASSWORD_SYNC_FILE = "password_sync.dat"

    fun saveSyncPasswordFile(
        context: Context,
        pass: String,
        pass2: String
    ) {
        val data = """
        pass=$pass
        pass2=$pass2
    """.trimIndent()

        context.openFileOutput(
            PASSWORD_SYNC_FILE,
            Context.MODE_PRIVATE
        ).use {
            it.write(data.toByteArray())
        }
    }

    fun readSyncPasswordFile(context: Context): String? {
        return try {
            context.openFileInput("password_sync.dat")
                .bufferedReader()
                .use { it.readText() }
        } catch (e: Exception) {
            null
        }
    }

    fun getSyncPassword(context: Context): Pair<String, String>? {
        return try {
            val content = readSyncPasswordFile(context) ?: return null

            val map = content.lines()
                .mapNotNull {
                    val parts = it.split("=", limit = 2)
                    if (parts.size == 2) parts[0] to parts[1] else null
                }
                .toMap()

            Pair(
                map["pass"] ?: "",
                map["pass2"] ?: ""
            )
        } catch (e: Exception) {
            null
        }
    }

    fun save(context: Context, checkIn: String?, checkOut: String?) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        prefs.edit()
            .putString(KEY_CHECKIN, checkIn)
            .putString(KEY_CHECKOUT, checkOut)
            .putString(KEY_DATE, today)
            .apply()
    }

    fun load(context: Context): Triple<String?, String?, String?> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

        return Triple(
            prefs.getString(KEY_CHECKIN, null),
            prefs.getString(KEY_CHECKOUT, null),
            prefs.getString(KEY_DATE, null)
        )
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}

data class DocItem(
    val title: String,
    val value: String?
)

enum class LeaveMode { CUTI, HLT }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class,
    ExperimentalLayoutApi::class
)
@Composable
fun DashboardScreen(navController: NavHostController) {

    var divisions by remember { mutableStateOf<List<Division>>(emptyList()) }
    var selectedDivision by remember { mutableStateOf<Division?>(null) }
    var isLoadingMenu by remember { mutableStateOf(true) }
    var menuError by remember { mutableStateOf<String?>(null) }

    var userCount by remember { mutableStateOf("...") }
    var isLoadingUsers by remember { mutableStateOf(true) }

    var misconducts by remember { mutableStateOf("...") }
    var accomplishment by remember { mutableStateOf("...") }
    var sertifikat by remember { mutableStateOf("...") }
    var assessments by remember { mutableStateOf("...") }
    var isLoadingTrack by remember { mutableStateOf(true) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var nik by remember { mutableStateOf<String?>(null) }
    var canBroadcast by remember { mutableStateOf("N") }
    var aktifBroadcast by remember { mutableStateOf("N") }

    var namaUser by remember { mutableStateOf("...") }
    var isLoadingProfile by remember { mutableStateOf(true) }

    var profileData by remember { mutableStateOf<Karyawan?>(null) }

    var isEditMode by remember { mutableStateOf(false) }

    var isLoadingDocs by remember { mutableStateOf(true) }
    var documentData by remember { mutableStateOf<EmployeeDocument?>(null) }
    var docError by remember { mutableStateOf<String?>(null) }

    var cutiTL by remember { mutableStateOf("12") }
    var sisaCutiTL by remember { mutableStateOf("4") }
    var cutiTI by remember { mutableStateOf("12") }
    var sisaCutiTI by remember { mutableStateOf("8") }

    var hltTL by remember { mutableStateOf("6") }
    var sisaHltTL by remember { mutableStateOf("2") }
    var hltTI by remember { mutableStateOf("6") }
    var sisaHltTI by remember { mutableStateOf("5") }

    var isLoadingCutiHlt by remember { mutableStateOf(false) }

    var leaveMode by remember { mutableStateOf(LeaveMode.CUTI) }

    val listState = rememberLazyListState()

    val elevated by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }

    var showAddWidgetModal by remember { mutableStateOf(false) }

    var masterWidgets by remember { mutableStateOf<List<Widget>>(emptyList()) }
    var isLoadingWidgets by remember { mutableStateOf(false) }
    var widgetError by remember { mutableStateOf<String?>(null) }

    var userWidgets by remember { mutableStateOf<List<UserWidget>>(emptyList()) }

    var masterWidgetsNik by remember { mutableStateOf<List<MasterWidget>>(emptyList()) }

    var masterWidgetsManyNik by remember {
        mutableStateOf<List<MasterWidget>>(emptyList())
    }

    var attendanceStatus by remember { mutableStateOf("Belum Absen") }

    var checkInTime by remember { mutableStateOf<String?>(null) }
    var checkOutTime by remember { mutableStateOf<String?>(null) }

    var isLoadingAttendance by remember { mutableStateOf(true) }

    val now = Calendar.getInstance()
    val hour = now.get(Calendar.HOUR_OF_DAY)
    val minute = now.get(Calendar.MINUTE)

    val reminder = when {

        checkInTime == null && (hour > 7 || (hour == 7 && minute >= 45)) ->
            "⚠️ Sudah jam 07:45, jangan lupa absen masuk"

        checkInTime != null && checkOutTime == null && hour >= 17 ->
            "⏰ Jangan lupa absen pulang"

        else -> null
    }

    val (savedCheckIn, savedCheckOut, savedDate) = AttendanceStorage.load(context)

    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    if (savedDate == today) {
        checkInTime = savedCheckIn
        checkOutTime = savedCheckOut

        attendanceStatus = when {
            checkInTime == null -> "Belum Absen"
            checkOutTime == null -> "Sudah Absen Masuk"
            else -> "Selesai"
        }
    } else {
        checkInTime = null
        checkOutTime = null
        attendanceStatus = "Belum Absen"

        AttendanceStorage.clear(context)
    }

    val leaveData = if (leaveMode == LeaveMode.CUTI) {
        listOf(
            "Cuti Tahun Lalu" to cutiTL,
            "Sisa Cuti Tahun Lalu" to sisaCutiTL,
            "Cuti Tahun Ini" to cutiTI,
            "Sisa Cuti Tahun Ini" to sisaCutiTI
        )
    } else {
        listOf(
            "HLT Tahun Lalu" to hltTL,
            "Sisa HLT Tahun Lalu" to sisaHltTL,
            "HLT Tahun Ini" to hltTI,
            "Sisa HLT Tahun Ini" to sisaHltTI
        )
    }

    var confirmedCount by remember { mutableStateOf("...") }
    var onProcessCount by remember { mutableStateOf("...") }
    var isLoadingIT by remember { mutableStateOf(true) }

    var marcomData by remember { mutableStateOf<MarcomSummaryData?>(null) }
    var isLoadingMarcom by remember { mutableStateOf(true) }

    var appData by remember { mutableStateOf<AppSummaryData?>(null) }
    var isLoadingApps by remember { mutableStateOf(true) }

    suspend fun fetchApps() {
        try {
            val res = ApiClient.api.getApps()

            if (res.status == "success") {
                appData = res.data
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoadingApps = false
        }
    }

    suspend fun fetchMarcomSummary() {
        try {
            isLoadingMarcom = true

            val res = ApiClient.api.getMarcomSummary()

            if (res.status == "success") {
                marcomData = res.data
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoadingMarcom = false
        }
    }

    suspend fun fetchITService() {
        try {
            isLoadingIT = true

            val res = ApiClient.api.getITServiceSummary()

            if (res.status == "success") {
                confirmedCount = res.data.confirmed.toString()
                onProcessCount = res.data.onprocess.toString()
            } else {
                confirmedCount = "0"
                onProcessCount = "0"
            }

        } catch (e: Exception) {
            confirmedCount = "!"
            onProcessCount = "!"
            e.printStackTrace()
        } finally {
            isLoadingIT = false
        }
    }

    fun updatePositionToServer(list: List<UserWidget>) {
        coroutineScope.launch {
            try {
                ApiClient.api.updateWidgetPosition(
                    UpdateWidgetRequest(
                        nik = nik!!,
                        widgets = list.mapIndexed { index, widget ->
                            WidgetPosition(
                                id = widget.id,
                                position = index
                            )
                        }
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun moveUp(index: Int) {
        if (index == 0) return

        val newList = userWidgets.toMutableList()
        val temp = newList[index]
        newList[index] = newList[index - 1]
        newList[index - 1] = temp

        userWidgets = newList
        updatePositionToServer(newList)
    }

    fun moveDown(index: Int) {
        if (index == userWidgets.lastIndex) return

        val newList = userWidgets.toMutableList()
        val temp = newList[index]
        newList[index] = newList[index + 1]
        newList[index + 1] = temp

        userWidgets = newList
        updatePositionToServer(newList)
    }

    fun toggleWidgetVisibility(widget: UserWidget) {

        val newValue = if (widget.is_visible == "Y") "N" else "Y"

        userWidgets = userWidgets.map {
            if (it.id == widget.id) it.copy(is_visible = newValue)
            else it
        }

        coroutineScope.launch {
            try {
                ApiClient.api.updateWidgetVisibility(
                    id = widget.id,
                    nik = nik!!,
                    isVisible = newValue
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun fetchUserCount() {
        try {
            isLoadingUsers = true
            val res = ApiClient.api.getCountKaryawan()
            if (res.status == "success") {
                userCount = res.total.toString()
            } else {
                userCount = "0"
            }
        } catch (e: Exception) {
            userCount = "!"
            e.printStackTrace()
        } finally {
            isLoadingUsers = false
        }
    }

    suspend fun fetchMenu() {
        try {
            val response = ApiClient.api.getDashboardMenu()
            divisions = response.divisions
        } catch (e: Exception) {
            menuError = "Gagal memuat menu dari server"
            e.printStackTrace()
        } finally {
            isLoadingMenu = false
        }
    }

    suspend fun fetchTrackRecord(nik: String) {
        try {
            isLoadingTrack = true
            val res = ApiClient.api.getTrackRecord(nik)

            if (res.status == "success" && res.data != null) {
                misconducts = res.data.misconducts.toString()
                accomplishment = res.data.accomplishment.toString()
                sertifikat = res.data.sertifikat.toString()
                assessments = res.data.assesments.toString()
            } else {
                misconducts = "0"
                accomplishment = "0"
                sertifikat = "0"
                assessments = "0"
            }
        } catch (e: Exception) {
            misconducts = "!"
            accomplishment = "!"
            sertifikat = "!"
            assessments = "!"
            e.printStackTrace()
        } finally {
            isLoadingTrack = false
        }
    }

    suspend fun fetchProfile(nik: String) {
        try {
            isLoadingProfile = true

            Log.d("PROFILE", "Request nik = $nik")

            val res = ApiClient.api.getKaryawan(nik)

            Log.d("PROFILE", "Response = $res")

            if (res.status == "success" && res.data != null) {
                profileData = res.data
                namaUser = res.data.nama
            } else {
                profileData = null
                namaUser = "User"
            }
        } catch (e: Exception) {
            Log.e("PROFILE", "Error", e)
            profileData = null
            namaUser = "User"
        } finally {
            isLoadingProfile = false
        }
    }

    suspend fun fetchDocuments(nik: String) {
        try {
            isLoadingDocs = true
            docError = null

            val res = ApiClient.api.getKaryawanDocuments(nik)

            if (res.status == "success" && res.data != null) {
                documentData = res.data
            } else {
                documentData = null
                docError = res.message ?: "Dokumen tidak ditemukan"
            }
        } catch (e: Exception) {
            documentData = null
            docError = "Gagal memuat dokumen"
            Log.e("DOCS", "Error fetch dokumen", e)
        } finally {
            isLoadingDocs = false
        }
    }

    var selectedWidgets by remember { mutableStateOf<Set<Int>>(emptySet()) }

    suspend fun fetchMasterWidgets(departemen: String) {
        try {
            isLoadingWidgets = true
            widgetError = null

            if (departemen.isEmpty()) {
                widgetError = "Departemen tidak ditemukan"
                return
            }

            val res = ApiClient.api.getMasterWidgets(departemen)

            if (res.status == "success") {

                // 🔥 semua widget
                masterWidgets = res.data

                // 🔥 tandai yang sudah dipilih
                selectedWidgets = res.data
                    .filter { it.is_selected == 1 }
                    .map { it.id }
                    .toSet()

            } else {
                widgetError = "Gagal memuat widget"
            }

        } catch (e: Exception) {
            widgetError = "Server error"
            e.printStackTrace()
        } finally {
            isLoadingWidgets = false
        }
    }

    suspend fun fetchMasterWidgetsByNik(nik: String) {
        try {
            isLoadingWidgets = true

            val res = ApiClient.api.getMasterWidgetsByNik(nik)

            if (res.status == "success") {
                masterWidgetsNik = res.data

                selectedWidgets = res.data
                    .filter { it.selected == 1 }
                    .map { it.id }
                    .toSet()
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoadingWidgets = false
        }
    }

    suspend fun fetchMasterWidgetsManyNik() {
        try {
            isLoadingWidgets = true

            val res = ApiClient.api.getMasterWidgetsManyNik()

            if (res.status == "success") {
                masterWidgetsManyNik = res.data

                // Bulk assign dimulai dari kosong
                selectedWidgets = emptySet()
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoadingWidgets = false
        }
    }

    var masterWidgetsDept by remember { mutableStateOf<List<WidgetDept>>(emptyList()) }

    suspend fun fetchMasterWidgetsbyDept(context: Context) {
        try {
            isLoadingWidgets = true
            widgetError = null

            // Ambil NIK dari session
            val session = SessionFile.read(context)
            val nik = session?.first ?: ""

            if (nik.isEmpty()) {
                widgetError = "NIK tidak ditemukan"
                return
            }

            val res = ApiClient.api.getMasterWidgetsbyDept(nik)

            if (res.status == "success") {
                masterWidgetsDept = res.data
            } else {
                widgetError = "Gagal memuat widget"
            }

        } catch (e: Exception) {
            widgetError = "Server error"
            e.printStackTrace()
        } finally {
            isLoadingWidgets = false
        }
    }

    suspend fun fetchUserWidgets() {
        try {

            val session = SessionFile.read(context)
            val departemen = session?.fourth ?: ""

            val res = ApiClient.api.getUserWidgets(
                nik = nik!!,
                departemen = departemen
            )

            if (res.status == "success") {

                userWidgets = res.data

            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun buildDocumentUrl(rawPath: String?): String? {
        if (rawPath.isNullOrBlank()) return null

        val cleanPath = rawPath
            .removePrefix("../")
            .removePrefix("/")

        return "${ApiClient.EMP_BASE_URL}/$cleanPath"
    }

    fun generateDummyAttendance() {
        isLoadingAttendance = true

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        when {
            hour < 8 -> {
                attendanceStatus = "Belum Absen"
                checkInTime = null
                checkOutTime = null
            }
            hour in 8..12 -> {
                attendanceStatus = "Sudah Absen Masuk"
                checkInTime = "08:${(10..59).random()}"
                checkOutTime = null
            }
            else -> {
                attendanceStatus = "Selesai"
                checkInTime = "08:${(10..59).random()}"
                checkOutTime = "17:${(10..59).random()}"
            }
        }

        isLoadingAttendance = false
    }

    fun refreshDummyAttendance(mode: String) {

        when (mode) {

            "BELUM" -> {
                checkInTime = null
                checkOutTime = null
                attendanceStatus = "Belum Absen"
            }

            "MASUK" -> {
                checkInTime = "08:${(10..59).random()}"
                checkOutTime = null
                attendanceStatus = "Sudah Absen Masuk"
            }

            "SELESAI" -> {
                checkInTime = "08:${(10..59).random()}"
                checkOutTime = "17:${(10..59).random()}"
                attendanceStatus = "Selesai"
            }
        }
    }

    var shippingData by remember { mutableStateOf<ShippingSummaryData?>(null) }
    var isLoadingShipping by remember { mutableStateOf(true) }

    suspend fun fetchShipping() {
        try {
            isLoadingShipping = true

            val res = ApiClient.api.getShippingSummary()

            if (res.status == "success") {
                shippingData = res.data
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoadingShipping = false
        }
    }

    var progressData by remember { mutableStateOf<ProgressData?>(null) }
    var isLoadingProgress by remember { mutableStateOf(true) }

    suspend fun fetchProgress(nik: String) {
        try {
            isLoadingProgress = true

            val res = ApiClient.api.getProgress(nik)

            if (res.status == "success") {
                progressData = res.data
            } else {
                progressData = null
            }

        } catch (e: Exception) {
            progressData = null
            e.printStackTrace()
        } finally {
            isLoadingProgress = false // 🔥 INI YANG KURANG
        }
    }

    var fasrData by remember { mutableStateOf<FasrData?>(null) }
    var isLoadingFasr by remember { mutableStateOf(true) }

    suspend fun fetchFasr() {
        try {
            isLoadingFasr = true

            val res = ApiClient.api.getFasrSummary()

            if (res.status == "success") {
                fasrData = res.data
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoadingFasr = false
        }
    }

    var hrgasrData by remember { mutableStateOf<HrgasrData?>(null) }
    var isLoadingHrgasr by remember { mutableStateOf(true) }

    suspend fun fetchHrgasr() {
        try {
            isLoadingHrgasr = true

            val res = ApiClient.api.getHrgasrSummary()

            if (res.status == "success") {
                hrgasrData = res.data
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoadingHrgasr = false
        }
    }

    var elearningData by remember { mutableStateOf<ElearningData?>(null) }
    var isLoadingElearning by remember { mutableStateOf(true) }

    suspend fun fetchElearning() {
        try {
            isLoadingElearning = true

            val res = ApiClient.api.getElearningSummary()

            if (res.status == "success") {
                elearningData = res.data
            } else {
                elearningData = null
            }

        } catch (e: Exception) {
            elearningData = null
            e.printStackTrace()
        } finally {
            isLoadingElearning = false
        }
    }

    var departemenList by remember { mutableStateOf<List<Departemen>>(emptyList()) }
    var isLoadingDept by remember { mutableStateOf(false) }
    var selectedDept by remember { mutableStateOf<Departemen?>(null) }

    var karyawanList by remember { mutableStateOf<List<AllKaryawan>>(emptyList()) }
    var isLoadingKaryawan by remember { mutableStateOf(false) }
    var selectedKaryawan by remember {
        mutableStateOf<List<AllKaryawan>>(emptyList())
    }

    var showDeptWidgetModal by remember { mutableStateOf(false) }

    suspend fun fetchDepartemen() {
        try {
            isLoadingDept = true

            val res = ApiClient.api.getDepartemen()

            if (res.status == "success") {
                departemenList = res.data
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoadingDept = false
        }
    }

    suspend fun fetchKaryawan() {
        try {
            isLoadingKaryawan = true

            val res = ApiClient.api.getAllKaryawan()

            if (res.status == "success") {
                karyawanList = res.data
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoadingKaryawan = false
        }
    }

    var rekapData by remember { mutableStateOf<List<RekapAbsensiItem>>(emptyList()) }
    var rekapSummary by remember { mutableStateOf<RekapAbsensiSummary?>(null) }
    var isLoadingRekap by remember { mutableStateOf(false) }

    suspend fun fetchRekapAbsensi(
        cabang: String? = null,
        search: String? = null
    ) {
        try {
            isLoadingRekap = true

            val res = ApiClient.api.getRekapAbsensi(cabang, search)

            if (res.status == "success") {
                rekapData = res.data
                rekapSummary = res.summary
            } else {
                rekapData = emptyList()
                rekapSummary = null
            }

        } catch (e: Exception) {
            e.printStackTrace()
            rekapData = emptyList()
            rekapSummary = null
        } finally {
            isLoadingRekap = false
        }
    }

    var attendanceData by remember { mutableStateOf<AbsensiData?>(null) }

    suspend fun fetchAttendance(nik: String) {
        try {
            isLoadingAttendance = true

            val res = ApiClient.api.getAbsensiSaya(nik)

            if (res.status == "success" && res.data != null) {

                val item = res.data
                attendanceData = item

                checkInTime = item.waktu_in
                checkOutTime = item.waktu_out

                attendanceStatus = when {
                    checkInTime == null -> "Belum Absen"
                    checkOutTime == null -> "Sudah Absen Masuk"
                    else -> "Selesai"
                }

            } else {
                attendanceData = null
                checkInTime = null
                checkOutTime = null
                attendanceStatus = "Belum Absen"
            }

        } catch (e: Exception) {
            e.printStackTrace()
            attendanceStatus = "Error"
        } finally {
            isLoadingAttendance = false
        }
    }

    var showRekap by remember { mutableStateOf(false) }
    var rekapData2 by remember { mutableStateOf<RekapAbsensiItem2?>(null) }
    var rekapSummary2 by remember { mutableStateOf<RekapAbsensiSummary2?>(null) }
    var isLoadingRekap2 by remember { mutableStateOf(false) }

    suspend fun fetchRekapAbsensi2(nik: String) {
        try {
            isLoadingRekap2 = true

            val res = ApiClient.api.getRekapAbsensiByNik(nik)

            if (res.status == "success") {
                rekapData2 = res.data
                rekapSummary2 = res.summary
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoadingRekap2 = false
        }
    }

    var projectList by remember { mutableStateOf<List<DevProject>>(emptyList()) }
    var isLoadingProject by remember { mutableStateOf(false) }

    suspend fun fetchProjects() {
        try {
            isLoadingProject = true

            val res = ApiClient.api.getProjects()

            if (res.status == "success") {
                projectList = res.data
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoadingProject = false
        }
    }

    var leaveList by remember { mutableStateOf<List<LeaveItem>>(emptyList()) }
    var isLoadingLeave by remember { mutableStateOf(false) }

    suspend fun fetchLeave(nik: String) {
        try {
            isLoadingLeave = true

            val res = ApiClient.api.getLeaveByNik(nik)

            if (res.status == "success") {
                leaveList = res.data
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoadingLeave = false
        }
    }

    var paList by remember { mutableStateOf<List<PaItem>>(emptyList()) }
    var isLoadingPa by remember { mutableStateOf(false) }

    suspend fun fetchPa(nik: String) {
        try {
            isLoadingPa = true

            val res = ApiClient.api.getPaByNik(nik)

            if (res.status == "success") {
                paList = res.data
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoadingPa = false
        }
    }

    var trainingList by remember { mutableStateOf<List<TrainingItem>>(emptyList()) }
    var isLoadingTraining by remember { mutableStateOf(false) }

    suspend fun fetchTraining() {
        try {
            isLoadingTraining = true

            val res = ApiClient.api.getTraining()

            if (res.status == "success") {
                trainingList = res.data
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoadingTraining = false
        }
    }

    var meetingList by remember { mutableStateOf<List<MeetingItem>>(emptyList()) }
    var isLoadingMeeting by remember { mutableStateOf(false) }

    suspend fun fetchMeeting(nik: String) {
        try {
            isLoadingMeeting = true

            val res = ApiClient.api.getMeetingByNik(nik)

            if (res.status == "success") {
                meetingList = res.data
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoadingMeeting = false
        }
    }

    var eventList by remember { mutableStateOf<List<EventItem>>(emptyList()) }
    var isLoadingEvent by remember { mutableStateOf(false) }

    suspend fun fetchEvent() {
        try {
            isLoadingEvent = true

            val res = ApiClient.api.getEventOngoing()

            if (res.status == "success") {
                eventList = res.data
            }

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoadingEvent = false
        }
    }

    var checkupData by remember { mutableStateOf<CheckupResponse?>(null) }
    var isLoadingCheckup by remember { mutableStateOf(false) }

    suspend fun fetchCheckupAsset() {
        try {
            isLoadingCheckup = true

            val res = ApiClient.api.getCheckupAsset()

            if (res.status == "success") {
                checkupData = res
            }

        } catch (e: Exception) {
            e.printStackTrace()
            checkupData = null
        } finally {
            isLoadingCheckup = false
        }
    }

    var histTokoData by remember { mutableStateOf<HistToko?>(null) }
    var isLoadingHistToko by remember { mutableStateOf(true) }
    var histTokoError by remember { mutableStateOf<String?>(null) }

    suspend fun fetchHistToko() {
        try {
            val response = ApiClient.api.getHistToko()

            if (response.status == "success") {
                histTokoData = response.data
            } else {
                histTokoError = "Gagal memuat data"
            }

        } catch (e: Exception) {
            histTokoError = "Tidak dapat terhubung ke server"
            e.printStackTrace()
        } finally {
            isLoadingHistToko = false
        }
    }

    var isSyncPassword by remember { mutableStateOf(false) }
    var syncPasswordError by remember { mutableStateOf<String?>(null) }

    suspend fun syncPassword(context: Context) {

        isSyncPassword = true
        syncPasswordError = null

        try {

            val response = ApiClient.api.syncPassword(nik.toString())

            if (response.success) {

                saveSyncPasswordFile(
                    context,
                    response.pass,
                    response.pass2
                )

                Log.d(
                    "SYNC_PASSWORD",
                    readSyncPasswordFile(context) ?: "File tidak ditemukan"
                )

            } else {
                syncPasswordError = "Gagal melakukan sinkronisasi."
            }

        } catch (e: Exception) {

            syncPasswordError = "Tidak dapat terhubung ke server"
            e.printStackTrace()

        } finally {

            isSyncPassword = false

        }
    }

    var rankingSales by remember { mutableStateOf<List<SalesCabang2>>(emptyList()) }
    var isLoadingRankingSales by remember { mutableStateOf(false) }

    suspend fun fetchRankingSales(
        filter: String,
        period: String
    ) {
        try {
            isLoadingRankingSales = true

            Log.d("RANKING", "Request filter=$filter period=$period")

            val res = ApiClient.api.getRankingSales(
                filter = filter,
                period = period
            )

            Log.d("RANKING", "Response = $res")

            if (res.status == "success") {
                rankingSales = res.data
            } else {
                rankingSales = emptyList()
            }

        } catch (e: Exception) {
            Log.e("RANKING", "Error", e)
            rankingSales = emptyList()
        } finally {
            isLoadingRankingSales = false
        }
    }

    LaunchedEffect(Unit) {

        val session = SessionFile.read(context)

        if (session == null) {
            navController.navigate("login") {
                popUpTo(0) { inclusive = true }
            }
            return@LaunchedEffect
        }

        nik = session.first
        canBroadcast = session.second
        aktifBroadcast = session.third

        fetchMenu()
        fetchUserCount()

        nik?.let {
            fetchTrackRecord(it)
            fetchProfile(it)
            fetchDocuments(it)
            fetchUserWidgets()
            fetchITService()
            fetchMarcomSummary()
            fetchShipping()
            fetchProgress(it)
            fetchApps()
            fetchFasr()
            fetchHrgasr()
            fetchElearning()
            fetchDepartemen()
            fetchKaryawan()
            fetchMasterWidgetsbyDept(context)
            fetchRekapAbsensi()
            fetchAttendance(it)
            fetchRekapAbsensi2(it)
            fetchProjects()
            fetchLeave(it)
            fetchPa(it)
            fetchTraining()
            fetchMeeting(it)
            fetchEvent()
            fetchCheckupAsset()
            fetchHistToko()
            fetchMasterWidgetsManyNik()
            fetchRankingSales(
                filter = "daily",
                period = "current"
            )
        }

        while (true) {
            delay(30_000)
            fetchUserCount()

            nik?.let {
                fetchTrackRecord(it)
            }
        }
    }

    var isRefreshing by remember { mutableStateOf(false) }

    val haptic = LocalHapticFeedback.current

    val infiniteTransition = rememberInfiniteTransition(label = "")

    val pullState = rememberPullToRefreshState()

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing)
        ),
        label = ""
    )

    fun refreshAll() {
        coroutineScope.launch {

            haptic.performHapticFeedback(HapticFeedbackType.LongPress)

            isRefreshing = true

            try {
                fetchMenu()
                fetchUserCount()

                nik?.let {
                    fetchTrackRecord(it)
                    fetchProfile(it)
                    fetchDocuments(it)
                    fetchUserWidgets()
                    fetchITService()
                    fetchMarcomSummary()
                    fetchShipping()
                    fetchProgress(it)
                    fetchApps()
                    fetchFasr()
                    fetchHrgasr()
                    fetchElearning()
                    fetchDepartemen()
                    fetchKaryawan()
                    fetchMasterWidgetsbyDept(context)
                    fetchRekapAbsensi()
                    fetchAttendance(it)
                    fetchRekapAbsensi2(it)
                    fetchProjects()
                    fetchLeave(it)
                    fetchPa(it)
                    fetchTraining()
                    fetchMeeting(it)
                    fetchEvent()
                    fetchCheckupAsset()
                    fetchHistToko()
                    fetchMasterWidgetsManyNik()
                    fetchRankingSales(
                        filter = "daily",
                        period = "current"
                    )
                }

                delay(800) // biar animasi keliatan smooth
            } catch (e: Exception) {
                e.printStackTrace()
            }

            isRefreshing = false
        }
    }

    fun saveDeptWidgetMapping(context: Context) {

        coroutineScope.launch {

            try {

                val res = ApiClient.api.saveWidgetDepartemen(
                    departemen = selectedDept?.kode_dept ?: "",
                    widgetIds = selectedWidgets.toList()
                )

                if (res.status == "success") {

                    fetchUserWidgets()

                    // 🔥 TUTUP MODAL
                    showDeptWidgetModal = false

                    // 🔥 RESET PILIHAN (optional tapi bagus)
                    selectedWidgets = emptySet()
                    selectedDept = null

                    // 🔥 NOTIFIKASI
                    Toast.makeText(
                        context,
                        "Berhasil menyimpan widget departemen ✅",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {
                    Toast.makeText(
                        context,
                        "Gagal menyimpan data",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                e.printStackTrace()

                Toast.makeText(
                    context,
                    "Terjadi kesalahan server",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun saveKaryawanWidgetMapping(context: Context) {

        coroutineScope.launch {

            try {

                val res = if (selectedKaryawan.size == 1) {

                    ApiClient.api.saveWidgetKaryawanByNik(

                        nik = selectedKaryawan.first().nik,

                        widgetIds = selectedWidgets.toList()

                    )

                } else {

                    ApiClient.api.saveWidgetKaryawanManyNik(

                        nik = selectedKaryawan.map { it.nik },

                        widgetIds = selectedWidgets.toList()

                    )

                }

                if (res.status == "success") {

                    fetchUserWidgets()

                    showDeptWidgetModal = false

                    selectedWidgets = emptySet()
                    selectedKaryawan = emptyList()
                    masterWidgetsNik = emptyList()
                    masterWidgetsManyNik = emptyList()

                    Toast.makeText(
                        context,
                        "Berhasil menyimpan widget karyawan ✅",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        context,
                        res.message,
                        Toast.LENGTH_SHORT
                    ).show()

                }

            } catch (e: Exception) {

                e.printStackTrace()

                Toast.makeText(
                    context,
                    "Terjadi kesalahan server",
                    Toast.LENGTH_SHORT
                ).show()

            }

        }

    }

    var showGreeting by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        showGreeting = true
    }

    var showAttendance by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(150) // biar ada stagger feel
        showAttendance = true
    }

    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { isVisible = true }

    var showLogoutDialog by remember { mutableStateOf(false) }

    var selectedPeriod by remember { mutableStateOf(0) } // 0 = Current, 1 = Previous

    var showDetail by remember { mutableStateOf(false) }

    val dummyData = listOf(
        AttendanceDetail(
            "01 Jul 2026",
            "Senin",
            "Masuk",
            "08:01"
        ),
        AttendanceDetail(
            "02 Jul 2026",
            "Selasa",
            "Telat",
            "09:12",
            "12 Menit"
        ),
        AttendanceDetail(
            "03 Jul 2026",
            "Rabu",
            "Cuti",
            "-",
            "Annual Leave"
        ),
        AttendanceDetail(
            "04 Jul 2026",
            "Kamis",
            "Izin",
            "-",
            "Acara Keluarga"
        ),
        AttendanceDetail(
            "05 Jul 2026",
            "Jumat",
            "Pulang Cepat",
            "16:20",
            "40 Menit"
        )
    )

    var detailTitle by remember { mutableStateOf("") }
    var detailIcon by remember { mutableStateOf(Icons.Outlined.CalendarMonth) }
    var detailColor by remember { mutableStateOf(Color(0xFF4CAF50)) }

    val scope = rememberCoroutineScope()

    var expandedMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            // 2. Bungkus Surface dengan AnimatedVisibility
            AnimatedVisibility(
                visible = isVisible,
                enter = slideInVertically(
                    initialOffsetY = { -it }, // Muncul dari atas ke bawah
                    animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(800)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shadowElevation = if (elevated) 14.dp else 6.dp,
                    tonalElevation = if (elevated) 6.dp else 0.dp,
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                    color = DashboardPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CenterAlignedTopAppBar(
                        modifier = Modifier.height(100.dp),
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = DashboardWhite,
                            navigationIconContentColor = DashboardWhite,
                            actionIconContentColor = DashboardWhite
                        ),
                        title = {
                            Box(
                                modifier = Modifier.fillMaxHeight(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        "NOBBY DASHBOARD",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Employee Management System",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DashboardWhite.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        },
                        navigationIcon = {
                            AnimatedVisibility(visible = selectedDivision != null) {
                                IconButton(
                                    onClick = { selectedDivision = null }
                                ) {
                                    Icon(
                                        Icons.Default.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Color.White
                                    )
                                }
                            }
                        },
                        actions = {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center
                            ){
                                IconButton(
                                    modifier = Modifier.size(48.dp),
                                    onClick = {
                                        expandedMenu = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                        tint = Color.White
                                    )
                                }

                                DropdownMenu(
                                    expanded = expandedMenu,
                                    onDismissRequest = {
                                        expandedMenu = false
                                    }
                                ) {

                                    DropdownMenuItem(
                                        text = {
                                            Text("Sync Password")
                                        },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Sync,
                                                contentDescription = null,
                                                tint = DashboardPrimary
                                            )
                                        },
                                        onClick = {
                                            expandedMenu = false

                                            scope.launch {
                                                syncPassword(context)
                                            }
                                        }
                                    )

                                    if (canBroadcast == "Y") {

                                        DropdownMenuItem(
                                            text = {
                                                Text("Setting Departemen Widget")
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Default.Settings,
                                                    contentDescription = null,
                                                    tint = DashboardPrimary
                                                )
                                            },
                                            onClick = {
                                                expandedMenu = false
                                                showDeptWidgetModal = true
                                            }
                                        )
                                    }

                                    DropdownMenuItem(
                                        text = {
                                            Text("Tambah Widget")
                                        },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Add,
                                                contentDescription = null,
                                                tint = DashboardPrimary
                                            )
                                        },
                                        onClick = {
                                            expandedMenu = false
                                            showAddWidgetModal = true
                                        }
                                    )

                                    HorizontalDivider()

                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "Logout",
                                                color = Color.Red
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Logout,
                                                contentDescription = null,
                                                tint = Color.Red
                                            )
                                        },
                                        onClick = {
                                            expandedMenu = false
                                            showLogoutDialog = true
                                        }
                                    )
                                }
                            }

                            if (showLogoutDialog) {
                                AlertDialog(
                                    onDismissRequest = { showLogoutDialog = false },
                                    properties = DialogProperties(usePlatformDefaultWidth = false),
                                    modifier = Modifier
                                        .fillMaxWidth(0.85f)
                                        .graphicsLayer {
                                            scaleX = 1f
                                            scaleY = 1f
                                        },
                                    shape = RoundedCornerShape(24.dp), // Corner lebih bulat (Modern)
                                    containerColor = Color.White,
                                    title = {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                            Box(
                                                modifier = Modifier
                                                    .size(64.dp)
                                                    .background(Color(0xFFFFEBEE), CircleShape), // Soft pink/red circle
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Default.Logout,
                                                    contentDescription = null,
                                                    tint = Color(0xFFFD0000),
                                                    modifier = Modifier.size(32.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Text(
                                                "Keluar Aplikasi?",
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    },
                                    text = {
                                        Text(
                                            "Apakah Anda yakin ingin mengakhiri sesi ini? Anda perlu login kembali untuk mengakses data.",
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth(),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    },
                                    confirmButton = {
                                        Button(
                                            onClick = {
                                                coroutineScope.launch {
                                                    showLogoutDialog = false
                                                    delay(200)
                                                    SessionFile.clear(context)
                                                    navController.navigate("login") {
                                                        popUpTo(0) { inclusive = true }
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp)
                                                .padding(horizontal = 8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFD0000)),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Ya, Keluar", fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    },
                                    dismissButton = {
                                        TextButton(
                                            onClick = { showLogoutDialog = false },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 4.dp)
                                        ) {
                                            Text("Batal", color = Color.Gray)
                                        }
                                    }
                                )
                            }
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    navController.navigate("chat/$nik")
                },
                icon = {
                    Icon(Icons.Default.Chat, null)
                },
                text = { Text("Chat") },
                containerColor = MaterialTheme.colorScheme.primary
            )
        }
    ) { padding ->

        PullToRefreshBox(
            state = pullState,
            isRefreshing = isRefreshing,
            onRefresh = { refreshAll() },
            indicator = {}
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset {
                        IntOffset(
                            x = 0,
                            y = (pullState.distanceFraction * 200).toInt()
                        )
                    }
                    .padding(top = 16.dp),
                contentAlignment = Alignment.TopCenter
            ) {

                if (isRefreshing || pullState.distanceFraction > 0f) {

                    Box(
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                shape = CircleShape
                            )
                            .padding(12.dp)
                    ) {

                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier
                                .size(32.dp)
                                .graphicsLayer {
                                    rotationZ = rotation
                                },
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(
                    top = 28.dp,
                    bottom = 40.dp,
                    start = 20.dp,
                    end = 20.dp
                ),
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .graphicsLayer {
                        translationY = pullState.distanceFraction * 150f
                    },
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                item {

                    AnimatedVisibility(
                        visible = showGreeting,
                        enter = fadeIn(tween(500)) +
                                slideInVertically(initialOffsetY = { -it / 2 }) // dari atas
                    ) {

                        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

                        val greeting = when (hour) {
                            in 5..11 -> "Selamat Pagi"
                            in 12..15 -> "Selamat Siang"
                            in 16..18 -> "Selamat Sore"
                            else -> "Selamat Malam"
                        }

                        WhiteCard(padding = 22.dp) {
                            Column {
                                Text("$greeting 👋", style = MaterialTheme.typography.titleMedium)

                                Text(
                                    if (isLoadingProfile) "..." else namaUser,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    "Kelola data dan sistem Nobby dari satu tempat",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item {

                    val context = LocalContext.current

                    fun openWebView(url: String, title: String) {
                        val intent = Intent(context, WebViewActivity::class.java)
                        intent.putExtra("url", url)
                        intent.putExtra("title", title)
                        context.startActivity(intent)
                    }

                    fun openExternal(url: String) {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)
                    }

                    val session = SessionFile.read(context)
                    val kodeCabang = session?.fifth ?: ""

                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(500)) +
                                slideInVertically(initialOffsetY = { it / 2 })
                    ) {

                        WhiteCard(padding = 18.dp) {

                            Column {

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                        )
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {

                                        Icon(
                                            Icons.Default.Link,
                                            contentDescription = null,
                                            tint = Color.White
                                        )

                                    }

                                    Spacer(Modifier.width(14.dp))

                                    Column {

                                        Text(
                                            "Nobby Links",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Spacer(Modifier.height(2.dp))

                                        Text(
                                            "Akses cepat ke website internal dan eksternal",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                    }

                                }

                                Spacer(Modifier.height(22.dp))

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(
                                        14.dp,
                                        Alignment.CenterHorizontally
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {

                                    QuickLinkItem(
                                        icon = Icons.Default.Language,
                                        title = "Company\nProfile"
                                    ) {
                                        openWebView(
                                            "https://www.nobby-official.co.id/companyprofile/",
                                            "Company Profile"
                                        )
                                    }

                                    QuickLinkItem(
                                        icon = Icons.Default.PhotoCamera,
                                        title = "Nobby.co.id"
                                    ) {
                                        openWebView(
                                            "https://nobby.co.id/",
                                            "Nobby.co.id"
                                        )
                                    }

                                    if (kodeCabang != "NH000") {

                                        QuickLinkItem(
                                            icon = Icons.Default.Work,
                                            title = "Bon Manual\nOnline"
                                        ) {
                                            openWebView(
                                                "https://nobby-official.com/bonmanual/id_id/",
                                                "Bon Manual Online"
                                            )
                                        }

                                    }

                                }

                            }

                        }

                    }
                }

                item {
                    AnimatedVisibility(
                        visible = showAttendance,
                        enter = fadeIn(tween(500)) +
                                slideInHorizontally(initialOffsetX = { it / 2 })
                    ) {

                        WhiteCard(padding = 20.dp) {

                            if (isLoadingAttendance) {
                                AttendanceSkeleton()
                            } else {
                                AttendanceContent(attendanceData)
                            }

                        }
                    }
                }

                item {

                    WhiteCard(padding = 16.dp) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            Column {
                                Text(
                                    "Rekap Absensi",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    "Lihat ringkasan kehadiran bulanan",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Button(
                                onClick = {

                                    showRekap = !showRekap

                                    // 🔥 fetch data saat pertama kali buka
                                    if (showRekap && rekapData2 == null) {
                                        coroutineScope.launch {
                                            fetchRekapAbsensi2(nik.toString())
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(if (showRekap) "Tutup" else "Lihat")
                            }
                        }
                    }
                }

                item {
                    AnimatedVisibility(
                        visible = showRekap,
                        enter = fadeIn(
                            animationSpec = tween(
                                durationMillis = 400,
                                easing = FastOutSlowInEasing
                            )
                        ) +
                                expandVertically(
                                    animationSpec = tween(
                                        durationMillis = 400,
                                        easing = FastOutSlowInEasing
                                    )
                                ),
                        exit = fadeOut(
                            animationSpec = tween(
                                durationMillis = 300,
                                easing = FastOutSlowInEasing
                            )
                        ) +
                                shrinkVertically(
                                    animationSpec = tween(
                                        durationMillis = 300,
                                        easing = FastOutSlowInEasing
                                    )
                                )
                    ) {

                        WhiteCard(padding = 20.dp) {

                            Column(
                                verticalArrangement = Arrangement.spacedBy(20.dp)
                            ) {

                                Column {

                                    Text(
                                        rekapData2?.nama ?: "-",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        "${rekapData2?.jabatan ?: "-"} • ${rekapData2?.cabang ?: "-"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        "Masa Kerja: ${rekapData2?.lama_kerja ?: "-"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                SingleChoiceSegmentedButtonRow(
                                    modifier = Modifier.fillMaxWidth()
                                ) {

                                    SegmentedButton(
                                        selected = selectedPeriod == 0,
                                        onClick = { selectedPeriod = 0 },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = 0,
                                            count = 2
                                        ),
                                        colors = SegmentedButtonDefaults.colors(
                                            activeContainerColor = Color(0xFFEEEEEE),
                                            activeContentColor = Color(0xFF212121),
                                            inactiveContainerColor = Color.Transparent,
                                            inactiveContentColor = Color(0xFF757575),
                                            activeBorderColor = Color(0xFFBDBDBD),
                                            inactiveBorderColor = Color(0xFFE0E0E0)
                                        )
                                    ) {
                                        Text("Current")
                                    }

                                    SegmentedButton(
                                        selected = selectedPeriod == 1,
                                        onClick = { selectedPeriod = 1 },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = 1,
                                            count = 2
                                        ),
                                        colors = SegmentedButtonDefaults.colors(
                                            activeContainerColor = Color(0xFFEEEEEE),
                                            activeContentColor = Color(0xFF212121),
                                            inactiveContainerColor = Color.Transparent,
                                            inactiveContentColor = Color(0xFF757575),
                                            activeBorderColor = Color(0xFFBDBDBD),
                                            inactiveBorderColor = Color(0xFFE0E0E0)
                                        )
                                    ) {
                                        Text("Previous")
                                    }
                                }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {

                                        AttendanceStatCard(
                                            title = "All",
                                            value = rekapData2?.jumlah_finger ?: 0,
                                            icon = Icons.Outlined.CalendarMonth,
                                            color = Color(0xFF4CAF50),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            detailTitle = "All Attendance"
                                            detailIcon = Icons.Outlined.CalendarMonth
                                            detailColor = Color(0xFF4CAF50)
                                            showDetail = true
                                        }

                                        AttendanceStatCard(
                                            title = "Telat",
                                            value = rekapSummary2?.total_telat ?: 0,
                                            icon = Icons.Outlined.Schedule,
                                            color = Color(0xFFFF9800),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            detailTitle = "Late Attendance"
                                            detailIcon = Icons.Outlined.Schedule
                                            detailColor = Color(0xFFFF9800)
                                            showDetail = true
                                        }
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {

                                        AttendanceStatCard(
                                            title = "Izin",
                                            value = rekapSummary2?.total_ijin ?: 0,
                                            icon = Icons.Outlined.Assignment,
                                            color = Color(0xFF2196F3),
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                detailTitle = "Izin Attendance"
                                                showDetail = true
                                            }
                                        )

                                        AttendanceStatCard(
                                            title = "Pulang Cepat",
                                            value = rekapData2?.pulang_cepat ?: 0,
                                            icon = Icons.Outlined.DirectionsWalk,
                                            color = Color(0xFF9C27B0),
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                detailTitle = "Attendance"
                                                showDetail = true
                                            }
                                        )
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {

                                        AttendanceStatCard(
                                            title = "Cuti",
                                            value = rekapSummary2?.total_cuti ?: 0,
                                            icon = Icons.Outlined.BeachAccess,
                                            color = Color(0xFF009688),
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                detailTitle = "Attendance"
                                                showDetail = true
                                            }
                                        )

                                        AttendanceStatCard(
                                            title = "HLT",
                                            value = rekapSummary2?.total_hlt ?: 0,
                                            icon = Icons.Outlined.LocationOn,
                                            color = Color(0xFFE91E63),
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                detailTitle = "Attendance"
                                                showDetail = true
                                            }
                                        )
                                    }
                                }
                            }
                            if (showDetail) {

                                ModalBottomSheet(
                                    onDismissRequest = {
                                        showDetail = false
                                    },
                                    sheetState = rememberModalBottomSheetState(
                                        skipPartiallyExpanded = true
                                    )
                                ) {

                                    val periodText =
                                        if (selectedPeriod == 0) "Current Month"
                                        else "Previous Month"

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp)
                                    ) {

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {

                                            Box(
                                                modifier = Modifier
                                                    .size(52.dp)
                                                    .clip(CircleShape)
                                                    .background(detailColor.copy(alpha = .12f)),
                                                contentAlignment = Alignment.Center
                                            ) {

                                                Icon(
                                                    detailIcon,
                                                    null,
                                                    tint = detailColor
                                                )
                                            }

                                            Spacer(Modifier.width(14.dp))

                                            Column(
                                                modifier = Modifier.weight(1f)
                                            ) {

                                                Text(
                                                    detailTitle,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Bold
                                                )

                                                Text(
                                                    periodText,
                                                    color = Color(0xFF757575)
                                                )
                                            }

                                            Surface(
                                                color = Color(0xFFF5F5F5),
                                                shape = RoundedCornerShape(50)
                                            ) {

                                                Text(
                                                    "${dummyData.size} Records",
                                                    modifier = Modifier.padding(
                                                        horizontal = 12.dp,
                                                        vertical = 6.dp
                                                    ),
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            }
                                        }

                                        Spacer(Modifier.height(24.dp))

                                        LazyColumn(
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {

                                            items(dummyData) {

                                                AttendanceDetailCard(it)

                                            }

                                            item {
                                                Spacer(Modifier.height(32.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                val visibleWidgets = userWidgets.filter { it.is_visible == "Y" }

                itemsIndexed(
                    items = visibleWidgets,
                    key = { _, item -> item.id }
                ) { index, widget ->

                    val realIndex = userWidgets.indexOfFirst { it.id == widget.id }

                    var isFirstLoad by rememberSaveable { mutableStateOf(true) }

                    LaunchedEffect(Unit) {
                        delay(700)
                        isFirstLoad = false
                    }

                    val animatedScale by animateFloatAsState(
                        targetValue = if (isEditMode) 0.96f else 1f,
                        animationSpec = spring(dampingRatio = 0.7f)
                    )

                    val animatedElevation by animateDpAsState(
                        targetValue = if (isEditMode) 8.dp else 2.dp
                    )

                    AnimatedVisibility(
                        visible = true,
                        enter = if (isFirstLoad) {
                            fadeIn(
                                animationSpec = tween(500, delayMillis = index * 70)
                            ) + slideInVertically(
                                initialOffsetY = { it / 3 },
                                animationSpec = tween(500, delayMillis = index * 70)
                            )
                        } else {
                            fadeIn(tween(200))
                        }
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .graphicsLayer {
                                    scaleX = animatedScale
                                    scaleY = animatedScale
                                }
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.Transparent)
                                .border(
                                    width = 1.dp,
                                    color = if (isEditMode)
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                    else
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {

                            if (isEditMode) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                                        )
                                )
                            }

                            ReorderableWidgetItem(
                                index = index,
                                totalSize = visibleWidgets.size,
                                isEditMode = isEditMode,
                                onEnableEditMode = {
                                    isEditMode = !isEditMode
                                },
                                onMoveUp = { moveUp(realIndex) },
                                onMoveDown = { moveDown(realIndex) },
                                onToggleVisibility = { toggleWidgetVisibility(widget) },
                                widget = widget
                            ) {

                                when (widget.widget_key) {

                                    "users_stat" -> {
                                        UsersStatWidget(
                                            userCount = userCount,
                                            isLoadingUsers = isLoadingUsers,
                                            navController = navController
                                        )
                                    }

                                    "documents" -> {
                                        DocumentsWidget(
                                            documentData = documentData,
                                            isLoadingDocs = isLoadingDocs,
                                            docError = docError,
                                            buildDocumentUrl = ::buildDocumentUrl
                                        )
                                    }

                                    "calendar" -> {
                                        CalendarWidget(
                                            nik = nik,
                                            canBroadcast = canBroadcast,
                                            aktifBroadcast = aktifBroadcast
                                        )
                                    }

                                    "track_record" -> {
                                        TrackRecordWidget(
                                            nik = nik,
                                            isLoadingTrack = isLoadingTrack,
                                            misconducts = misconducts,
                                            accomplishment = accomplishment,
                                            sertifikat = sertifikat,
                                            assessments = assessments,
                                            navController = navController
                                        )
                                    }

                                    "cuti_hlt" -> {
                                        CutiWidget(
                                            leaveMode = leaveMode,
                                            leaveData = leaveData,
                                            isLoading = isLoadingCutiHlt,
                                            onSwitchMode = {
                                                leaveMode =
                                                    if (leaveMode == LeaveMode.CUTI)
                                                        LeaveMode.HLT
                                                    else
                                                        LeaveMode.CUTI
                                            }
                                        )
                                    }

                                    "menu" -> {
                                        MenuWidget(
                                            divisions = divisions,
                                            selectedDivision = selectedDivision,
                                            onSelectDivision = { selectedDivision = it },
                                            isLoadingMenu = isLoadingMenu,
                                            menuError = menuError
                                        )
                                    }

                                    "biodata" -> {
                                        BiodataWidget(
                                            profileData = profileData,
                                            isLoading = isLoadingProfile
                                        )
                                    }

                                    "it_service" -> {
                                        ITServiceWidget(
                                            confirmed = confirmedCount,
                                            onProcess = onProcessCount,
                                            isLoading = isLoadingIT
                                        )
                                    }

                                    "marcom_sr" -> {
                                        MarcomSRWidget(
                                            data = marcomData,
                                            isLoading = isLoadingMarcom
                                        )
                                    }

                                    "shipping" -> {
                                        ShippingWidget(
                                            data = shippingData,
                                            isLoading = isLoadingShipping
                                        )
                                    }

                                    "progress_report" -> {
                                        ProgressReportWidget(
                                            data = progressData,
                                            isLoading = isLoadingProgress
                                        )
                                    }

                                    "apps" -> {
                                        AppLauncherWidget(
                                            data = appData,
                                            isLoading = isLoadingApps
                                        )
                                    }

                                    "fasr" -> {
                                        FasrWidget(
                                            data = fasrData,
                                            isLoading = isLoadingFasr
                                        )
                                    }

                                    "hrgasr" -> {
                                        HrgasrWidget(
                                            data = hrgasrData,
                                            isLoading = isLoadingHrgasr
                                        )
                                    }

                                    "elearning" -> {
                                        ElearningWidget(
                                            data = elearningData,
                                            isLoading = isLoadingElearning
                                        )
                                    }

                                    "sales_today" -> {
                                        SalesTodayWidget(
                                            rankingSales = rankingSales,
                                            isLoading = isLoadingRankingSales,
                                            onFilterChanged = { filter, period ->

                                                scope.launch {

                                                    fetchRankingSales(
                                                        filter = when (filter) {
                                                            SalesFilter.DAILY -> "daily"
                                                            SalesFilter.MONTHLY -> "monthly"
                                                            SalesFilter.YEARLY -> "yearly"
                                                        },
                                                        period = when (period) {
                                                            SalesPeriod.THIS_MONTH -> "current"
                                                            SalesPeriod.PREVIOUS_MONTH -> "previous"
                                                        }
                                                    )

                                                }

                                            }
                                        )
                                    }

                                    "rekap_absen" -> {
                                        RekapAbsensiWidget(
                                            data = rekapData,
                                            summary = rekapSummary,
                                            isLoading = isLoadingRekap
                                        )
                                    }

                                    "dev_history" -> {
                                        DevHistoryWidget(
                                            data = projectList,
                                            isLoading = isLoadingProject
                                        )
                                    }

                                    "leave_form" -> {
                                        LeaveWidget(
                                            data = leaveList,
                                            isLoading = isLoadingLeave
                                        )
                                    }

                                    "pa" -> {
                                        PaWidget(
                                            data = paList,
                                            isLoading = isLoadingPa
                                        )
                                    }

                                    "training" -> {
                                        TrainingWidget(
                                            data = trainingList,
                                            isLoading = isLoadingTraining
                                        )
                                    }

                                    "meeting" -> {
                                        MeetingWidget(
                                            data = meetingList,
                                            isLoading = isLoadingMeeting
                                        )
                                    }

                                    "event" -> {
                                        EventWidget(
                                            data = eventList,
                                            isLoading = isLoadingEvent
                                        )
                                    }

                                    "check_up" -> {
                                        CheckupAssetWidget(
                                            data = checkupData,
                                            isLoading = isLoadingCheckup
                                        )
                                    }

                                    "hist_toko" -> {
                                        HistTokoWidget(
                                            data = histTokoData,
                                            isLoading = isLoadingHistToko
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (showAddWidgetModal) {

        LaunchedEffect(showAddWidgetModal) {
            if (showAddWidgetModal) {
                fetchMasterWidgetsbyDept(context)
            }
        }

        val availableWidgets = masterWidgetsDept
            .filter { it.is_selected == "Y" }
            .filter { master ->
                val existing = userWidgets.find { it.widget_id == master.id }
                existing == null || existing.is_visible == "N"
            }

        AlertDialog(
            onDismissRequest = { showAddWidgetModal = false },
            shape = RoundedCornerShape(28.dp),

            title = {
                Column {
                    Text(
                        "Tambah Widget",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        "Pilih widget untuk ditampilkan di dashboard",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },

            text = {

                when {

                    isLoadingWidgets -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    widgetError != null -> {
                        Text(
                            text = widgetError!!,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    availableWidgets.isEmpty() -> {
                        Text(
                            "Semua widget sudah ditambahkan 👍",
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    else -> {

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.heightIn(max = 380.dp)
                        ) {

                            items(availableWidgets.size) { index ->

                                val widget = availableWidgets[index]

                                // 🔥 ANIMASI SCALE PAS DI TAP
                                var pressed by remember { mutableStateOf(false) }

                                val scale by animateFloatAsState(
                                    targetValue = if (pressed) 0.95f else 1f,
                                    animationSpec = tween(150)
                                )

                                Box(
                                    modifier = Modifier
                                        .graphicsLayer {
                                            scaleX = scale
                                            scaleY = scale
                                        }
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(
                                            MaterialTheme.colorScheme.surfaceVariant.copy(
                                                alpha = 0.5f
                                            )
                                        )
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                                            RoundedCornerShape(20.dp)
                                        )
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {

                                            pressed = true

                                            coroutineScope.launch {

                                                delay(120)
                                                pressed = false

                                                try {

                                                    val existing =
                                                        userWidgets.find { it.widget_id == widget.id }

                                                    if (existing != null) {

                                                        ApiClient.api.updateWidgetVisibility(
                                                            id = existing.id,
                                                            nik = nik!!,
                                                            isVisible = "Y"
                                                        )

                                                        Toast.makeText(
                                                            context,
                                                            "Widget ditampilkan kembali",
                                                            Toast.LENGTH_SHORT
                                                        ).show()

                                                    } else {

                                                        val res = ApiClient.api.addUserWidget(
                                                            nik = nik!!,
                                                            widgetId = widget.id
                                                        )

                                                        if (res.status == "success") {
                                                            Toast.makeText(
                                                                context,
                                                                "Widget berhasil ditambahkan",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                    }

                                                    showAddWidgetModal = false
                                                    fetchUserWidgets()

                                                } catch (e: Exception) {
                                                    e.printStackTrace()
                                                }
                                            }
                                        }
                                        .padding(vertical = 18.dp, horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {

                                        // 🔥 ICON GRADIENT MODERN
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(
                                                            MaterialTheme.colorScheme.primary,
                                                            MaterialTheme.colorScheme.primary.copy(
                                                                alpha = 0.6f
                                                            )
                                                        )
                                                    )
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = when (widget.icon) {
                                                    "people" -> Icons.Default.People
                                                    "biodata" -> Icons.Default.People
                                                    "calendar_today" -> Icons.Default.CalendarToday
                                                    "description" -> Icons.Default.Description
                                                    "assessment" -> Icons.Default.Assessment
                                                    "event" -> Icons.Default.Event
                                                    "apps" -> Icons.Default.Apps
                                                    "support_agent" -> Icons.Default.SupportAgent
                                                    "campaign" -> Icons.Default.Campaign
                                                    "shipping" -> Icons.Default.LocalShipping
                                                    "progress" -> Icons.Default.Assessment
                                                    "aplikasi" -> Icons.Default.CloudDone
                                                    "fasr" -> Icons.Default.CloudDone
                                                    "hrgasr" -> Icons.Default.BusinessCenter
                                                    "e_learning" -> Icons.Default.MenuBook
                                                    "sales_today" -> Icons.Default.ShowChart
                                                    "rekap_absen" -> Icons.Default.FactCheck
                                                    "dev_history" -> Icons.Default.Code
                                                    "leave_form" -> Icons.Default.EventNote
                                                    "pa" -> Icons.Default.Assessment
                                                    "training" -> Icons.Default.School
                                                    "meeting" -> Icons.Default.Groups
                                                    "check_up" -> Icons.Default.Inventory2
                                                    "hist_toko" -> Icons.Default.Store
                                                    else -> Icons.Default.AccountBalanceWallet
                                                },
                                                contentDescription = widget.widget_name,
                                                tint = Color.White,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Text(
                                            text = widget.widget_name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            textAlign = TextAlign.Center,
                                            fontWeight = FontWeight.SemiBold
                                        )

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = "Tap untuk tambah",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },

            confirmButton = {
                TextButton(
                    onClick = { showAddWidgetModal = false }
                ) {
                    Text("Tutup")
                }
            }
        )
    }

    if (showDeptWidgetModal) {

        var search by remember(showDeptWidgetModal) { mutableStateOf("") }

        LaunchedEffect(showDeptWidgetModal) {
            if (showDeptWidgetModal) {
                selectedKaryawan = emptyList()
                selectedWidgets = emptySet()
                masterWidgetsNik = emptyList()
                search = ""

                fetchKaryawan()
            }
        }

        LaunchedEffect(selectedKaryawan) {

            when {

                selectedKaryawan.isEmpty() -> {
                    masterWidgetsNik = emptyList()
                    masterWidgetsManyNik = emptyList()
                    selectedWidgets = emptySet()
                }

                selectedKaryawan.size == 1 -> {
                    fetchMasterWidgetsByNik(
                        selectedKaryawan.first().nik
                    )
                }

                else -> {
                    fetchMasterWidgetsManyNik()
                }
            }
        }

        Dialog(onDismissRequest = { showDeptWidgetModal = false }) {

            Surface(
                shape = RoundedCornerShape(28.dp),
                tonalElevation = 0.dp, // 🔥 NO SHADOW
                shadowElevation = 0.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                        RoundedCornerShape(28.dp)
                    )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Row(verticalAlignment = Alignment.CenterVertically) {

                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Tune,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                "Setting Widget",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Atur widget tiap karyawan",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val filteredList = remember(search, karyawanList) {

                        if (search.length < 2) {
                            emptyList()
                        } else {

                            karyawanList.filter {

                                it.nik.contains(search, true) ||
                                        it.nama.contains(search, true) ||
                                        it.nama_departemen.contains(search, true)

                            }

                        }

                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {

                            OutlinedTextField(
                                value = search,
                                onValueChange = { search = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                leadingIcon = {
                                    Icon(Icons.Default.Search, null)
                                },
                                placeholder = {
                                    Text("Cari NIK, Nama atau Departemen...")
                                },
                                shape = RoundedCornerShape(14.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            when {

                                search.length < 2 -> {

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(80.dp),
                                        contentAlignment = Alignment.Center
                                    ) {

                                        Text(
                                            "Ketik minimal 2 huruf untuk mencari karyawan",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                    }

                                }

                                filteredList.isEmpty() -> {

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(80.dp),
                                        contentAlignment = Alignment.Center
                                    ) {

                                        Text(
                                            "Tidak ditemukan",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                    }

                                }

                                else -> {

                                    LazyColumn(
                                        modifier = Modifier.heightIn(max = 260.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {

                                        items(
                                            filteredList.take(30),
                                            key = { it.nik }
                                        ) { karyawan ->

                                            val isSelected =
                                                selectedKaryawan.any { it.nik == karyawan.nik }

                                            ElevatedCard(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .border(
                                                        1.dp,
                                                        Color(0xFFE5E5E5),
                                                        RoundedCornerShape(14.dp)
                                                    )
                                                    .clickable {
                                                        selectedKaryawan =
                                                            if (isSelected)
                                                                selectedKaryawan.filter { it.nik != karyawan.nik }
                                                            else
                                                                selectedKaryawan + karyawan
                                                    },
                                                shape = RoundedCornerShape(14.dp),
                                                colors = CardDefaults.elevatedCardColors(
                                                    containerColor = Color.White
                                                ),
                                                elevation = CardDefaults.elevatedCardElevation(
                                                    defaultElevation = 0.dp
                                                )
                                            ) {

                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(14.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {

                                                    Column(
                                                        modifier = Modifier.weight(1f)
                                                    ) {

                                                        Text(
                                                            text = karyawan.nama,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.Black
                                                        )

                                                        Spacer(modifier = Modifier.height(2.dp))

                                                        Text(
                                                            text = karyawan.nik,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = Color.Gray
                                                        )

                                                        Text(
                                                            text = karyawan.nama_departemen,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = Color.Gray
                                                        )

                                                    }

                                                    Checkbox(
                                                        checked = isSelected,
                                                        onCheckedChange = null,
                                                        colors = CheckboxDefaults.colors(
                                                            checkedColor = Color.White,
                                                            uncheckedColor = Color.Gray,
                                                            checkmarkColor = Color.Black
                                                        )
                                                    )

                                                }

                                            }

                                        }

                                    }

                                }

                            }

                        }

                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    AnimatedVisibility(
                        visible = selectedKaryawan.isNotEmpty()
                    ) {

                        Column {

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Karyawan Dipilih (${selectedKaryawan.size})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {

                                selectedKaryawan.forEach { karyawan ->

                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFFF8F8F8)
                                    ) {

                                        Row(
                                            modifier = Modifier.padding(
                                                horizontal = 12.dp,
                                                vertical = 8.dp
                                            ),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {

                                            Icon(
                                                Icons.Default.Person,
                                                null,
                                                modifier = Modifier.size(16.dp)
                                            )

                                            Spacer(Modifier.width(6.dp))

                                            Text(
                                                "${karyawan.nama} (${karyawan.nik})"
                                            )

                                            Spacer(Modifier.width(8.dp))

                                            Icon(
                                                Icons.Default.Close,
                                                null,
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clickable {
                                                        selectedKaryawan =
                                                            selectedKaryawan.filter {
                                                                it.nik != karyawan.nik
                                                            }
                                                    }
                                            )

                                        }

                                    }

                                }
                            }

                        }

                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    when {

                        isLoadingWidgets -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        masterWidgetsNik.isEmpty() -> {
                            Text(
                                "Silahkan Pilih Karyawan Terlebih Dahulu",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }

                        else -> {

                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.heightIn(max = 360.dp)
                            ) {

                                items(masterWidgetsNik.size) { index ->

                                    val widget = masterWidgetsNik[index]
                                    val checked = selectedWidgets.contains(widget.id)

                                    val scale by animateFloatAsState(
                                        targetValue = if (checked) 0.96f else 1f,
                                        label = ""
                                    )

                                    val bgColor by animateColorAsState(
                                        targetValue = if (checked)
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                        else
                                            Color.White,
                                        label = ""
                                    )

                                    val borderColor by animateColorAsState(
                                        targetValue = if (checked)
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                        else
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                                        label = ""
                                    )

                                    val checkAlpha by animateFloatAsState(
                                        targetValue = if (checked) 1f else 0f,
                                        label = ""
                                    )

                                    Box(
                                        modifier = Modifier
                                            .graphicsLayer {
                                                scaleX = scale
                                                scaleY = scale
                                            }
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(bgColor)
                                            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                                            .clickable {
                                                selectedWidgets =
                                                    if (checked) selectedWidgets - widget.id
                                                    else selectedWidgets + widget.id
                                            }
                                            .padding(16.dp)
                                    ) {

                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {

                                            // 🔥 ICON BULAT
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (checked)
                                                            MaterialTheme.colorScheme.primary.copy(
                                                                alpha = 0.15f
                                                            )
                                                        else
                                                            MaterialTheme.colorScheme.surfaceVariant.copy(
                                                                alpha = 0.4f
                                                            )
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = when (widget.icon) {
                                                        "people", "biodata" -> Icons.Default.People
                                                        "calendar_today" -> Icons.Default.CalendarToday
                                                        "description" -> Icons.Default.Description
                                                        "assessment", "progress", "pa" -> Icons.Default.Assessment
                                                        "event" -> Icons.Default.Event
                                                        "apps" -> Icons.Default.Apps
                                                        "support_agent" -> Icons.Default.SupportAgent
                                                        "campaign" -> Icons.Default.Campaign
                                                        "shipping" -> Icons.Default.LocalShipping
                                                        "aplikasi", "fasr" -> Icons.Default.CloudDone
                                                        "hrgasr" -> Icons.Default.BusinessCenter
                                                        "e_learning" -> Icons.Default.MenuBook
                                                        "sales_today" -> Icons.Default.ShowChart
                                                        "rekap_absen" -> Icons.Default.FactCheck
                                                        "dev_history" -> Icons.Default.Code
                                                        "leave_form" -> Icons.Default.EventNote
                                                        "training" -> Icons.Default.School
                                                        "meeting" -> Icons.Default.Groups
                                                        "check_up" -> Icons.Default.Inventory2
                                                        "hist_toko" -> Icons.Default.Store
                                                        else -> Icons.Default.AccountBalanceWallet
                                                    },
                                                    contentDescription = widget.widget_name,
                                                    tint = if (checked)
                                                        MaterialTheme.colorScheme.primary
                                                    else
                                                        Color.Gray,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }

                                            Text(
                                                widget.widget_name,
                                                textAlign = TextAlign.Center,
                                                fontWeight = FontWeight.SemiBold,
                                                style = MaterialTheme.typography.bodyMedium,
                                                maxLines = 2
                                            )
                                        }

                                        // 🔥 CHECK ICON (NO AnimatedVisibility, pakai alpha)
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(20.dp)
                                                .graphicsLayer {
                                                    alpha = checkAlpha
                                                    scaleX = checkAlpha
                                                    scaleY = checkAlpha
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                HorizontalDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.End
                ) {

                    TextButton(
                        onClick = { showDeptWidgetModal = false }
                    ) {
                        Text("Batal")
                    }

                    Spacer(Modifier.width(8.dp))

                    Button(
                        onClick = {
                            saveKaryawanWidgetMapping(context)
                        },
                        shape = RoundedCornerShape(50)
                    ) {
                        Text("Simpan")
                    }
                }
            }
        }
    }
}

@Composable
fun QuickLinkItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
        modifier = Modifier
            .width(110.dp)
            .height(120.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )

            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = title,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                lineHeight = 16.sp
            )

        }

    }

}

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier
) {
    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.3f),
        Color.LightGray.copy(alpha = 0.1f),
        Color.LightGray.copy(alpha = 0.3f),
    )

    val transition = rememberInfiniteTransition(label = "")

    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing)
        ), label = ""
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim, translateAnim),
        end = Offset(translateAnim + 200f, translateAnim + 200f)
    )

    Spacer(
        modifier = modifier
            .background(brush, shape = RoundedCornerShape(12.dp))
    )
}

@Composable
fun ReorderableWidgetItem(
    index: Int,
    totalSize: Int,
    isEditMode: Boolean,
    onEnableEditMode: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onToggleVisibility: () -> Unit,
    widget: UserWidget,
    content: @Composable () -> Unit,
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        onEnableEditMode() // ✅ FIX: trigger ke parent
                    }
                )
            },
        verticalAlignment = Alignment.Top
    ) {

        Box(modifier = Modifier.weight(1f)) {

            Box {

                androidx.compose.animation.AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(400)) +
                            slideInVertically { it / 4 } +
                            scaleIn(initialScale = 0.95f)
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize()
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onLongPress = { onEnableEditMode() }
                                )
                            },
                        verticalAlignment = Alignment.Top
                    ) {

                        Box(modifier = Modifier.weight(1f)) {
                            content()
                        }

                        if (isEditMode) {
                            Column {
                                // controls
                            }
                        }
                    }
                }
            }
        }

        // 🔥 Arrow hanya muncul saat edit mode
        if (isEditMode) {
            Column(
                modifier = Modifier.padding(start = 4.dp),
                verticalArrangement = Arrangement.Center
            ) {

                Switch(
                    checked = widget.is_visible == "Y",
                    onCheckedChange = {
                        onToggleVisibility()
                    }
                )

                Spacer(modifier = Modifier.height(4.dp))

                IconButton(
                    onClick = onMoveUp,
                    enabled = index != 0,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up")
                }

                IconButton(
                    onClick = onMoveDown,
                    enabled = index != totalSize - 1,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down")
                }
            }
        }
    }
}

fun safe(value: String?): String =
    value?.takeIf { it.isNotBlank() } ?: "-"

@Composable
fun SectionMini(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun DetailGrid(vararg items: Pair<String, String>) {
    val list = items.toList()

    var i = 0
    while (i < list.size) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val left = list[i]
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = left.first,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = left.second,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            if (i + 1 < list.size) {
                val right = list[i + 1]
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = right.first,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = right.second,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        i += 2
    }
}

@Composable
fun SectionHeader(text: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun WhiteCard(
    padding: Dp = 16.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent) // 🔥 penting: jangan tahan warna luar
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)) // 🔥 clip dulu
                .background(MaterialTheme.colorScheme.surface) // 🔥 baru isi warna
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                    RoundedCornerShape(20.dp)
                )
        ) {
            Box(
                modifier = Modifier.padding(padding)
            ) {
                content()
            }
        }
    }
}

