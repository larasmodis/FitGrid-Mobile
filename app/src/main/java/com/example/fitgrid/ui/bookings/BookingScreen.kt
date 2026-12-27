package com.example.fitgrid.ui.bookings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import java.time.format.TextStyle
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitgrid.data.remote.BookingDto
import com.example.fitgrid.data.remote.TimeSlotDto
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale

private val BookingGreen = Color(0xFF12372A)
private val BookingLime = Color(0xFFD4F478)
private val BookingBackground = Color(0xFFF6F7F4)
private val BookingMint = Color(0xFFE0EEE4)
private val BookingBorder = Color(0xFFDFE4DE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    viewModel: BookingViewModel,
    onBack: () -> Unit,
    onFinished: () -> Unit
) {

    val state by
    viewModel.state.collectAsStateWithLifecycle()

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    var showConfirmation by remember {
        mutableStateOf(false)
    }

    BackHandler {

        if (!state.submitting) {

            if (state.bookingResult != null) {
                onFinished()
            } else {
                onBack()
            }
        }
    }

    val editable = !state.submitting && !state.submissionUncertain
    Scaffold(
        containerColor = BookingBackground,
        topBar = {
            Surface(color = BookingBackground) {
                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        enabled = !state.submitting,
                        onClick = { if (state.bookingResult != null) onFinished() else onBack() },
                        border = BorderStroke(1.dp, BookingBorder),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) { Text("‹ Nazaj", color = BookingGreen) }
                    Spacer(Modifier.weight(1f))
                    Text("FitGrid.", color = BookingGreen, fontWeight = FontWeight.Bold)
                }
            }
        },
        bottomBar = {
            val service = state.service
            if (state.bookingResult == null && service != null) {
                Surface(color = Color.White, shadowElevation = 2.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Cena na termin", style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(String.format(Locale.forLanguageTag("sl-SI"), "%.2f €", service.pricePerSlot),
                                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = BookingGreen)
                        }
                        Button(
                            onClick = { showConfirmation = true }, enabled = state.canSubmit,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BookingLime, contentColor = BookingGreen),
                            modifier = Modifier.heightIn(min = 52.dp)
                        ) {
                            if (state.submitting) {
                                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("Oddajam ...")
                            } else Text("Potrdi rezervacijo", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { padding ->

        val booking = state.bookingResult

        if (booking != null) {

            BookingSuccessContent(
                booking = booking,
                serviceTitle = state.service?.title.orEmpty(),
                onFinished = onFinished,
                modifier = Modifier.padding(padding)
            )

        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement =
                    Arrangement.spacedBy(16.dp)
            ) {

                val service = state.service

                if (service != null) {

                    Text("Rezerviraj termin", style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold, color = BookingGreen)
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.outlinedCardColors(containerColor = BookingMint),
                        border = BorderStroke(1.dp, BookingBorder)
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(service.title, style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold, color = BookingGreen)
                            Text(service.venueName, style = MaterialTheme.typography.bodyMedium)
                            Text(service.location, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Text("Izberi datum", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    val today = LocalDate.now()
                    val firstDay = maxOf(today, state.selectedDate.minusDays(2))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(state.selectedDate.month.getDisplayName(TextStyle.FULL_STANDALONE, Locale.forLanguageTag("sl-SI")) + " ${state.selectedDate.year}",
                            fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                        TextButton(onClick = { showDatePicker = true }, enabled = editable) { Text("Koledar") }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(5) { offset ->
                            val date = firstDay.plusDays(offset.toLong())
                            val selected = date == state.selectedDate
                            OutlinedCard(
                                onClick = { if (!selected) viewModel.selectDate(date) }, enabled = editable,
                                modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, if (selected) BookingGreen else BookingBorder),
                                colors = CardDefaults.outlinedCardColors(containerColor = if (selected) BookingGreen else Color.White)
                            ) {
                                Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("sl-SI")).uppercase(Locale.forLanguageTag("sl-SI")),
                                        style = MaterialTheme.typography.labelSmall, color = if (selected) BookingLime else BookingGreen)
                                    Text(date.dayOfMonth.toString(), style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold, color = if (selected) Color.White else BookingGreen)
                                    Text("${date.monthValue}.", style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) BookingLime else BookingGreen)
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(onClick = { viewModel.selectDate(state.selectedDate.minusDays(1)) },
                            enabled = editable && state.selectedDate.isAfter(today)) { Text("‹ Prejšnji dan") }
                        TextButton(onClick = { viewModel.selectDate(state.selectedDate.plusDays(1)) }, enabled = editable) { Text("Naslednji dan ›") }
                    }

                    // ==============================
                    // TERMINI
                    // ==============================

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Izberi termin",
                            style =
                                MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(
                            onClick = {
                                viewModel.loadTimeSlots()
                            },
                            enabled =
                                !state.loading &&
                                        !state.submitting &&
                                        !state.submissionUncertain
                        ) {
                            Text("Osveži")
                        }
                    }

                    if (state.loading) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            CircularProgressIndicator()

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            Text("Nalagam termine ...")
                        }

                    } else if (state.timeSlots.isEmpty()) {

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                text = if (state.error != null) {
                                    "Terminov ni bilo mogoče prikazati."
                                } else {
                                    "Za izbrani datum ni prihodnjih terminov."
                                },
                                modifier = Modifier.padding(16.dp)
                            )
                        }

                    } else {

                        state.timeSlots
                            .chunked(2)
                            .forEach { slots ->

                                Row(
                                    modifier =
                                        Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {

                                    slots.forEach { slot ->

                                        BookingSlotCard(
                                            slot = slot,
                                            selected =
                                                state.selectedSlotId ==
                                                        slot.id,
                                            enabled =
                                                !state.submitting &&
                                                        !state.submissionUncertain,
                                            onClick = {

                                                viewModel.selectSlot(
                                                    slot.id
                                                )
                                            },
                                            modifier =
                                                Modifier.weight(1f)
                                        )
                                    }

                                    if (slots.size == 1) {

                                        Spacer(
                                            modifier =
                                                Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                    }


                    // ==============================
                    // UDELEŽENCI
                    // ==============================

                    if (state.selectedSlot != null) {

                        HorizontalDivider()

                        Text(
                            text = "Število udeležencev",
                            style =
                                MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        if (
                            service.serviceType ==
                            "group_training"
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text("Udeleženci")

                                    Text(
                                        text =
                                            "Največ ${state.maxParticipants}",
                                        style =
                                            MaterialTheme.typography.bodySmall
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        viewModel.decreaseParticipants()
                                    },
                                    enabled =
                                        state.participantCount > 1 &&
                                                !state.submitting &&
                                                !state.submissionUncertain
                                ) {
                                    Text("−")
                                }

                                Text(
                                    text =
                                        state.participantCount.toString(),
                                    modifier =
                                        Modifier.padding(horizontal = 16.dp),
                                    style =
                                        MaterialTheme.typography.titleLarge
                                )

                                OutlinedButton(
                                    onClick = {
                                        viewModel.increaseParticipants()
                                    },
                                    enabled =
                                        state.participantCount <
                                                state.maxParticipants &&
                                                !state.submitting &&
                                                !state.submissionUncertain
                                ) {
                                    Text("+")
                                }
                            }

                        } else {

                            Text(
                                "Rezervacija vključuje en celoten termin."
                            )
                        }


                        // ==============================
                        // PLAČILO
                        // ==============================

                        HorizontalDivider()

                        Text(
                            text = "Način plačila",
                            style =
                                MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        PaymentOption(
                            title = "Gotovina na lokaciji",
                            description =
                                "Plačilo ob prihodu na lokacijo.",
                            selected =
                                state.paymentMethod ==
                                        "on_site_cash",
                            enabled =
                                !state.submitting &&
                                        !state.submissionUncertain,
                            onClick = {

                                viewModel.selectPaymentMethod(
                                    "on_site_cash"
                                )
                            }
                        )

                        PaymentOption(
                            title = "Kartica na lokaciji",
                            description =
                                "Plačilo s kartico na lokaciji.",
                            selected =
                                state.paymentMethod ==
                                        "on_site_card",
                            enabled =
                                !state.submitting &&
                                        !state.submissionUncertain,
                            onClick = {

                                viewModel.selectPaymentMethod(
                                    "on_site_card"
                                )
                            }
                        )

                        PaymentOption(
                            title = "Plačilo po računu",
                            description =
                                "Rezervacija čaka na potrditev plačila.",
                            selected =
                                state.paymentMethod == "invoice",
                            enabled =
                                !state.submitting &&
                                        !state.submissionUncertain,
                            onClick = {

                                viewModel.selectPaymentMethod(
                                    "invoice"
                                )
                            }
                        )

                        if (state.paymentMethod == "invoice") {

                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor =
                                        MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {

                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement =
                                        Arrangement.spacedBy(4.dp)
                                ) {

                                    Text(
                                        text = "Plačilo po računu",
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        "Prejem računa mora biti evidentiran v 48 urah od rezervacije."
                                    )

                                    Text(
                                        "Rok za plačilo je 24 ur od evidentiranega prejema računa."
                                    )
                                }
                            }
                        }


                        // ==============================
                        // POVZETEK
                        // ==============================

                        HorizontalDivider()

                        Text(
                            text = "Povzetek rezervacije",
                            style =
                                MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(10.dp)
                            ) {

                                BookingSummaryRow(
                                    label = "Storitev",
                                    value = service.title
                                )

                                BookingSummaryRow(
                                    label = "Datum",
                                    value =
                                        BookingDateUtils.formatDate(
                                            state.selectedDate
                                        )
                                )

                                state.selectedSlot?.let { slot ->

                                    BookingSummaryRow(
                                        label = "Termin",
                                        value =
                                            BookingDateUtils.formatTimeRange(
                                                slot.startTime,
                                                slot.endTime
                                            )
                                    )
                                }

                                BookingSummaryRow(
                                    label = "Udeleženci",
                                    value =
                                        state.participantCount.toString()
                                )

                                BookingSummaryRow(
                                    label = "Plačilo",
                                    value =
                                        paymentMethodLabel(
                                            state.paymentMethod
                                        )
                                )

                                HorizontalDivider()

                                BookingSummaryRow(
                                    label = "Cena na termin",
                                    value = String.format(
                                        Locale.forLanguageTag("sl-SI"),
                                        "%.2f €",
                                        service.pricePerSlot
                                    )
                                )
                            }
                        }
                    }


                    // ==============================
                    // NAPAKE
                    // ==============================

                    state.error?.let { message ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.errorContainer
                            )
                        ) {

                            Text(
                                text = message,
                                color =
                                    MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }


                    // ==============================
                    // POTRDITEV
                    // ==============================

                    if (state.submissionUncertain) {

                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Nazaj na storitev")
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )
                }
            }
        }
    }


    // ==============================
    // KOLEDAR
    // ==============================

    if (showDatePicker) {

        val todayMillis = LocalDate.now()
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()

        val datePickerState = rememberDatePickerState(

            initialSelectedDateMillis =
                state.selectedDate
                    .atStartOfDay(ZoneOffset.UTC)
                    .toInstant()
                    .toEpochMilli(),

            selectableDates = object : SelectableDates {

                override fun isSelectableDate(
                    utcTimeMillis: Long
                ): Boolean {

                    return utcTimeMillis >= todayMillis
                }

                override fun isSelectableYear(
                    year: Int
                ): Boolean {

                    return year >= LocalDate.now().year
                }
            }
        )

        DatePickerDialog(

            onDismissRequest = {
                showDatePicker = false
            },

            confirmButton = {

                TextButton(
                    enabled =
                        datePickerState.selectedDateMillis != null,
                    onClick = {

                        datePickerState.selectedDateMillis
                            ?.let { millis ->

                                val date = Instant
                                    .ofEpochMilli(millis)
                                    .atZone(ZoneOffset.UTC)
                                    .toLocalDate()

                                viewModel.selectDate(date)
                            }

                        showDatePicker = false
                    }
                ) {
                    Text("Potrdi")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text("Prekliči")
                }
            }

        ) {

            DatePicker(
                state = datePickerState,
                showModeToggle = false
            )
        }
    }


    // ==============================
    // POTRDITVENO OKNO
    // ==============================

    if (showConfirmation) {

        AlertDialog(

            onDismissRequest = {
                showConfirmation = false
            },

            title = {
                Text("Potrditev rezervacije")
            },

            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        "Ali želite potrditi izbrano rezervacijo?"
                    )

                    Text(
                        state.service?.title.orEmpty(),
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        BookingDateUtils.formatDate(
                            state.selectedDate
                        )
                    )

                    state.selectedSlot?.let { slot ->

                        Text(
                            BookingDateUtils.formatTimeRange(
                                slot.startTime,
                                slot.endTime
                            )
                        )
                    }

                    Text(
                        "Udeleženci: ${state.participantCount}"
                    )

                    Text(
                        paymentMethodLabel(
                            state.paymentMethod
                        )
                    )
                }
            },

            confirmButton = {

                Button(
                    enabled = state.canSubmit,
                    onClick = {

                        showConfirmation = false

                        viewModel.submitBooking()
                    }
                ) {
                    Text("Potrdi")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showConfirmation = false
                    }
                ) {
                    Text("Prekliči")
                }
            }
        )
    }
}


