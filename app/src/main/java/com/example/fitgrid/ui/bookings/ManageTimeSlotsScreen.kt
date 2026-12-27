package com.example.fitgrid.ui.bookings

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitgrid.data.remote.TimeSlotDto
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val SlotsGreen = Color(0xFF12372A)
private val SlotsLime = Color(0xFFD4F478)
private val SlotsMint = Color(0xFFE0EEE4)
private val SlotsBg = Color(0xFFF6F7F4)
private val SlotsBorder = Color(0xFFDFE4DE)
private val SlotsMuted = Color(0xFF68746B)
private val SlotsInk = Color(0xFF19271E)
private val SlotsRed = Color(0xFFA34545)
private val SlotsLocale = Locale.forLanguageTag("sl-SI")
private val SlotsTime = DateTimeFormatter.ofPattern("HH:mm")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageTimeSlotsScreen(viewModel: ManageTimeSlotsViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val service = state.service
    var showPastSlots by rememberSaveable(service?.id) { mutableStateOf(false) }
    var deleteTargetId by rememberSaveable(service?.id) { mutableStateOf<Int?>(null) }
    val actionsEnabled = !state.busy && !state.loading && !state.requiresRefresh && state.error == null
    fun back() {
        if (!state.busy) {
            if (state.showCreateForm) viewModel.hideCreateForm() else onBack()
        }
    }
    BackHandler { back() }
    Scaffold(containerColor = SlotsBg, topBar = {
        Surface(color = SlotsBg) {
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { back() }, enabled = !state.busy, border = BorderStroke(1.dp, SlotsBorder)) { Text("‹ Nazaj", color = SlotsGreen) }
                Spacer(Modifier.weight(1f))
                Text("FitGrid.", fontWeight = FontWeight.Bold, color = SlotsGreen)
            }
        }
    }) { padding ->
        if (service == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { Text("Storitev ni izbrana.") }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item("header") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Upravljanje terminov", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = SlotsGreen)
                        Text("Načrtuj razpoložljivost svoje storitve.", color = SlotsMuted, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                item("service") {
                    SlotsCard {
                        Text("IZBRANA STORITEV", style = MaterialTheme.typography.labelSmall, color = SlotsMuted)
                        Text(service.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = SlotsGreen)
                        Text(service.venueName, color = SlotsInk)
                        Text(service.location, style = MaterialTheme.typography.bodySmall, color = SlotsMuted)
                        HorizontalDivider(color = SlotsBorder)
                        Text(String.format(SlotsLocale, "%.2f € / termin", service.pricePerSlot), fontWeight = FontWeight.SemiBold, color = SlotsGreen)
                        Text("Kapaciteta: ${service.maxCapacity}", style = MaterialTheme.typography.bodySmall, color = SlotsMuted)
                    }
                }
                state.successMessage?.let { message -> item("success") { SlotsMessage(message, false, viewModel::clearMessages) } }
                state.actionError?.let { message -> item("action-error") { SlotsMessage(message, true, viewModel::clearMessages) } }
                if (state.requiresRefresh) item("refresh-required") {
                    SlotsCard {
                        Text("Pred nadaljevanjem osvežite seznam terminov.", fontWeight = FontWeight.Bold, color = SlotsRed)
                        SlotsButton("Osveži termine", !state.loading && !state.busy, viewModel::refresh)
                    }
                }
                item("create") {
                    if (state.showCreateForm) {
                        CreateSlotsForm(state, viewModel)
                    } else {
                        SlotsButton("+ Nov termin", actionsEnabled, viewModel::showCreateForm)
                    }
                }
                item("list-header") {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Moji termini", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = SlotsGreen)
                        TextButton(onClick = viewModel::refresh, enabled = !state.loading && !state.busy) { Text("Osveži", color = SlotsGreen) }
                    }
                }
                when {
                    state.loading -> item("loading") {
                        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            CircularProgressIndicator(color = SlotsGreen)
                            Text("Nalagam termine ...", color = SlotsMuted)
                        }
                    }
                    state.error != null -> item("error") {
                        SlotsCard {
                            Text(state.error.orEmpty(), color = SlotsRed)
                            SlotsButton("Poskusi znova", !state.busy, viewModel::refresh)
                        }
                    }
                    else -> {
                        item("tabs") {
                            Surface(color = SlotsMint, shape = RoundedCornerShape(14.dp)) {
                                Row(Modifier.fillMaxWidth().padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf(false, true).forEach { past ->
                                        val selected = showPastSlots == past
                                        Button(onClick = { showPastSlots = past }, enabled = !state.busy, modifier = Modifier.weight(1f), shape = RoundedCornerShape(11.dp), colors = ButtonDefaults.buttonColors(containerColor = if (selected) Color.White else SlotsMint, contentColor = SlotsGreen), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)) {
                                            Text(if (past) "Pretekli (${state.pastSlots.size})" else "Prihodnji (${state.upcomingSlots.size})", fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                                        }
                                    }
                                }
                            }
                        }
                        val visible = if (showPastSlots) state.pastSlots else state.upcomingSlots
                        if (visible.isEmpty()) item("empty") {
                            SlotsCard {
                                Text(if (showPastSlots) "Ni preteklih terminov." else "Ni prihodnjih terminov.", fontWeight = FontWeight.SemiBold, color = SlotsGreen)
                                if (!showPastSlots) Text("Dodajte nov termin za svojo storitev.", color = SlotsMuted)
                            }
                        }
                        visible.groupBy { BookingDateUtils.parseInstant(it.startTime)?.atZone(ZoneId.systemDefault())?.toLocalDate() }.forEach { (date, slots) ->
                            item("date-$date") {
                                Text(date?.format(DateTimeFormatter.ofPattern("EEEE, d. MMMM yyyy", SlotsLocale))?.uppercase(SlotsLocale) ?: "NEZNAN DATUM", color = SlotsMuted, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                            }
                            items(slots, key = { it.id }) { slot ->
                                SlotsItem(slot, service.maxCapacity, actionsEnabled, state.deletingSlotId == slot.id) { deleteTargetId = slot.id }
                            }
                        }
                    }
                }
                item("bottom") { Spacer(Modifier.height(8.dp)) }
            }
        }
    }
    val target = state.timeSlots.firstOrNull { it.id == deleteTargetId }
    if (target != null) {
        AlertDialog(onDismissRequest = { deleteTargetId = null }, title = { Text("Izbriši termin") }, text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ali ste prepričani, da želite izbrisati izbrani termin?")
                Text(service?.title.orEmpty(), fontWeight = FontWeight.Bold)
                Text(BookingDateUtils.formatDateTime(target.startTime))
                Text(BookingDateUtils.formatTimeRange(target.startTime, target.endTime))
                Text("Termina z obstoječimi ali preklicanimi rezervacijami ni mogoče izbrisati.")
                Text("Brisanja ni mogoče razveljaviti.", color = SlotsRed)
            }
        }, confirmButton = {
            Button(enabled = actionsEnabled && (target.availableSpots?.let { it >= (service?.maxCapacity ?: Int.MAX_VALUE) } != false), onClick = { deleteTargetId = null; viewModel.deleteTimeSlot(target.id) }, colors = ButtonDefaults.buttonColors(containerColor = SlotsRed)) { Text("Izbriši termin") }
        }, dismissButton = { TextButton(onClick = { deleteTargetId = null }) { Text("Obdrži termin") } }, containerColor = Color.White)
    }
}

