
package com.example.fitgrid.ui.reviews

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fitgrid.data.remote.ReviewDto
import com.example.fitgrid.data.remote.UserDto
import com.example.fitgrid.ui.bookings.BookingDateUtils
import java.util.Locale
import kotlin.math.roundToInt


private val StarColor = Color(0xFFB77D18)
private val ReviewsGreen = Color(0xFF12372A)
private val ReviewsMint = Color(0xFFE0EEE4)
private val ReviewsBorder = Color(0xFFE3E7E1)


// ==============================
// GLAVNI PRIKAZ OCEN
// ==============================

@Composable
fun ReviewsScreen(

    serviceId: Int,

    user: UserDto?,

    onLogin: (() -> Unit)? = null,

    modifier: Modifier = Modifier,

    viewModel: ReviewsViewModel = viewModel(
        key = "reviews-$serviceId-${user?.id}"
    )

) {

    val state by
    viewModel.state.collectAsStateWithLifecycle()


    // Naložimo ocene samo za prijavljenega uporabnika.

    LaunchedEffect(serviceId, user?.id) {

        viewModel.open(
            serviceId = serviceId,
            userId = user?.id
        )
    }


    // Ob zapustitvi zaslona počistimo podatke.

    DisposableEffect(viewModel) {

        onDispose {
            viewModel.clear()
        }
    }


    Column(

        modifier = modifier.fillMaxWidth(),

        verticalArrangement =
            Arrangement.spacedBy(10.dp)

    ) {


        // ==============================
        // NASLOV
        // ==============================

        Row(

            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically

        ) {

            Text(

                text = "Ocene in komentarji",

                style =
                    MaterialTheme.typography.titleLarge,

                fontWeight = FontWeight.Bold,

                modifier = Modifier.weight(1f)
            )

            if (user != null) {

                TextButton(

                    onClick = {
                        viewModel.refresh()
                    },

                    enabled =
                        !state.loading &&
                                state.serviceId == serviceId &&
                                state.userId == user.id

                ) {

                    Text("Osveži")
                }
            }
        }


        // ==============================
        // PREVERJANJE DOSTOPA
        // ==============================

        if (user == null) {

            GuestReviewsContent(
                onLogin = onLogin
            )

        } else {

            when {


                // ==============================
                // NALAGANJE
                // ==============================

                state.loading ||
                        state.serviceId != serviceId ||
                        state.userId != user.id -> {

                    Column(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)

                    ) {

                        CircularProgressIndicator()

                        Text("Nalagam ocene ...")
                    }
                }


                // ==============================
                // NAPAKA
                // ==============================

                state.error != null -> {

                    ReviewsErrorContent(

                        message =
                            state.error.orEmpty(),

                        onRetry = {
                            viewModel.refresh()
                        }
                    )
                }


                // ==============================
                // STORITEV BREZ OCEN
                // ==============================

                state.reviews.isEmpty() -> {

                    EmptyReviewsContent()
                }


                // ==============================
                // USPEŠNO NALOŽENE OCENE
                // ==============================

                else -> {

                    RatingSummary(
                        state = state
                    )

                    HorizontalDivider()

                    Text(

                        text =
                            "Mnenja uporabnikov (${state.reviewCount})",

                        style =
                            MaterialTheme.typography.titleMedium,

                        fontWeight =
                            FontWeight.SemiBold
                    )


                    // Prikažemo vse pridobljene ocene.

                    state.reviews.forEach { review ->

                        key(review.id) {

                            ReviewCard(
                                review = review,

                                isOwnReview =
                                    review.userId == user.id
                            )
                        }
                    }
                }
            }
        }
    }
}


// ==============================
// PRIKAZ ZA GOSTA
// ==============================

@Composable
private fun GuestReviewsContent(

    onLogin: (() -> Unit)?

) {

    OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.outlinedCardColors(containerColor = Color.White), border = BorderStroke(1.dp, ReviewsBorder)) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(10.dp)

        ) {

            Text(

                text = "○",

                fontSize = 24.sp
            )

            Text(

                text =
                    "Vsebina za prijavljene uporabnike",

                style =
                    MaterialTheme.typography.titleMedium,

                fontWeight =
                    FontWeight.Bold,

                textAlign =
                    TextAlign.Center
            )

            Text(

                text =
                    "Prijavite se za ogled ocen " +
                            "in izkušenj drugih uporabnikov.",

                color =
                    MaterialTheme.colorScheme.onSurfaceVariant,

                textAlign =
                    TextAlign.Center
            )

            if (onLogin != null) {

                Button(

                    onClick = onLogin,

                    modifier =
                        Modifier.fillMaxWidth()

                ) {

                    Text("Prijavi se")
                }
            }
        }
    }
}


// ==============================
// PRAZEN SEZNAM OCEN
// ==============================

@Composable
private fun EmptyReviewsContent() {

    OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.outlinedCardColors(containerColor = Color.White), border = BorderStroke(1.dp, ReviewsBorder)) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(8.dp)

        ) {

            Text(

                text = "☆☆☆☆☆",

                fontSize = 30.sp,

                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(

                text = "Storitev še nima ocen.",

                style =
                    MaterialTheme.typography.titleMedium,

                fontWeight =
                    FontWeight.SemiBold,

                textAlign =
                    TextAlign.Center
            )

            Text(

                text =
                    "Oceno lahko oddate po " +
                            "zaključenem obisku storitve.",

                textAlign =
                    TextAlign.Center,

                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}


// ==============================
// PRIKAZ NAPAKE
// ==============================

@Composable
private fun ReviewsErrorContent(

    message: String,

    onRetry: () -> Unit

) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(

            containerColor =
                MaterialTheme.colorScheme.errorContainer
        )

    ) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(10.dp)

        ) {

            Text(

                text = message,

                color =
                    MaterialTheme.colorScheme.onErrorContainer,

                textAlign =
                    TextAlign.Center
            )

            OutlinedButton(

                onClick = onRetry

            ) {

                Text("Poskusi znova")
            }
        }
    }
}