// ==============================
// KARTICA TERMINA
// ==============================

@Composable
private fun BookingSlotCard(
    slot: TimeSlotDto,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val available = slot.availableSpots

    val future =
        BookingDateUtils.isFuture(slot.startTime)

    val selectable =
        enabled &&
                future &&
                available != null &&
                available > 0

    val containerColor = when {

        selected ->
            BookingMint

        !selectable ->
            MaterialTheme.colorScheme.surfaceVariant

        else ->
            Color.White
    }

    OutlinedCard(
        modifier = modifier,
        onClick = onClick,
        enabled = selectable,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (selected) BookingGreen else BookingBorder),
        colors = CardDefaults.outlinedCardColors(
            containerColor = containerColor
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment =
                Alignment.CenterHorizontally,
            verticalArrangement =
                Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = BookingDateUtils.formatTimeRange(
                    slot.startTime,
                    slot.endTime
                ),
                style =
                    MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = when {

                    !future ->
                        "Termin se je začel"

                    available == null ->
                        "Razpoložljivost ni znana"

                    available <= 0 ->
                        "Zasedeno"

                    else ->
                        "Prosta mesta: $available"
                },
                style =
                    MaterialTheme.typography.bodySmall,
                color = if (
                    available != null &&
                    available > 0 &&
                    future
                ) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )

            val start = BookingDateUtils.parseInstant(slot.startTime)
            val end = BookingDateUtils.parseInstant(slot.endTime)
            if (start != null && end != null && end.isAfter(start)) {
                Text("${java.time.Duration.between(start, end).toMinutes()} min",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (selected) {

                Text(
                    text = "✓ Izbrano",
                    style =
                        MaterialTheme.typography.labelMedium,
                    color =
                        MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}


// ==============================
// NAČIN PLAČILA
// ==============================

@Composable
private fun PaymentOption(
    title: String,
    description: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (selected) BookingGreen else BookingBorder),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (selected) {
                BookingMint
            } else {
                Color.White
            }
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    enabled = enabled,
                    onClick = onClick
                )
                .padding(8.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            RadioButton(
                selected = selected,
                onClick = null,
                enabled = enabled
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
            ) {

                Text(
                    text = title,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = description,
                    style =
                        MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}


// ==============================
// VRSTICA POVZETKA
// ==============================

@Composable
private fun BookingSummaryRow(
    label: String,
    value: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = label,
            color =
                MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = value,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1.3f)
        )
    }
}


// ==============================
// USPEŠNA REZERVACIJA
// ==============================

@Composable
private fun BookingSuccessContent(
    booking: BookingDto,
    serviceTitle: String,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment =
            Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        Surface(color = BookingLime, shape = RoundedCornerShape(40.dp)) {
            Box(Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                Text("✓", style = MaterialTheme.typography.displaySmall, color = BookingGreen)
            }
        }

        Text(
            text = "Rezervacija je ustvarjena!",
            textAlign = TextAlign.Center,
            color = BookingGreen,
            style =
                MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = if (
                booking.bookingStatus == "pending_payment"
            ) {
                "Vaša rezervacija čaka na plačilo."
            } else {
                "Vaša rezervacija je bila uspešno oddana."
            }
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                BookingSummaryRow(
                    label = "Številka rezervacije",
                    value = "#${booking.id}"
                )

                BookingSummaryRow(
                    label = "Storitev",
                    value = serviceTitle
                )

                booking.timeSlot?.let { slot ->

                    BookingSummaryRow(
                        label = "Začetek",
                        value =
                            BookingDateUtils.formatDateTime(
                                slot.startTime
                            )
                    )

                    BookingSummaryRow(
                        label = "Konec",
                        value =
                            BookingDateUtils.formatDateTime(
                                slot.endTime
                            )
                    )
                }

                BookingSummaryRow(
                    label = "Udeleženci",
                    value =
                        booking.participantCount.toString()
                )

                BookingSummaryRow(
                    label = "Način plačila",
                    value =
                        paymentMethodLabel(
                            booking.paymentMethod
                        )
                )

                HorizontalDivider()

                BookingSummaryRow(
                    label = "Status rezervacije",
                    value =
                        bookingStatusLabel(
                            booking.bookingStatus
                        )
                )

                BookingSummaryRow(
                    label = "Status plačila",
                    value =
                        paymentStatusLabel(
                            booking.paymentStatus
                        )
                )
            }
        }

        Button(
            onClick = onFinished,
            colors = ButtonDefaults.buttonColors(containerColor = BookingLime, contentColor = BookingGreen),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("Končaj")
        }
    }
}


// ==============================
// PREVODI STATUSOV
// ==============================

fun paymentMethodLabel(method: String): String {

    return when (method) {

        "on_site_cash" ->
            "Gotovina na lokaciji"

        "on_site_card" ->
            "Kartica na lokaciji"

        "invoice" ->
            "Plačilo po računu"

        else -> method
    }
}

fun bookingStatusLabel(status: String): String {

    return when (status) {

        "confirmed" ->
            "Potrjena"

        "pending_payment" ->
            "Čaka na plačilo"

        "cancelled" ->
            "Preklicana"

        else -> status
    }
}

fun paymentStatusLabel(status: String): String {

    return when (status) {

        "pending" ->
            "Neplačano"

        "paid" ->
            "Plačano"

        "refunded" ->
            "Vrnjeno"

        else -> status
    }
}
