package com.example.fitgrid.ui.bookings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale


private val OwnerGreen = Color(0xFF12372A)
private val OwnerLime = Color(0xFFD4F478)
private val OwnerMint = Color(0xFFE0EEE4)
private val OwnerBg = Color(0xFFF6F7F4)
private val OwnerBorder = Color(0xFFDFE4DE)
private val OwnerMuted = Color(0xFF68746B)
private val OwnerInk = Color(0xFF19271E)

// ==============================
// GLAVNI ZASLON
// ==============================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageBookingsScreen(
    viewModel: ManageBookingsViewModel,
    onBack: () -> Unit
) {

    val state by
    viewModel.state.collectAsStateWithLifecycle()

    val service = state.service

    var selectedBookingId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    var selectedAction by rememberSaveable {
        mutableStateOf<ManageBookingAction?>(null)
    }

    var cancellationReason by rememberSaveable {
        mutableStateOf("")
    }

    fun closeDialog() {

        selectedBookingId = null
        selectedAction = null
        cancellationReason = ""
    }

    BackHandler {

        if (!state.busy) {

            if (selectedAction != null) {

                closeDialog()

            } else {

                onBack()
            }
        }
    }

    Scaffold(
        containerColor = OwnerBg,
        topBar = {
            Surface(color = OwnerBg) {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = onBack, enabled = !state.busy,
                        border = BorderStroke(1.dp, OwnerBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = OwnerGreen)) { Text("‹ Nazaj") }
                    Spacer(Modifier.weight(1f))
                    Text("FitGrid.", color = OwnerGreen, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { viewModel.refresh() }, enabled = !state.loading && !state.busy && service != null,
                        colors = ButtonDefaults.textButtonColors(contentColor = OwnerGreen)) { Text("Osveži") }
                }
            }
        }
    ) { padding ->

        if (service == null) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {

                Text("Storitev ni izbrana.")
            }

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {


                // ==============================
                // PODATKI O STORITVI
                // ==============================

                item(key = "service-header") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Rezervacije", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = OwnerGreen)
                        Text("Pregled rezervacij tvoje storitve.", color = OwnerMuted, style = MaterialTheme.typography.bodyMedium)
                        OutlinedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, OwnerBorder),
                            colors = CardDefaults.outlinedCardColors(containerColor = Color.White, contentColor = OwnerInk)
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(6.dp)
                            ) {

                                Text("IZBRANA STORITEV", color = OwnerMuted, style = MaterialTheme.typography.labelSmall)
                                Text(
                                    text = service.title,
                                    style =
                                        MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(service.venueName)

                                Text(service.location)

                                Text(
                                    text = String.format(
                                        Locale.forLanguageTag("sl-SI"),
                                        "%.2f € / termin",
                                        service.pricePerSlot
                                    ),
                                    fontWeight = FontWeight.Medium
                                )

                                Text(
                                    "Kapaciteta: ${service.maxCapacity}"
                                )
                            }
                        }
                    }
                }


                // ==============================
                // USPEŠNO DEJANJE
                // ==============================

                state.successMessage?.let { message ->

                    item(key = "success-message") {

                        ManageBookingMessage(
                            message = message,
                            isError = false,
                            onDismiss = {
                                viewModel.clearMessages()
                            }
                        )
                    }
                }


                // ==============================
                // NAPAKA PRI DEJANJU
                // ==============================

                state.actionError?.let { message ->

                    item(key = "action-error") {

                        ManageBookingMessage(
                            message = message,
                            isError = true,
                            onDismiss = {
                                viewModel.clearMessages()
                            }
                        )
                    }
                }


                // ==============================
                // OBVEZNA OSVEŽITEV
                // ==============================

                if (state.requiresRefresh) {

                    item(key = "refresh-required") {

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.errorContainer
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                Text(
                                    text =
                                        "Pred nadaljevanjem osvežite rezervacije.",
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    "Stanje rezervacije se je morda spremenilo."
                                )

                                Button(
                                    onClick = {
                                        viewModel.refresh()
                                    },
                                    enabled =
                                        !state.loading &&
                                                !state.busy
                                ) {

                                    Text("Osveži rezervacije")
                                }
                            }
                        }
                    }
                }


                // ==============================
                // NALAGANJE
                // ==============================

                if (state.loading) {

                    item(key = "loading") {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            CircularProgressIndicator()

                            Spacer(
                                modifier = Modifier.height(16.dp)
                            )

                            Text("Nalagam rezervacije ...")
                        }
                    }

                } else if (state.error != null) {


                    // ==============================
                    // NAPAKA PRI NALAGANJU
                    // ==============================

                    item(key = "loading-error") {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            Text(
                                text = state.error.orEmpty(),
                                color =
                                    MaterialTheme.colorScheme.error
                            )

                            Button(
                                onClick = {
                                    viewModel.refresh()
                                }
                            ) {

                                Text("Poskusi znova")
                            }
                        }
                    }

                } else {


                    // ==============================
                    // STATISTIKA
                    // ==============================

                    item(key = "statistics") {

                        ManageBookingsStatistics(
                            state = state
                        )
                    }


                    // ==============================
                    // ZAVIHKI
                    // ==============================

                    item(key = "booking-tabs") {

                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE7EBE5)).padding(4.dp).selectableGroup(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val tabs = listOf(
                                Triple(ManageBookingTab.ACTIVE, "Aktivne", state.activeCount),
                                Triple(ManageBookingTab.PAST, "Pretekle", state.pastCount),
                                Triple(ManageBookingTab.CANCELLED, "Preklicane", state.cancelledCount)
                            )
                            tabs.forEach { (tab, label, count) ->
                                val selected = state.selectedTab == tab
                                Column(Modifier.weight(1f).clip(RoundedCornerShape(9.dp))
                                    .background(if (selected) Color.White else Color.Transparent)
                                    .selectable(selected = selected, enabled = !state.busy, role = Role.Tab,
                                        onClick = { viewModel.selectTab(tab) }).padding(vertical = 9.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(label, color = if (selected) OwnerGreen else OwnerMuted,
                                        style = MaterialTheme.typography.labelMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                                    Text(count.toString(), color = OwnerMuted, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }


                    // ==============================
                    // PRAZEN SEZNAM
                    // ==============================

                    if (state.visibleBookings.isEmpty()) {

                        item(key = "empty-bookings") {

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                horizontalAlignment =
                                    Alignment.CenterHorizontally,
                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                Text(
                                    text = when (
                                        state.selectedTab
                                    ) {

                                        ManageBookingTab.ACTIVE ->
                                            "Ni aktivnih rezervacij."

                                        ManageBookingTab.PAST ->
                                            "Ni preteklih rezervacij."

                                        ManageBookingTab.CANCELLED ->
                                            "Ni preklicanih rezervacij."
                                    },
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text =
                                        "Rezervacije se bodo prikazale tukaj.",
                                    color =
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                    } else {


                        // ==============================
                        // KARTICE REZERVACIJ
                        // ==============================

                        items(
                            items = state.visibleBookings,
                            key = { it.booking.id }
                        ) { item ->

                            ManagedBookingCard(
                                item = item,

                                actionsEnabled =
                                    state.actionsEnabled,

                                isProcessing =
                                    state.actionBookingId ==
                                            item.booking.id,

                                currentAction =
                                    state.currentAction,

                                onAction = { action ->

                                    selectedBookingId =
                                        item.booking.id

                                    selectedAction = action

                                    cancellationReason = ""
                                }
                            )
                        }
                    }
                }

                item(key = "bottom-space") {

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )
                }
            }
        }
    }


    // ==============================
    // POTRDITVENO OKNO
    // ==============================

    val targetBooking =
        state.bookings.firstOrNull {

            it.booking.id == selectedBookingId
        }

    val action = selectedAction

    if (
        targetBooking != null &&
        action != null
    ) {

        val allowed = when (action) {

            ManageBookingAction.CANCEL ->
                targetBooking.canCancel

            ManageBookingAction.RECORD_INVOICE ->
                targetBooking.canRecordInvoice

            ManageBookingAction.RECORD_PAYMENT ->
                targetBooking.canRecordPayment

            ManageBookingAction.RECORD_REFUND ->
                targetBooking.canRecordRefund
        }

        ManageBookingActionDialog(

            item = targetBooking,

            action = action,

            cancellationReason =
                cancellationReason,

            onReasonChange = {

                cancellationReason = it
            },

            enabled =
                state.actionsEnabled && allowed,

            onDismiss = {

                closeDialog()
            },

            onConfirm = {

                val bookingId =
                    targetBooking.booking.id

                val reason =
                    cancellationReason.trim()

                closeDialog()

                when (action) {

                    ManageBookingAction.CANCEL -> {

                        viewModel.cancelBooking(
                            bookingId = bookingId,
                            reason = reason
                        )
                    }

                    ManageBookingAction.RECORD_INVOICE -> {

                        viewModel.recordInvoiceReceipt(
                            bookingId
                        )
                    }

                    ManageBookingAction.RECORD_PAYMENT -> {

                        viewModel.recordPayment(
                            bookingId
                        )
                    }

                    ManageBookingAction.RECORD_REFUND -> {

                        viewModel.recordRefund(
                            bookingId
                        )
                    }
                }
            }
        )
    }
}


// ==============================
// STATISTIKA REZERVACIJ
// ==============================

@Composable
private fun ManageBookingsStatistics(
    state: ManageBookingsUiState
) {

    var details by rememberSaveable(state.service?.id) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Pregled rezervacij", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OwnerGreen, modifier = Modifier.weight(1f))
            TextButton(onClick = { details = !details }) { Text(if (details) "Manj" else "Več", color = OwnerGreen) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ManageBookingStatisticCard("Aktivne", state.activeCount, Modifier.weight(1f))
            ManageBookingStatisticCard("Čakajo na plačilo", state.pendingPaymentCount, Modifier.weight(1f))
        }
        if (details) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ManageBookingStatisticCard("Vse rezervacije", state.totalCount, Modifier.weight(1f))
                ManageBookingStatisticCard("Pretekle", state.pastCount, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ManageBookingStatisticCard("Preklicane", state.cancelledCount, Modifier.weight(1f))
                ManageBookingStatisticCard("Plačane", state.paidCount, Modifier.weight(1f))
            }
            ManageBookingStatisticCard("Evidentirana vračila", state.refundedCount, Modifier.fillMaxWidth())
        }
    }
}