@Composable
private fun CreateSlotsForm(state: ManageTimeSlotsUiState, viewModel: ManageTimeSlotsViewModel) {
    val context = LocalContext.current
    val enabled = !state.busy && !state.loading && !state.requiresRefresh && state.error == null
    val presets = listOf(30, 45, 60, 90, 120)
    val initial = Duration.between(state.startTime, state.endTime).toMinutes().toInt()
    var duration by rememberSaveable(state.service?.id) { mutableStateOf(if (initial in presets) initial else 0) }
    var custom by rememberSaveable(state.service?.id) { mutableStateOf(if (initial in presets) "" else initial.toString()) }
    val minutes = if (duration == 0) custom.toIntOrNull() else duration
    // API trenutno podpira začetek in konec na istem lokalnem datumu.
    val end = minutes?.takeIf { it in 1..1439 && state.startTime.toSecondOfDay() / 60 + it < 1440 }?.let { state.startTime.plusMinutes(it.toLong()) }
    SlotsCard {
        Text("Nov termin", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = SlotsGreen)
        Text("Izberi datum, začetno uro in trajanje.", color = SlotsMuted, style = MaterialTheme.typography.bodyMedium)
        Text("Datum", fontWeight = FontWeight.Medium, color = SlotsInk)
        OutlinedButton(enabled = enabled, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, SlotsBorder), onClick = {
            val date = state.selectedDate
            val dialog = DatePickerDialog(context, { _, y, m, d -> viewModel.selectDate(LocalDate.of(y, m + 1, d)) }, date.year, date.monthValue - 1, date.dayOfMonth)
            dialog.datePicker.minDate = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            dialog.show()
        }) { Text(BookingDateUtils.formatDate(state.selectedDate), color = SlotsGreen) }
        Text("Začetna ura", fontWeight = FontWeight.Medium, color = SlotsInk)
        OutlinedButton(enabled = enabled, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, SlotsBorder), onClick = {
            TimePickerDialog(context, { _, h, m -> viewModel.selectStartTime(LocalTime.of(h, m)) }, state.startTime.hour, state.startTime.minute, true).show()
        }) { Text(state.startTime.format(SlotsTime), color = SlotsGreen) }
        Text("Trajanje termina", fontWeight = FontWeight.Medium, color = SlotsInk)
        (presets + 0).chunked(3).forEach { group ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                group.forEach { value ->
                    val selected = duration == value
                    OutlinedButton(onClick = { duration = value }, enabled = enabled, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, if (selected) SlotsGreen else SlotsBorder), colors = ButtonDefaults.outlinedButtonColors(containerColor = if (selected) SlotsLime else Color.White, contentColor = SlotsGreen), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)) {
                        Text(if (value == 0) "Po meri" else "$value min", fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
        if (duration == 0) OutlinedTextField(value = custom, onValueChange = { custom = it }, enabled = enabled, modifier = Modifier.fillMaxWidth(), label = { Text("Trajanje v minutah") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(12.dp), isError = end == null)
        HorizontalDivider(color = SlotsBorder)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Končna ura", color = SlotsMuted, style = MaterialTheme.typography.labelMedium)
                Text(end?.format(SlotsTime) ?: "—", color = SlotsGreen, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)
            }
            Text("Samodejni izračun", style = MaterialTheme.typography.labelSmall, color = SlotsMuted)
        }
        if (end == null) Text("Vnesi pozitivno trajanje. Termin se mora zaključiti pred polnočjo istega dne.", color = SlotsRed, style = MaterialTheme.typography.bodySmall)
        Button(onClick = {
            // Obstoječi ViewModel takoj posodobi StateFlow in nato preveri termin.
            end?.let { viewModel.selectEndTime(it); viewModel.createTimeSlot() }
        }, enabled = state.canCreate && end != null, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = SlotsLime, contentColor = SlotsGreen)) {
            if (state.creating) { CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp); Spacer(Modifier.width(8.dp)); Text("Shranjujem ...") } else Text("Dodaj termin", fontWeight = FontWeight.Bold)
        }
        OutlinedButton(onClick = viewModel::hideCreateForm, enabled = !state.busy, modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, SlotsBorder)) { Text("Prekliči", color = SlotsGreen) }
    }
}

