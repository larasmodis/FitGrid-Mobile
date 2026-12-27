package com.example.fitgrid.ui.bookings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.Instant


private val MyGreen = Color(0xFF12372A)
private val MyLime = Color(0xFFD4F478)
private val MyMint = Color(0xFFE0EEE4)
private val MyBackground = Color(0xFFF6F7F4)
private val MyBorder = Color(0xFFDFE4DE)
private val MyMuted = Color(0xFF626D65)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyBookingsScreen(
    viewModel: MyBookingsViewModel,
    onBack: () -> Unit,
    onReview: ((MyBookingItem) -> Unit)? = null
) {

    val state by
    viewModel.state.collectAsStateWithLifecycle()

    var cancellationTarget by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    var cancellationReason by rememberSaveable {
        mutableStateOf("")
    }

    val isCancelling =
        state.cancellingBookingId != null

    LaunchedEffect(viewModel) {
        viewModel.refresh()
    }

    BackHandler {

        if (!isCancelling) {
            onBack()
        }
    }

    Scaffold(
        containerColor = MyBackground,
        topBar = {
            Surface(color = MyBackground) {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onBack, enabled = !isCancelling) { Text("‹ Nazaj", color = MyGreen) }
                    Spacer(Modifier.weight(1f))
                    Text("FitGrid.", color = MyGreen, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { viewModel.refresh() }, enabled = !state.loading && !isCancelling) {
                        Text("Osveži", color = MyGreen)
                    }
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Moje rezervacije", style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold, color = MyGreen, textAlign = TextAlign.Center)
                Text("Tvoj čas za šport.", color = MyMuted, style = MaterialTheme.typography.bodyMedium)
            }
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                color = Color(0xFFE9EDE8), shape = RoundedCornerShape(14.dp)
            ) {
                Row(Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(
                        Triple(BookingTab.UPCOMING, "Prihodnje", state.upcomingBookings.size),
                        Triple(BookingTab.PAST, "Pretekle", state.pastBookings.size),
                        Triple(BookingTab.CANCELLED, "Preklicane", state.cancelledBookings.size)
                    ).forEach { (tab, label, count) ->
                        val selected = state.selectedTab == tab
                        Surface(
                            onClick = { viewModel.selectTab(tab) }, enabled = !isCancelling,
                            modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp),
                            color = if (selected) Color.White else Color.Transparent
                        ) {
                            Column(Modifier.padding(vertical = 10.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(label, color = if (selected) MyGreen else MyMuted,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                                Text(count.toString(), color = MyMuted, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // ==============================
            // OBVESTILA
            // ==============================

            state.successMessage?.let { message ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.primaryContainer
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
                            color =
                                MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        TextButton(
                            onClick = {
                                viewModel.clearMessages()
                            }
                        ) {
                            Text("Zapri")
                        }
                    }
                }
            }

            state.actionError?.let { message ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.errorContainer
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
                            color =
                                MaterialTheme.colorScheme.onErrorContainer
                        )

                        TextButton(
                            onClick = {
                                viewModel.clearMessages()
                            }
                        ) {
                            Text("Zapri")
                        }
                    }
                }
            }


            // ==============================
            // VSEBINA ZASLONA
            // ==============================

            when {

                state.loading -> {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment =
                            Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            CircularProgressIndicator()

                            Spacer(
                                modifier =
                                    Modifier.height(16.dp)
                            )

                            Text("Nalagam rezervacije ...")
                        }
                    }
                }


                state.error != null -> {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(24.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.Center
                    ) {

                        Text(
                            text = state.error.orEmpty(),
                            color =
                                MaterialTheme.colorScheme.error
                        )

                        Spacer(
                            modifier =
                                Modifier.height(16.dp)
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


                state.visibleBookings.isEmpty() -> {

                    EmptyBookingsContent(
                        tab = state.selectedTab,
                        modifier = Modifier.weight(1f)
                    )
                }


                else -> {

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding =
                            PaddingValues(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        if (state.selectedTab == BookingTab.UPCOMING) {
                            item(key = "next-heading") {
                                Text("NASLEDNJA REZERVACIJA", color = MyMuted, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        items(
                            items = state.visibleBookings,
                            key = { it.booking.id }
                        ) { item ->

                            if (state.selectedTab == BookingTab.UPCOMING &&
                                state.visibleBookings.size > 1 && item.booking.id == state.visibleBookings[1].booking.id) {
                                Text("OSTALE REZERVACIJE", color = MyMuted, style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(bottom = 10.dp, top = 4.dp))
                            }
                            MyBookingCard(
                                item = item,

                                isCancelling =
                                    state.cancellingBookingId ==
                                            item.booking.id,

                                actionsEnabled =
                                    !isCancelling,

                                onCancel = {

                                    cancellationReason = ""

                                    cancellationTarget =
                                        item.booking.id
                                },

                                onReview = if (onReview != null) {
                                    {
                                        onReview.invoke(item)
                                    }
                                } else {
                                    null
                                }
                            )
                        }
                    }
                }
            }
        }
    }


    // ==============================
    // POTRDITEV PREKLICA
    // ==============================

    val target = state.bookings.firstOrNull {

        it.booking.id == cancellationTarget
    }

    if (target != null) {

        AlertDialog(

            onDismissRequest = {

                cancellationTarget = null
                cancellationReason = ""
            },

            title = {
                Text("Preklic rezervacije")
            },

            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        "Ali ste prepričani, da želite preklicati rezervacijo?"
                    )

                    Text(
                        text =
                            target.service?.title
                                ?: "Rezervacija #${target.booking.id}",
                        fontWeight = FontWeight.Bold
                    )

                    target.booking.timeSlot?.let { slot ->

                        Text(
                            BookingDateUtils.formatDateTime(
                                slot.startTime
                            )
                        )
                    }

                    OutlinedTextField(
                        value = cancellationReason,
                        onValueChange = { value ->

                            if (value.length <= 500) {

                                cancellationReason = value
                            }
                        },
                        label = {
                            Text("Razlog za preklic")
                        },
                        placeholder = {
                            Text("Neobvezno")
                        },
                        supportingText = {
                            Text(
                                "${cancellationReason.length}/500"
                            )
                        },
                        modifier =
                            Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4
                    )

                    if (
                        target.booking.paymentStatus ==
                        "paid"
                    ) {

                        Text(
                            text =
                                "Preklic rezervacije ne pomeni samodejnega vračila denarja.",
                            color =
                                MaterialTheme.colorScheme.error,
                            style =
                                MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },

            confirmButton = {

                Button(
                    enabled =
                        target.canCancel &&
                                !state.loading &&
                                !isCancelling,
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            MaterialTheme.colorScheme.error,
                        contentColor =
                            MaterialTheme.colorScheme.onError
                    ),
                    onClick = {

                        val bookingId =
                            target.booking.id

                        val reason =
                            cancellationReason

                        cancellationTarget = null
                        cancellationReason = ""

                        viewModel.cancelBooking(
                            bookingId = bookingId,
                            reason = reason
                        )
                    }
                ) {
                    Text("Prekliči rezervacijo")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {

                        cancellationTarget = null
                        cancellationReason = ""
                    }
                ) {
                    Text("Obdrži rezervacijo")
                }
            }
        )
    }
}


// ==============================
// KARTICA REZERVACIJE
// ==============================

@Composable
private fun MyBookingCard(
    item: MyBookingItem,
    isCancelling: Boolean,
    actionsEnabled: Boolean,
    onCancel: () -> Unit,
    onReview: (() -> Unit)? = null
) {

    val booking = item.booking
    val service = item.service
    val slot = booking.timeSlot

    val start = item.startTime?.atZone(ZoneId.systemDefault())
    val locale = Locale.forLanguageTag("sl-SI")
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MyBorder),
        colors = CardDefaults.outlinedCardColors(containerColor = Color.White, contentColor = Color(0xFF19271E))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(color = if (item.isPast || item.isCancelled) MyBackground else MyMint,
                    shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.width(58.dp).padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(start?.format(DateTimeFormatter.ofPattern("MMM", locale))?.uppercase(locale) ?: "DATUM",
                            style = MaterialTheme.typography.labelSmall, color = MyMuted)
                        Text(start?.dayOfMonth?.toString() ?: "–", style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold, color = MyGreen)
                        Text(start?.format(DateTimeFormatter.ofPattern("EEE", locale))?.uppercase(locale) ?: "–",
                            style = MaterialTheme.typography.labelSmall, color = MyMuted)
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(service?.title ?: "Podatki o storitvi niso na voljo", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold, color = MyGreen)
                    service?.let {
                        Text(it.venueName, style = MaterialTheme.typography.bodySmall, color = MyMuted)
                        Text(it.location, style = MaterialTheme.typography.bodySmall, color = MyMuted)
                    }
                    Text(if (slot != null) BookingDateUtils.formatTimeRange(slot.startTime, slot.endTime)
                    else "Podatki o terminu niso na voljo.", style = MaterialTheme.typography.bodyMedium, color = MyGreen)
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BookingStatusTag(booking.bookingStatus)
                Spacer(Modifier.weight(1f))
                Text("#${booking.id}", color = MyMuted, style = MaterialTheme.typography.labelSmall)
            }
            HorizontalDivider(color = MyBorder)
            MyBookingInfoRow(
                label = "Udeleženci",
                value =
                    booking.participantCount.toString()
            )

            HorizontalDivider()


            // ==============================
            // PLAČILO
            // ==============================

            MyBookingInfoRow(
                label = "Način plačila",
                value =
                    paymentMethodLabel(
                        booking.paymentMethod
                    )
            )

            MyBookingInfoRow(
                label = "Status plačila",
                value =
                    paymentStatusLabel(
                        booking.paymentStatus
                    )
            )

            if (
                booking.paymentMethod == "invoice" &&
                booking.bookingStatus == "pending_payment" &&
                booking.paymentStatus == "pending"
            ) {

                InvoiceInformation(item)
            }


            // ==============================
            // PREKLICANA REZERVACIJA
            // ==============================

            if (item.isCancelled) {

                HorizontalDivider()

                booking.cancelledBy?.let { cancelledBy ->

                    MyBookingInfoRow(
                        label = "Preklical",
                        value = when (cancelledBy) {

                            "user" -> "Uporabnik"

                            "owner" -> "Lastnik"

                            "system" -> "Sistem"

                            else -> cancelledBy
                        }
                    )
                }

                booking.cancellationReason
                    ?.takeIf { it.isNotBlank() }
                    ?.let { reason ->

                        Text(
                            text = "Razlog za preklic",
                            fontWeight = FontWeight.Medium
                        )

                        Text(reason)
                    }
            }


            // ==============================
            // PREKLIC AKTIVNE REZERVACIJE
            // ==============================

            if (
                !item.isCancelled &&
                !item.isPast
            ) {

                HorizontalDivider()

                OutlinedButton(
                    onClick = onCancel,
                    enabled =
                        item.canCancel &&
                                actionsEnabled,
                    modifier =
                        Modifier.fillMaxWidth(),
                    colors =
                        ButtonDefaults.outlinedButtonColors(
                            contentColor =
                                MaterialTheme.colorScheme.error
                        )
                ) {

                    if (isCancelling) {

                        CircularProgressIndicator(
                            modifier =
                                Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )

                        Spacer(
                            modifier =
                                Modifier.width(8.dp)
                        )

                        Text("Preklicujem ...")

                    } else {

                        Text("Prekliči rezervacijo")
                    }
                }

                if (!item.canCancel) {

                    Text(
                        text = if (item.startTime == null) {
                            "Roka za preklic ni mogoče preveriti."
                        } else {
                            "Preklic je mogoč najpozneje 24 ur pred začetkom termina."
                        },
                        style =
                            MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }


            // ==============================
            // PRETEKLA REZERVACIJA
            // ==============================

            // ==============================
// PRETEKLA REZERVACIJA
// ==============================

            if (item.isPast && !item.isCancelled) {

                HorizontalDivider()

                Text(
                    text = "Termin je zaključen.",
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.primary
                )


                // ==============================
                // OCENJEVANJE STORITVE
                // ==============================

                val canReview =
                    item.endTime?.isBefore(Instant.now()) == true &&
                            !item.isCancelled &&
                            slot != null

                if (canReview && onReview != null) {

                    Button(

                        onClick = onReview,

                        enabled = actionsEnabled,

                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MyLime, contentColor = MyGreen)
                    ) {

                        Text("★")

                        Spacer(
                            modifier = Modifier.width(8.dp)
                        )

                        Text("Oceni storitev")
                    }

                    Text(

                        text =
                            "Delite svojo izkušnjo s storitvijo.",

                        style =
                            MaterialTheme.typography.bodySmall,

                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}


// ==============================
// INFORMACIJE O RAČUNU
// ==============================

@Composable
private fun InvoiceInformation(
    item: MyBookingItem
) {

    val booking = item.booking

    val deadline = item.invoiceDeadline

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.secondaryContainer
        )
    ) {

        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement =
                Arrangement.spacedBy(6.dp)
        ) {

            if (booking.invoiceReceivedAt == null) {

                Text(
                    text = "Čakanje na evidentiranje prejema računa",
                    fontWeight = FontWeight.Bold
                )

                deadline?.let {

                    Text(
                        text = "Rok za evidentiranje prejema: " +
                                BookingDateUtils.formatDateTime(
                                    it.toString()
                                )
                    )
                }

                Text(
                    text =
                        "Če prejem računa ni evidentiran v 48 urah od rezervacije, se rezervacija prekliče.",
                    style =
                        MaterialTheme.typography.bodySmall
                )

            } else {

                Text(
                    text = "Čakanje na plačilo",
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Prejem računa: " +
                            BookingDateUtils.formatDateTime(
                                booking.invoiceReceivedAt
                            )
                )

                deadline?.let {

                    Text(
                        text = "Rok za plačilo: " +
                                BookingDateUtils.formatDateTime(
                                    it.toString()
                                ),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (
                deadline != null &&
                !deadline.isAfter(Instant.now())
            ) {

                Text(
                    text =
                        "Rok je potekel. Osvežite rezervacije za aktualen status.",
                    color =
                        MaterialTheme.colorScheme.error,
                    style =
                        MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}


// ==============================
// STATUS REZERVACIJE
// ==============================

@Composable
private fun BookingStatusTag(
    status: String
) {

    val containerColor = when (status) {

        "confirmed" ->
            MyMint

        "pending_payment" ->
            Color(0xFFF8EDD6)

        "cancelled" ->
            MaterialTheme.colorScheme.errorContainer

        else ->
            MaterialTheme.colorScheme.surfaceVariant
    }

    val contentColor = when (status) {

        "confirmed" ->
            MyGreen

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
        shape = MaterialTheme.shapes.small
    ) {

        Text(
            text = bookingStatusLabel(status),
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 6.dp
            ),
            style =
                MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium
        )
    }
}


// ==============================
// VRSTICA PODATKOV
// ==============================

@Composable
private fun MyBookingInfoRow(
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
            modifier = Modifier.weight(1f),
            color =
                MaterialTheme.colorScheme.onSurfaceVariant,
            style =
                MaterialTheme.typography.bodyMedium
        )

        Text(
            text = value,
            modifier = Modifier.weight(1.3f),
            fontWeight = FontWeight.Medium,
            style =
                MaterialTheme.typography.bodyMedium
        )
    }
}


// ==============================
// PRAZEN SEZNAM
// ==============================

@Composable
private fun EmptyBookingsContent(
    tab: BookingTab,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment =
            Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.Center
    ) {

        Surface(color = MyMint, shape = RoundedCornerShape(28.dp)) {
            Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                Text("–", color = MyGreen, style = MaterialTheme.typography.headlineMedium)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = when (tab) {

                BookingTab.UPCOMING ->
                    "Ni prihodnjih rezervacij."

                BookingTab.PAST ->
                    "Ni preteklih rezervacij."

                BookingTab.CANCELLED ->
                    "Ni preklicanih rezervacij."
            },
            style =
                MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = when (tab) {

                BookingTab.UPCOMING ->
                    "Raziščite športne storitve in rezervirajte termin."

                BookingTab.PAST ->
                    "Zaključeni termini bodo prikazani tukaj."

                BookingTab.CANCELLED ->
                    "Tukaj bodo prikazane vaše preklicane rezervacije."
            },
            color =
                MaterialTheme.colorScheme.onSurfaceVariant,
            style =
                MaterialTheme.typography.bodyMedium
        )
    }
}
