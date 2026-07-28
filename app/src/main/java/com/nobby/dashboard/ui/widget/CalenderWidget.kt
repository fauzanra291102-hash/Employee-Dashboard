package com.nobby.dashboard.ui.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nobby.dashboard.data.remote.ApiClient
import com.nobby.dashboard.data.remote.CalendarNote
import com.nobby.dashboard.ui.itemCard.formatDateIndo
import com.nobby.dashboard.ui.screen.ShimmerBox
import com.nobby.dashboard.ui.screen.WhiteCard
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.collections.forEach

@Composable
fun CalendarWidget(
    nik: String?,
    canBroadcast: String,
    aktifBroadcast: String
) {
    WhiteCard(padding = 16.dp) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp)
        ) {

            if (!nik.isNullOrBlank()) {

                DashboardCalendar(
                    nik = nik,
                    canBroadcast = canBroadcast,
                    aktifBroadcast = aktifBroadcast
                )

            } else {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShimmerBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp)
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ShimmerBox(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(60.dp)
                            )
                            ShimmerBox(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(60.dp)
                            )
                        }
                    }
                }

            }
        }
    }
}

@Composable
fun DashboardCalendar(
    nik: String,
    canBroadcast: String,
    aktifBroadcast: String
) {

    val canSendBroadcast =
        canBroadcast.uppercase() == "Y" &&
                aktifBroadcast.uppercase() == "Y"

    var calendar by remember { mutableStateOf(Calendar.getInstance()) }

    val monthFormatter = remember {
        SimpleDateFormat("MMMM yyyy", Locale("id"))
    }
    val apiMonthFormatter = remember {
        SimpleDateFormat("yyyy-MM", Locale.getDefault())
    }
    val dateFormatter = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    }

    var selectedDate by remember {
        mutableStateOf(dateFormatter.format(Date()))
    }

    var notes by remember {
        mutableStateOf<List<CalendarNote>>(emptyList())
    }

    var selectedNotes by remember {
        mutableStateOf<List<CalendarNote>>(emptyList())
    }

    var showDialog by remember { mutableStateOf(false) }
    var showBroadcastDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val todayString = dateFormatter.format(Date())

    var currentMonth by remember {
        mutableStateOf(apiMonthFormatter.format(calendar.time))
    }

    val scope = rememberCoroutineScope()

    LaunchedEffect(currentMonth) {
        val cal = calendar.clone() as Calendar
        cal.set(Calendar.DAY_OF_MONTH, 1)
        selectedDate = dateFormatter.format(cal.time)

        try {
            isLoading = true
            val response = ApiClient.api.fetchNotes(nik, currentMonth)
            notes = response.data
        } catch (e: Exception) {
            notes = emptyList()
        } finally {
            isLoading = false
        }
    }

    WhiteCard(padding = 16.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                IconButton(onClick = {
                    val newCal = calendar.clone() as Calendar
                    newCal.add(Calendar.MONTH, -1)
                    calendar = newCal
                    currentMonth = apiMonthFormatter.format(newCal.time)
                }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Prev")
                }

                Text(
                    monthFormatter.format(calendar.time),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                IconButton(onClick = {
                    val newCal = calendar.clone() as Calendar
                    newCal.add(Calendar.MONTH, 1)
                    calendar = newCal
                    currentMonth = apiMonthFormatter.format(newCal.time)
                }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next")
                }
            }

            if (canSendBroadcast) {
                BroadcastCard {
                    showBroadcastDialog = true
                }
            }

            CalendarGridModern(
                calendar = calendar,
                today = todayString,
                selected = selectedDate,
                notes = notes,
                onDateClick = { date ->
                    selectedDate = date
                    selectedNotes = notes.filter {
                        it.event_date == date
                    }
                    showDialog = true
                }
            )

            if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            notes
                .filter { it.event_date == selectedDate }
                .forEach {
                    ModernNoteCard(it)
                }

            Button(
                onClick = {
                    selectedNotes = notes.filter {
                        it.event_date == selectedDate
                    }
                    showDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Tambah Event")
            }
        }
    }

    if (showDialog) {
        AddNoteSheetModern(
            date = selectedDate,
            existingNotes = selectedNotes,
            onDismiss = {
                showDialog = false
                selectedNotes = emptyList()
            },
            onSave = { noteText ->
                scope.launch {
                    try {
                        ApiClient.api.addNote(
                            nik = nik,
                            date = selectedDate,
                            note = noteText
                        )

                        val response = ApiClient.api.fetchNotes(
                            nik,
                            currentMonth
                        )
                        notes = response.data
                    } finally {
                        showDialog = false
                        selectedNotes = emptyList()
                    }
                }
            }
        )
    }

    if (showBroadcastDialog) {
        BroadcastDialog(
            broadcasts = notes,
            onDismiss = { showBroadcastDialog = false },
            onSend = { date, message ->
                scope.launch {
                    try {
                        ApiClient.api.addNote(
                            nik = "ALL",
                            date = date,
                            note = message
                        )

                        val response = ApiClient.api.fetchNotes(
                            nik,
                            currentMonth
                        )
                        notes = response.data
                    } finally {
                        showBroadcastDialog = false
                    }
                }
            }
        )
    }
}