@Composable
private fun SlotsItem(slot: TimeSlotDto, capacity: Int, actionsEnabled: Boolean, deleting: Boolean, onDelete: () -> Unit) {
    val available = slot.availableSpots
    val active = available != null && available < capacity
    val start = BookingDateUtils.parseInstant(slot.startTime)
    val end = BookingDateUtils.parseInstant(slot.endTime)
    val duration = if (start != null && end != null && end.isAfter(start)) Duration.between(start, end).toMinutes() else null
    val status = when { available == null -> "Ni podatka"; available <= 0 -> "Zasedeno"; active -> "Delno zasedeno"; else -> "Prosto" }
    val statusBg = when { available == null -> SlotsBg; active -> Color(0xFFF5E9DB); else -> SlotsMint }
    SlotsCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(BookingDateUtils.formatTimeRange(slot.startTime, slot.endTime), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SlotsGreen)
                Text(listOfNotNull(duration?.let { "$it min" }, "#${slot.id}").joinToString(" · "), color = SlotsMuted, style = MaterialTheme.typography.bodySmall)
            }
            Surface(color = statusBg, shape = RoundedCornerShape(50)) { Text(status, Modifier.padding(horizontal = 9.dp, vertical = 5.dp), color = if (active) Color(0xFF875C27) else SlotsGreen, style = MaterialTheme.typography.labelSmall) }
        }
        Text(if (available == null) "Število prostih mest ni na voljo." else "Prosta mesta: $available / $capacity", color = SlotsMuted, style = MaterialTheme.typography.bodyMedium)
        if (available != null && capacity > 0) {
            val occupied = (capacity - available).coerceIn(0, capacity)
            LinearProgressIndicator(progress = { occupied.toFloat() / capacity }, modifier = Modifier.fillMaxWidth().height(5.dp), color = SlotsGreen, trackColor = SlotsMint)
            Text("Zasedena mesta: $occupied", style = MaterialTheme.typography.bodySmall, color = SlotsMuted)
        }
        HorizontalDivider(color = SlotsBorder)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onDelete, enabled = actionsEnabled && !active, colors = ButtonDefaults.textButtonColors(contentColor = SlotsRed)) {
                if (deleting) { CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp); Spacer(Modifier.width(8.dp)); Text("Brišem ...") } else Text("Izbriši termin")
            }
        }
        Text(if (active) "Termina z aktivnimi rezervacijami ni mogoče izbrisati." else "Možnost brisanja dokončno preveri strežnik.", color = SlotsMuted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SlotsCard(content: @Composable ColumnScope.() -> Unit) {
    OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, SlotsBorder), colors = CardDefaults.outlinedCardColors(containerColor = Color.White, contentColor = SlotsInk)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
private fun SlotsButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = SlotsLime, contentColor = SlotsGreen)) { Text(label, fontWeight = FontWeight.Bold) }
}

@Composable
private fun SlotsMessage(message: String, error: Boolean, onDismiss: () -> Unit) {
    Surface(color = if (error) Color(0xFFF8E6E4) else SlotsMint, shape = RoundedCornerShape(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(message, Modifier.weight(1f), color = if (error) SlotsRed else SlotsGreen)
            TextButton(onClick = onDismiss) { Text("Zapri") }
        }
    }
}
