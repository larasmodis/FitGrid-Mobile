
package com.example.fitgrid.ui.reviews

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitgrid.data.remote.ReviewDto
import com.example.fitgrid.ui.bookings.BookingDateUtils


private val EditorStarColor = Color(0xFF31563D)
private val EditorGreen = Color(0xFF12372A)
private val EditorLime = Color(0xFFD4F478)
private val EditorBackground = Color(0xFFF6F7F4)
private val EditorBorder = Color(0xFFE3E7E1)


// ==============================
// GLAVNI ZASLON ZA ODDAJO OCENE
// ==============================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewEditorScreen(

    viewModel: ReviewEditorViewModel,

    onBack: () -> Unit,

    onFinished: () -> Unit

) {

    val state by
    viewModel.state.collectAsStateWithLifecycle()


    var showConfirmation by rememberSaveable(
        state.bookingId
    ) {

        mutableStateOf(false)
    }


    var showDiscardDialog by rememberSaveable(
        state.bookingId
    ) {

        mutableStateOf(false)
    }


    // ==============================
    // ZAPIRANJE OBRAZCA
    // ==============================

    fun requestBack() {

        if (state.submitting) return

        if (state.submitted) {

            onFinished()

        } else if (state.submissionUncertain) {

            onBack()

        } else if (
            state.rating != 0 ||
            state.comment.isNotBlank()
        ) {

            showDiscardDialog = true

        } else {

            onBack()
        }
    }


    // Sistemski gumb Nazaj.

    BackHandler {

        if (!state.submitting) {

            requestBack()
        }
    }


    // ==============================
    // OSNOVNA STRUKTURA ZASLONA
    // ==============================

    Scaffold(
        containerColor = EditorBackground,
        topBar = {
            Surface(color = EditorBackground) {
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { requestBack() }, enabled = !state.submitting,
                        border = BorderStroke(1.dp, EditorBorder)) { Text("‹ Nazaj", color = EditorGreen) }
                    Spacer(Modifier.weight(1f))
                    Text("FitGrid.", color = EditorGreen, fontWeight = FontWeight.Bold)
                }
            }
        },
        bottomBar = {
            if (!state.submitted && !state.submissionUncertain && state.serviceId != null && state.bookingId != null && state.userId != null) {
                Surface(color = Color.White) {
                    Column(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(16.dp)) {
                        Button(onClick = { showConfirmation = true }, enabled = state.canSubmit,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EditorLime, contentColor = EditorGreen)) {
                            if (state.submitting) {
                                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(10.dp))
                                Text("Oddajam oceno ...")
                            } else Text("Oddaj oceno", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)

        ) {

            val submittedReview =
                state.submittedReview


            when {


                // ==============================
                // USPEŠNO ODDANA OCENA
                // ==============================

                submittedReview != null -> {

                    ReviewSuccessContent(

                        review = submittedReview,

                        serviceTitle =
                            state.serviceTitle,

                        onFinished = onFinished
                    )
                }


                // ==============================
                // NEVELJAVNO STANJE
                // ==============================

                state.serviceId == null ||
                        state.bookingId == null ||
                        state.userId == null -> {

                    Text(

                        text =
                            "Ocenjevanje te storitve ni mogoče.",

                        color =
                            MaterialTheme.colorScheme.error
                    )

                    Button(

                        onClick = onBack,

                        modifier =
                            Modifier.fillMaxWidth()

                    ) {

                        Text("Nazaj")
                    }
                }


                // ==============================
                // OBRAZEC ZA OCENJEVANJE
                // ==============================

                else -> {

                    ReviewEditorForm(

                        state = state,

                        onRatingSelected = {
                            viewModel.selectRating(it)
                        },

                        onCommentChanged = {
                            viewModel.updateComment(it)
                        },

                        onBack = {
                            requestBack()
                        }
                    )
                }
            }
        }
    }


    // ==============================
    // POTRDITEV ODDAJE OCENE
    // ==============================

    if (
        showConfirmation &&
        state.canSubmit
    ) {

        AlertDialog(

            onDismissRequest = {

                showConfirmation = false
            },

            title = {

                Text("Oddaj oceno?")
            },

            text = {

                Column(

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)

                ) {

                    Text(

                        text =
                            "Ali želite oddati oceno za " +
                                    "storitev ${state.serviceTitle}?"
                    )

                    ReviewStars(

                        rating = state.rating,

                        fontSize = 26
                    )

                    Text(

                        text =
                            "${state.rating}/5 – ${state.ratingLabel}",

                        fontWeight =
                            FontWeight.SemiBold
                    )

                    if (state.comment.isNotBlank()) {

                        Text(

                            text =
                                state.comment.trim().take(200) +
                                        if (
                                            state.comment.trim().length > 200
                                        ) {
                                            "..."
                                        } else {
                                            ""
                                        }
                        )
                    }

                    Text(

                        text =
                            "Oddane ocene trenutno ni mogoče urejati.",

                        style =
                            MaterialTheme.typography.bodySmall,

                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },

            confirmButton = {

                Button(

                    onClick = {

                        showConfirmation = false

                        viewModel.submitReview()
                    },

                    enabled = state.canSubmit

                ) {

                    Text("Oddaj")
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


    // ==============================
    // ZAVRŽENJE NEODDANE OCENE
    // ==============================

    if (
        showDiscardDialog &&
        !state.submitting &&
        !state.submitted &&
        !state.submissionUncertain
    ) {

        AlertDialog(

            onDismissRequest = {

                showDiscardDialog = false
            },

            title = {

                Text("Zavrzi oceno?")
            },

            text = {

                Text(

                    "Izbrana ocena in napisani komentar " +
                            "ne bosta shranjena."
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        showDiscardDialog = false

                        onBack()
                    }

                ) {

                    Text(

                        text = "Zavrzi",

                        color =
                            MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        showDiscardDialog = false
                    }

                ) {

                    Text("Nadaljuj urejanje")
                }
            }
        )
    }
}


// ==============================
// OBRAZEC ZA OCENJEVANJE
// ==============================

@Composable
private fun ReviewEditorForm(

    state: ReviewEditorUiState,

    onRatingSelected: (Int) -> Unit,

    onCommentChanged: (String) -> Unit,

    onBack: () -> Unit

) {

    val editingEnabled =

        !state.submitting &&

                !state.submitted &&

                !state.submissionUncertain


    // ==============================
    // PODATKI O STORITVI
    // ==============================

    Column(Modifier.fillMaxWidth().padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Kako je bilo?", style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold, color = EditorGreen)
        Text("Tvoja izkušnja pomaga drugim pri izbiri športnih aktivnosti.",
            style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, EditorBorder)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("OCENJUJEŠ", style = MaterialTheme.typography.labelSmall, color = EditorGreen)
            Text(state.serviceTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = EditorGreen)
            Text("Zaključena rezervacija #${state.bookingId}", style = MaterialTheme.typography.bodySmall)
        }
    }

    // ==============================
    // IZBIRA OCENE
    // ==============================

    OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.outlinedCardColors(containerColor = Color.White), border = BorderStroke(1.dp, EditorBorder)) {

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

                text =
                    "Tvoja ocena",

                style =
                    MaterialTheme.typography.titleMedium,

                fontWeight =
                    FontWeight.SemiBold,

                textAlign =
                    TextAlign.Center
            )


            RatingSelector(

                rating = state.rating,

                enabled = editingEnabled,

                onRatingSelected = onRatingSelected
            )


            Text(

                text = state.ratingLabel,

                style =
                    MaterialTheme.typography.titleMedium,

                fontWeight =
                    FontWeight.Bold,

                color = if (state.ratingValid) {

                    MaterialTheme.colorScheme.primary

                } else {

                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )


            if (state.ratingValid) {

                Text(

                    text = "${state.rating} od 5",

                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }


    // ==============================
    // VNOS KOMENTARJA
    // ==============================

    Text(

        text = "Tvoja izkušnja",

        style =
            MaterialTheme.typography.titleMedium,

        fontWeight =
            FontWeight.SemiBold
    )


    OutlinedTextField(

        value = state.comment,

        onValueChange = onCommentChanged,

        enabled = editingEnabled,

        modifier = Modifier.fillMaxWidth(),

        label = {

            Text("Komentar (neobvezno)")
        },

        placeholder = {

            Text("Zapiši svoje mnenje ...")
        },

        shape = RoundedCornerShape(14.dp),
        minLines = 4,

        maxLines = 8,

        isError = !state.commentValid,

        supportingText = {

            Row(

                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween

            ) {

                Text(

                    text = if (state.commentValid) {

                        "Največ 2000 znakov"

                    } else {

                        "Komentar je predolg."
                    },

                    modifier =
                        Modifier.weight(1f)
                )

                Text(

                    text =
                        "${state.comment.length}/2000",

                    color = if (state.commentValid) {

                        MaterialTheme.colorScheme.onSurfaceVariant

                    } else {

                        MaterialTheme.colorScheme.error
                    }
                )
            }
        }
    )


    // ==============================
    // OBVESTILO O JAVNOSTI OCENE
    // ==============================

    Text(

        text =
            "Vaše ime, ocena in komentar bodo vidni " +
                    "drugim uporabnikom. Komentar ni obvezen.",

        style =
            MaterialTheme.typography.bodySmall,

        color =
            MaterialTheme.colorScheme.onSurfaceVariant
    )


    // ==============================
    // PRIKAZ NAPAKE
    // ==============================

    if (state.error != null) {

        Card(

            modifier = Modifier.fillMaxWidth(),

            colors = CardDefaults.cardColors(

                containerColor =
                    MaterialTheme.colorScheme.errorContainer
            )

        ) {

            Text(

                text = state.error.orEmpty(),

                modifier =
                    Modifier.padding(16.dp),

                color =
                    MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }


    // ==============================
    // NEJASEN REZULTAT ODDAJE
    // ==============================

    if (state.submissionUncertain) {

        OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.outlinedCardColors(containerColor = Color.White), border = BorderStroke(1.dp, EditorBorder)) {

            Column(

                modifier = Modifier.padding(16.dp),

                verticalArrangement =
                    Arrangement.spacedBy(8.dp)

            ) {

                Text(

                    text =
                        "Preverite obstoječe ocene",

                    fontWeight =
                        FontWeight.Bold
                )

                Text(

                    text =
                        "Pred ponovno oddajo odprite " +
                                "podrobnosti storitve in preverite, " +
                                "ali je bila vaša ocena že shranjena."
                )
            }
        }

        Button(

            onClick = onBack,

            modifier =
                Modifier.fillMaxWidth()

        ) {

            Text("Nazaj")
        }

    }
}

// ==============================
// INTERAKTIVNE ZVEZDICE
// ==============================

@Composable
private fun RatingSelector(

    rating: Int,

    enabled: Boolean,

    onRatingSelected: (Int) -> Unit

) {

    Row(

        modifier =
            Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.Center,

        verticalAlignment =
            Alignment.CenterVertically

    ) {

        for (star in 1..5) {
            val scale by animateFloatAsState(targetValue = if (star == rating) 1.14f else 1f,
                animationSpec = tween(180), label = "starScale")

            IconButton(

                onClick = {

                    onRatingSelected(star)
                },

                enabled = enabled,

                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .semantics {

                        contentDescription =
                            "Ocena $star od 5"

                        selected =
                            rating == star
                    }

            ) {

                Text(

                    text = if (star <= rating) {

                        "★"

                    } else {

                        "☆"
                    },

                    modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale },
                    fontSize = 34.sp,

                    color = if (star <= rating) {

                        EditorStarColor

                    } else {

                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}


// ==============================
// USPEŠNO ODDANA OCENA
// ==============================

@Composable
private fun ReviewSuccessContent(

    review: ReviewDto,

    serviceTitle: String,

    onFinished: () -> Unit

) {

    Column(

        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.spacedBy(16.dp)

    ) {

        Surface(

            modifier =
                Modifier.size(88.dp),

            shape =
                androidx.compose.foundation.shape.CircleShape,

            color =
                EditorLime

        ) {

            Box(

                contentAlignment =
                    Alignment.Center

            ) {

                Text(

                    text = "✓",

                    fontSize = 48.sp,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        EditorGreen
                )
            }
        }


        Text(

            text = "Ocena je uspešno oddana!",

            style =
                MaterialTheme.typography.headlineSmall,

            fontWeight =
                FontWeight.Bold,

            textAlign =
                TextAlign.Center
        )


        Text(

            text =
                "Hvala, ker ste delili svojo izkušnjo.",

            textAlign =
                TextAlign.Center,

            color =
                MaterialTheme.colorScheme.onSurfaceVariant
        )


        // ==============================
        // POVZETEK ODDANE OCENE
        // ==============================

        OutlinedCard(

            modifier =
                Modifier.fillMaxWidth()

        ) {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                Text(

                    text = serviceTitle,

                    style =
                        MaterialTheme.typography.titleLarge,

                    fontWeight =
                        FontWeight.Bold,

                    textAlign =
                        TextAlign.Center
                )


                ReviewStars(

                    rating = review.rating,

                    fontSize = 30
                )


                Text(

                    text = "${review.rating}/5",

                    fontWeight =
                        FontWeight.SemiBold
                )


                if (!review.comment.isNullOrBlank()) {

                    HorizontalDivider()

                    Text(

                        text = review.comment.orEmpty(),

                        textAlign =
                            TextAlign.Center
                    )
                }


                Text(

                    text =
                        BookingDateUtils.formatDateTime(
                            review.createdAt
                        ),

                    style =
                        MaterialTheme.typography.bodySmall,

                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }


        Button(

            onClick = onFinished,
            colors = ButtonDefaults.buttonColors(containerColor = EditorLime, contentColor = EditorGreen),
            shape = RoundedCornerShape(14.dp),

            modifier =
                Modifier.fillMaxWidth()

        ) {

            Text("Končaj")
        }
    }
}