// ==============================
// POVZETEK VSEH OCEN
// ==============================

@Composable
private fun RatingSummary(

    state: ReviewsUiState

) {

    val average =
        state.averageRating ?: return

    OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = Color.White), border = BorderStroke(1.dp, ReviewsBorder)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(Modifier.weight(0.85f), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(String.format(Locale.forLanguageTag("sl-SI"), "%.1f", average),
                    fontSize = 40.sp, fontWeight = FontWeight.Bold, color = ReviewsGreen)
                ReviewStars(rating = average.roundToInt(), fontSize = 15)
                Text(reviewCountLabel(state.reviewCount), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(Modifier.weight(1.15f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                for (rating in 5 downTo 1) {
                    RatingDistributionRow(rating, state.ratingDistribution[rating] ?: 0, state.ratingFraction(rating))
                }
            }
        }
    }
}

// ==============================
// POSAMEZNA VRSTICA GRAFA
// ==============================

@Composable
private fun RatingDistributionRow(

    rating: Int,

    count: Int,

    fraction: Float

) {

    Row(

        modifier = Modifier.fillMaxWidth(),

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(5.dp)

    ) {

        Text(

            text = "$rating ★",

            color = StarColor,

            fontWeight =
                FontWeight.Medium,

            modifier =
                Modifier.width(32.dp)
        )

        LinearProgressIndicator(

            progress = {
                fraction.coerceIn(0f, 1f)
            },

            modifier = Modifier
                .weight(1f)
                .height(5.dp),

            color = ReviewsGreen,

            trackColor =
                MaterialTheme.colorScheme.surfaceVariant
        )

        Text(

            text = count.toString(),

            modifier =
                Modifier.widthIn(min = 32.dp),

            textAlign =
                TextAlign.End,

            style =
                MaterialTheme.typography.bodySmall
        )
    }
}


// ==============================
// KARTICA POSAMEZNE OCENE
// ==============================

@Composable
private fun ReviewCard(

    review: ReviewDto,

    isOwnReview: Boolean

) {

    OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.outlinedCardColors(containerColor = Color.White), border = BorderStroke(1.dp, ReviewsBorder)) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(10.dp)

        ) {


            // ==============================
            // AVTOR OCENE
            // ==============================

            Row(

                modifier =
                    Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)

            ) {


                // Avatar z začetnico imena.

                Surface(

                    modifier =
                        Modifier.size(44.dp),

                    shape = CircleShape,

                    color =
                        ReviewsMint

                ) {

                    Box(

                        contentAlignment =
                            Alignment.Center

                    ) {

                        Text(

                            text =
                                review.author
                                    .trim()
                                    .firstOrNull()
                                    ?.uppercaseChar()
                                    ?.toString()
                                    ?: "?",

                            fontWeight =
                                FontWeight.Bold,

                            fontSize = 20.sp,

                            color =
                                MaterialTheme.colorScheme
                                    .onPrimaryContainer
                        )
                    }
                }


                // Ime in zvezdice.

                Column(

                    modifier =
                        Modifier.weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)

                ) {

                    Text(

                        text =
                            review.author.ifBlank {
                                "Uporabnik"
                            },

                        style =
                            MaterialTheme.typography.titleMedium,

                        fontWeight =
                            FontWeight.SemiBold
                    )

                    ReviewStars(
                        rating = review.rating,
                        fontSize = 18
                    )
                }
            }


            // ==============================
            // DATUM ODDAJE
            // ==============================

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


            // ==============================
            // LASTNA OCENA
            // ==============================

            if (isOwnReview) {

                Surface(

                    color =
                        MaterialTheme.colorScheme.secondaryContainer,

                    shape =
                        MaterialTheme.shapes.small

                ) {

                    Text(

                        text = "Moja ocena",

                        modifier =
                            Modifier.padding(
                                horizontal = 10.dp,
                                vertical = 4.dp
                            ),

                        style =
                            MaterialTheme.typography.labelMedium,

                        color =
                            MaterialTheme.colorScheme
                                .onSecondaryContainer
                    )
                }
            }


            // ==============================
            // KOMENTAR
            // ==============================

            if (!review.comment.isNullOrBlank()) {

                Text(

                    text = review.comment.orEmpty(),

                    style =
                        MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}


// ==============================
// PRIKAZ ZVEZDIC
// ==============================

@Composable
fun ReviewStars(

    rating: Int,

    fontSize: Int = 20

) {

    val safeRating =
        rating.coerceIn(0, 5)

    Row(

        horizontalArrangement =
            Arrangement.spacedBy(2.dp),

        verticalAlignment =
            Alignment.CenterVertically

    ) {

        for (star in 1..5) {

            Text(

                text = if (star <= safeRating) {
                    "★"
                } else {
                    "☆"
                },

                color = if (star <= safeRating) {

                    StarColor

                } else {

                    MaterialTheme.colorScheme.onSurfaceVariant
                },

                fontSize = fontSize.sp
            )
        }
    }
}


// ==============================
// SLOVENSKO ŠTEVILO OCEN
// ==============================

private fun reviewCountLabel(

    count: Int

): String {

    return when (count % 100) {

        1 -> "$count ocena"

        2 -> "$count oceni"

        3, 4 -> "$count ocene"

        else -> "$count ocen"
    }
}