@Composable
fun BroadcastCard(
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Campaign,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Kirim Broadcast", fontWeight = FontWeight.Bold)
                Text(
                    "Kirim pemberitahuan ke seluruh user",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                )
            }
            Icon(Icons.Default.ArrowForward, contentDescription = null)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BroadcastDialog(
    broadcasts: List<CalendarNote>,
    onDismiss: () -> Unit,
    onSend: (String, String) -> Unit
) {
    val dateFormatter = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    }

    val indoFormatter = remember {
        SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
    }

    val today = remember {
        dateFormatter.format(Date())
    }

    var selectedDate by remember { mutableStateOf(today) }
    var message by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<String?>(null) }

    val datePickerState = rememberDatePickerState()

    val filteredBroadcasts = remember(broadcasts) {
        broadcasts
            .filter { it.nik.uppercase() == "ALL" }
            .filter {
                try {
                    val event = dateFormatter.parse(it.event_date)!!
                    val now = dateFormatter.parse(today)!!
                    !event.before(now)
                } catch (e: Exception) {
                    false
                }
            }
            .sortedBy { it.event_date }
    }

    fun formatIndo(date: String): String {
        return try {
            indoFormatter.format(dateFormatter.parse(date)!!)
        } catch (e: Exception) {
            date
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                if (editingId != null) "Edit Broadcast 🔧"
                else "Broadcast Pemberitahuan 🔔",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    "Pesan ini akan dikirim ke seluruh user Nobby Dashboard",
                    style = MaterialTheme.typography.bodySmall
                )

                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Tanggal Event: ${formatIndo(selectedDate)}")
                }

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    placeholder = { Text("Tulis pesan broadcast...") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                if (editingId != null) {
                    Text(
                        "Mode Edit Broadcast",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                Divider()

                Text("Broadcast Aktif", fontWeight = FontWeight.SemiBold)

                if (filteredBroadcasts.isEmpty()) {
                    Text(
                        "Tidak ada broadcast aktif",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredBroadcasts) { item ->
                            BroadcastItem(item) {
                                // 🔥 MASUK MODE EDIT
                                selectedDate = item.event_date
                                message = item.note
                                editingId = item.id
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (message.isNotBlank()) {
                        onSend(selectedDate, message)

                        message = ""
                        selectedDate = today
                        editingId = null
                    }
                }
            ) {
                Text(
                    if (editingId != null) "Update Broadcast"
                    else "Simpan Broadcast"
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = dateFormatter.format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun BroadcastItem(
    item: CalendarNote,
    onClick: () -> Unit
) {
    val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val indoFormatter = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))

    fun formatIndo(date: String): String {
        return try {
            indoFormatter.format(dateFormatter.parse(date)!!)
        } catch (e: Exception) {
            date
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(formatIndo(item.event_date), fontWeight = FontWeight.Bold)
                Text(
                    item.note,
                    maxLines = 2,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Default.Edit,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun CalendarGridModern(
    calendar: Calendar,
    today: String,
    selected: String,
    notes: List<CalendarNote>,
    onDateClick: (String) -> Unit
) {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val maxDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    val tempCal = calendar.clone() as Calendar
    tempCal.set(Calendar.DAY_OF_MONTH, 1)
    val firstDayOffset = (tempCal.get(Calendar.DAY_OF_WEEK) + 5) % 7

    val days = listOf("S", "M", "T", "W", "T", "F", "S")

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

        Row(modifier = Modifier.fillMaxWidth()) {
            days.forEach {
                Text(
                    it,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {

            items(firstDayOffset) {
                Box(modifier = Modifier.size(64.dp))
            }

            items(maxDay) { index ->
                val day = index + 1
                val dateCal = calendar.clone() as Calendar
                dateCal.set(Calendar.DAY_OF_MONTH, day)
                val dateStr = dateFormat.format(dateCal.time)

                val isToday = dateStr == today
                val isSelected = (dateStr == selected) && day != 1

                val dayNotes = notes.filter {
                    it.event_date.trim() == dateStr.trim()
                }

                val hasAnyNote = dayNotes.isNotEmpty()
                val hasBroadcast = dayNotes.any {
                    it.nik.uppercase() == "ALL"
                }

                val bg = when {
                    isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                    else -> MaterialTheme.colorScheme.surface
                }

                val borderColor = when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    isToday -> MaterialTheme.colorScheme.primary
                    else -> Color.Transparent
                }

                val textColor = when {
                    isToday -> Color.White
                    else -> MaterialTheme.colorScheme.onSurface
                }

                Box(
                    modifier = Modifier
                        .height(64.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(bg)
                        .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                        .clickable { onDateClick(dateStr) }
                        .padding(6.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = day.toString(),
                            fontWeight = FontWeight.Bold,
                            color = textColor,
                            style = MaterialTheme.typography.labelMedium
                        )
                        if (hasAnyNote) {

                            val hasPersonal = dayNotes.any {
                                it.nik.uppercase() != "ALL"
                            }

                            Row(
                                modifier = Modifier.align(Alignment.End),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {

                                if (hasBroadcast) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .background(Color.Red, CircleShape)
                                    )
                                }

                                if (hasPersonal) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .background(Color(0xFF199FA0), CircleShape)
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

@Composable
fun ModernNoteCard(note: CalendarNote) {
    WhiteCard(padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    note.event_date,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    note.note,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNoteSheetModern(
    date: String,
    existingNotes: List<CalendarNote>,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    var text by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(
            topStart = 28.dp,
            topEnd = 28.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        MaterialTheme.colorScheme.onSurfaceVariant
                            .copy(alpha = 0.3f)
                    )
                    .align(Alignment.CenterHorizontally)
            )

            Text(
                text = "Tambah Event",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "📅 ${formatDateIndo(date)}",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (existingNotes.isNotEmpty()) {

                Text(
                    text = "Catatan sebelumnya:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 160.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant
                                .copy(alpha = 0.4f)
                        )
                        .padding(8.dp)
                ) {
                    Column(
                        modifier = Modifier.verticalScroll(
                            rememberScrollState()
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        existingNotes.forEach { note ->
                            val isBroadcast =
                                note.nik.uppercase() == "ALL"

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {

                                // DOT
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(
                                            if (isBroadcast)
                                                MaterialTheme.colorScheme.error
                                            else
                                                MaterialTheme.colorScheme.primary,
                                            CircleShape
                                        )
                                )

                                Column {
                                    if (isBroadcast) {
                                        Text(
                                            "BROADCAST",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Text(
                                        note.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = {
                    Text("Tulis event baru...")
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done
                ),
                maxLines = 4
            )

            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        onSave(text)
                        text = "" // reset
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text("Simpan Event")
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}