@Composable
private fun ManageBookingStatisticCard(
    title: String,
    value: Int,
    modifier: Modifier = Modifier
) {

    OutlinedCard(
        modifier = modifier, shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, OwnerBorder),
        colors = CardDefaults.outlinedCardColors(containerColor = Color.White, contentColor = OwnerInk)
    ) {

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement =
                Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = value.toString(),
                style =
                    MaterialTheme.typography.headlineMedium,
                color =
                    MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = title,
                style =
                    MaterialTheme.typography.bodyMedium
            )
        }
    }
}


// ==============================
// KARTICA POSAMEZNE REZERVACIJE
// ==============================

@Composable
private fun ManagedBookingCard(
    item: ManagedBookingItem,
    actionsEnabled: Boolean,
    isProcessing: Boolean,
    currentAction: ManageBookingAction?,
    onAction: (ManageBookingAction) -> Unit
) {

    val booking = item.booking

    val slot = booking.timeSlot

    var expanded by rememberSaveable(booking.id) { mutableStateOf(false) }
    val open = expanded || isProcessing
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, OwnerBorder),
        colors = CardDefaults.outlinedCardColors(containerColor = Color.White, contentColor = OwnerInk)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.fillMaxWidth().clickable { expanded = !expanded }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = OwnerMint) {
                        Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                            Text("#", color = OwnerGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Uporabnik #${booking.userId}", fontWeight = FontWeight.SemiBold, color = OwnerInk)
                        Text("Rezervacija #${booking.id}", style = MaterialTheme.typography.bodySmall, color = OwnerMuted)
                    }
                    Text(if (open) "⌃" else "⌄", color = OwnerGreen, style = MaterialTheme.typography.titleLarge)
                }
                if (slot != null) {
                    Text(BookingDateUtils.formatDateTime(slot.startTime), style = MaterialTheme.typography.bodySmall, color = OwnerMuted)
                    Text(BookingDateUtils.formatTimeRange(slot.startTime, slot.endTime), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OwnerGreen)
                } else Text("Podatki o terminu niso na voljo.", color = OwnerMuted)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ManagedBookingStatus(booking.bookingStatus)
                    ManagedPaymentStatus(booking.paymentStatus)
                }
            }
            if (open) {
                HorizontalDivider(color = OwnerBorder)
                Text(
                    "Število udeležencev: ${booking.participantCount}"
                )

                Text(
                    text = "Rezervirano: " +
                            BookingDateUtils.formatDateTime(
                                booking.bookedAt
                            ),
                    style =
                        MaterialTheme.typography.bodySmall,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider(color = OwnerBorder)


                // ==============================
                // PODATKI O PLAČILU
                // ==============================

                Text(
                    text = "Plačilo",
                    style =
                        MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Način plačila: " +
                            paymentMethodLabel(
                                booking.paymentMethod
                            )
                )




                // ==============================
                // PODATKI O RAČUNU
                // ==============================

                if (item.isInvoicePayment) {

                    val invoiceReceivedAt =
                        booking.invoiceReceivedAt

                    if (invoiceReceivedAt != null) {

                        Text(
                            text = "Račun prejet: " +
                                    BookingDateUtils.formatDateTime(
                                        invoiceReceivedAt
                                    )
                        )

                    } else {

                        Text(
                            text =
                                "Prejem računa še ni evidentiran.",
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    item.invoiceDeadline?.let { deadline ->

                        val deadlineLabel =
                            if (invoiceReceivedAt == null) {

                                "Rok za evidentiranje prejema računa"

                            } else {

                                "Rok za plačilo"
                            }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color =
                                if (item.invoiceDeadlineExpired) {

                                    MaterialTheme.colorScheme.errorContainer

                                } else {

                                    Color(0xFFF5E9DB)
                                }
                        ) {

                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(4.dp)
                            ) {

                                Text(
                                    text = deadlineLabel,
                                    fontWeight = FontWeight.Medium
                                )

                                Text(
                                    BookingDateUtils.formatDateTime(
                                        deadline.toString()
                                    )
                                )

                                if (item.invoiceDeadlineExpired) {

                                    Text(
                                        text =
                                            "Rok je potekel. Osvežite rezervacije.",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }


                // ==============================
                // PODATKI O PREKLICU
                // ==============================

                if (item.isCancelled) {

                    HorizontalDivider(color = OwnerBorder)

                    Text(
                        text = "Podatki o preklicu",
                        style =
                            MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    val cancelledByLabel =
                        when (booking.cancelledBy) {

                            "user", "athlete" ->
                                "Uporabnik"

                            "owner" ->
                                "Lastnik"

                            "system" ->
                                "Sistem"

                            "admin" ->
                                "Administrator"

                            else ->
                                booking.cancelledBy
                                    ?: "Ni podatka"
                        }

                    Text(
                        "Preklical: $cancelledByLabel"
                    )

                    Text(
                        "Razlog: " +
                                (
                                        booking.cancellationReason
                                            ?.takeIf {
                                                it.isNotBlank()
                                            }
                                            ?: "Ni naveden."
                                        )
                    )

                } else if (item.isPast) {

                    Text(
                        text = "Termin je zaključen.",
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }


                // ==============================
                // DEJANJA LASTNIKA
                // ==============================

                val hasActions =
                    item.canRecordInvoice ||
                            item.canRecordPayment ||
                            item.canRecordRefund ||
                            item.canCancel

                if (hasActions || isProcessing) {

                    HorizontalDivider(color = OwnerBorder)

                    Text(
                        text = "Upravljanje rezervacije",
                        style =
                            MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }


                // ==============================
                // IZVAJANJE ZAHTEVE
                // ==============================

                if (isProcessing) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )

                        Text(
                            when (currentAction) {

                                ManageBookingAction.CANCEL ->
                                    "Preklicujem rezervacijo ..."

                                ManageBookingAction.RECORD_INVOICE ->
                                    "Evidentiram prejem računa ..."

                                ManageBookingAction.RECORD_PAYMENT ->
                                    "Evidentiram plačilo ..."

                                ManageBookingAction.RECORD_REFUND ->
                                    "Evidentiram vračilo ..."

                                null ->
                                    "Shranjujem spremembe ..."
                            }
                        )
                    }
                }


                // ==============================
                // EVIDENTIRAJ PREJEM RAČUNA
                // ==============================

                if (item.canRecordInvoice) {

                    OutlinedButton(
                        onClick = {

                            onAction(
                                ManageBookingAction.RECORD_INVOICE
                            )
                        },
                        enabled = actionsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Evidentiraj prejem računa")
                    }
                }


                // ==============================
                // OZNAČI KOT PLAČANO
                // ==============================

                if (item.canRecordPayment) {

                    Button(
                        onClick = {

                            onAction(
                                ManageBookingAction.RECORD_PAYMENT
                            )
                        },
                        enabled = actionsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OwnerLime, contentColor = OwnerGreen)
                    ) {

                        Text("Označi kot plačano")
                    }
                }


                // ==============================
                // EVIDENTIRAJ VRAČILO
                // ==============================

                if (item.canRecordRefund) {

                    Button(
                        onClick = {

                            onAction(
                                ManageBookingAction.RECORD_REFUND
                            )
                        },
                        enabled = actionsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OwnerLime, contentColor = OwnerGreen)
                    ) {

                        Text("Evidentiraj vračilo")
                    }
                }


                // ==============================
                // PREKLIČI REZERVACIJO
                // ==============================

                if (item.canCancel) {

                    OutlinedButton(
                        onClick = {

                            onAction(
                                ManageBookingAction.CANCEL
                            )
                        },
                        enabled = actionsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                contentColor =
                                    MaterialTheme.colorScheme.error
                            )
                    ) {

                        Text("Prekliči rezervacijo")
                    }
                }

                if (item.isRefunded) {

                    Text(
                        text = "Vračilo denarja je evidentirano.",
                        color =
                            MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}


// ==============================
// STANJE REZERVACIJE
// ==============================

@Composable
private fun ManagedBookingStatus(
    status: String
) {

    val containerColor = when (status) {

        "confirmed" ->
            OwnerMint

        "pending_payment" ->
            Color(0xFFF5E9DB)

        "cancelled" ->
            MaterialTheme.colorScheme.errorContainer

        else ->
            MaterialTheme.colorScheme.surfaceVariant
    }

    val contentColor = when (status) {

        "confirmed" ->
            OwnerGreen

        "pending_payment" ->
            Color(0xFF805A16)

        "cancelled" ->
            MaterialTheme.colorScheme.onErrorContainer

        else ->
            MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(8.dp)
    ) {

        Text(
            text = bookingStatusLabel(status),
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 6.dp
            ),
            fontWeight = FontWeight.Medium,
            style =
                MaterialTheme.typography.labelLarge
        )
    }
}


// ==============================
// STANJE PLAČILA
// ==============================

@Composable
private fun ManagedPaymentStatus(
    status: String
) {

    val containerColor = when (status) {

        "paid" ->
            OwnerMint

        "pending" ->
            Color(0xFFF5E9DB)

        "refunded" ->
            OwnerMint

        else ->
            MaterialTheme.colorScheme.surfaceVariant
    }

    val contentColor = when (status) {

        "paid" ->
            OwnerGreen

        "pending" ->
            Color(0xFF805A16)

        "refunded" ->
            OwnerGreen

        else ->
            MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(8.dp)
    ) {

        Text(
            text = paymentStatusLabel(status),
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 6.dp
            ),
            fontWeight = FontWeight.Medium,
            style =
                MaterialTheme.typography.labelLarge
        )
    }
}


// ==============================
// POTRDITVENA OKNA
// ==============================

@Composable
private fun ManageBookingActionDialog(
    item: ManagedBookingItem,
    action: ManageBookingAction,
    cancellationReason: String,
    onReasonChange: (String) -> Unit,
    enabled: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {

    val title = when (action) {

        ManageBookingAction.CANCEL ->
            "Prekliči rezervacijo"

        ManageBookingAction.RECORD_INVOICE ->
            "Evidentiraj prejem računa"

        ManageBookingAction.RECORD_PAYMENT ->
            "Potrdi plačilo"

        ManageBookingAction.RECORD_REFUND ->
            "Potrdi vračilo denarja"
    }

    val description = when (action) {

        ManageBookingAction.CANCEL ->
            "Ali ste prepričani, da želite preklicati to rezervacijo?"

        ManageBookingAction.RECORD_INVOICE ->
            "Potrdite, da je uporabnik račun dejansko prejel. Od evidentiranega prejema ima uporabnik 24 ur za plačilo."

        ManageBookingAction.RECORD_PAYMENT ->
            "Potrdite, da je bilo plačilo za rezervacijo opravljeno. Aplikacija bo evidentirala stanje plačila."

        ManageBookingAction.RECORD_REFUND ->
            "Potrdite vračilo denarja uporabniku. Aplikacija bo evidentirala stanje vračila."
    }

    val confirmLabel = when (action) {

        ManageBookingAction.CANCEL ->
            "Prekliči rezervacijo"

        ManageBookingAction.RECORD_INVOICE ->
            "Potrdi prejem"

        ManageBookingAction.RECORD_PAYMENT ->
            "Potrdi plačilo"

        ManageBookingAction.RECORD_REFUND ->
            "Potrdi vračilo"
    }

    val reasonValid =
        cancellationReason.isNotBlank() &&
                cancellationReason.trim().length <= 500

    val canConfirm =
        enabled &&
                (
                        action != ManageBookingAction.CANCEL ||
                                reasonValid
                        )

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {

            Text(title)
        },

        text = {

            Column(
                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                ),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Text(description)

                Text(
                    text =
                        "Rezervacija #${item.booking.id}",
                    fontWeight = FontWeight.Bold
                )

                item.booking.timeSlot?.let { slot ->

                    Text(
                        BookingDateUtils.formatDateTime(
                            slot.startTime
                        )
                    )

                    Text(
                        BookingDateUtils.formatTimeRange(
                            slot.startTime,
                            slot.endTime
                        )
                    )
                }

                if (
                    action == ManageBookingAction.CANCEL
                ) {

                    OutlinedTextField(
                        value = cancellationReason,

                        onValueChange = { value ->

                            if (value.length <= 500) {

                                onReasonChange(value)
                            }
                        },

                        modifier = Modifier.fillMaxWidth(),

                        enabled = enabled,

                        label = {

                            Text("Razlog za preklic *")
                        },

                        placeholder = {

                            Text("Vnesite razlog ...")
                        },

                        minLines = 3,

                        maxLines = 5,

                        supportingText = {

                            Text(
                                "${cancellationReason.length}/500"
                            )
                        }
                    )

                    Text(
                        text = "Razlog za preklic je obvezen.",
                        style =
                            MaterialTheme.typography.bodySmall
                    )

                    if (item.isPaid) {

                        Text(
                            text =
                                "Rezervacija je že plačana. Preklic ne izvede samodejnega vračila denarja.",
                            color =
                                MaterialTheme.colorScheme.error
                        )
                    }
                }

                if (
                    action ==
                    ManageBookingAction.RECORD_PAYMENT ||
                    action ==
                    ManageBookingAction.RECORD_REFUND
                ) {

                    Text(
                        text =
                            "Gre za simulacijo oziroma evidenco plačila. Aplikacija ne izvede dejanskega prenosa denarja.",
                        style =
                            MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!enabled) {

                    Text(
                        text =
                            "Dejanje trenutno ni na voljo. Zaprite okno in osvežite rezervacije.",
                        color =
                            MaterialTheme.colorScheme.error
                    )
                }
            }
        },

        confirmButton = {

            Button(
                onClick = onConfirm,
                enabled = canConfirm,
                colors =
                    if (
                        action == ManageBookingAction.CANCEL
                    ) {

                        ButtonDefaults.buttonColors(
                            containerColor =
                                MaterialTheme.colorScheme.error,
                            contentColor =
                                MaterialTheme.colorScheme.onError
                        )

                    } else {
                        ButtonDefaults.buttonColors(containerColor = OwnerLime, contentColor = OwnerGreen)
                    }
            ) {

                Text(confirmLabel)
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text("Nazaj")
            }
        }
    )
}


// ==============================
// OBVESTILA
// ==============================

@Composable
private fun ManageBookingMessage(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit
) {

    val containerColor =
        if (isError) {

            MaterialTheme.colorScheme.errorContainer

        } else {

            OwnerMint
        }

    val contentColor =
        if (isError) {

            MaterialTheme.colorScheme.onErrorContainer

        } else {

            OwnerGreen
        }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        )
    ) {

        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = message,
                modifier = Modifier.weight(1f),
                color = contentColor
            )

            TextButton(
                onClick = onDismiss
            ) {

                Text("Zapri")
            }
        }
    }
}
