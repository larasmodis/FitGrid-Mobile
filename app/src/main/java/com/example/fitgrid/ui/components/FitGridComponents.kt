package com.example.fitgrid.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.fitgrid.ui.theme.*


// ==============================
// FITGRID – LOGOTIP
// ==============================

@Composable
fun FitGridBrand(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Box(
            modifier = Modifier
                .size(if (compact) 36.dp else 52.dp)
                .background(
                    color = ForestGreen,
                    shape = RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {

            Canvas(
                modifier = Modifier.size(
                    if (compact) 22.dp else 32.dp
                )
            ) {

                val gap = size.width * 0.12f
                val cell = (size.width - gap) / 2f
                val radius = cell * 0.22f

                drawRoundRect(
                    color = EnergyLime,
                    topLeft = Offset(0f, 0f),
                    size = Size(cell, cell),
                    cornerRadius = CornerRadius(radius)
                )

                drawRoundRect(
                    color = PureWhite,
                    topLeft = Offset(cell + gap, 0f),
                    size = Size(cell, cell),
                    cornerRadius = CornerRadius(radius)
                )

                drawRoundRect(
                    color = PureWhite,
                    topLeft = Offset(0f, cell + gap),
                    size = Size(cell, cell),
                    cornerRadius = CornerRadius(radius)
                )

                drawRoundRect(
                    color = EnergyLime,
                    topLeft = Offset(
                        cell + gap,
                        cell + gap
                    ),
                    size = Size(cell, cell),
                    cornerRadius = CornerRadius(radius)
                )
            }
        }

        Text(
            text = "FitGrid.",
            style = if (compact) {
                MaterialTheme.typography.headlineSmall
            } else {
                MaterialTheme.typography.displaySmall
            },
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}


// ==============================
// GLAVNI GUMB
// ==============================

@Composable
fun FitGridPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    loadingText: String = "Nalagam ..."
) {

    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp),
        enabled = enabled && !loading,
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(
            horizontal = 20.dp,
            vertical = 14.dp
        )
    ) {

        if (loading) {

            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme
                    .onSurfaceVariant
            )

            Spacer(
                modifier = Modifier.width(10.dp)
            )
        }

        Text(
            text = if (loading) loadingText else text,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center
        )
    }
}


// ==============================
// SEKUNDARNI GUMB
// ==============================

@Composable
fun FitGridSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp),
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(
            horizontal = 20.dp,
            vertical = 14.dp
        )
    ) {

        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center
        )
    }
}


// ==============================
// KARTICA
// ==============================

@Composable
fun FitGridCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {

    val cardColors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    )

    val cardElevation = CardDefaults.cardElevation(
        defaultElevation = 1.dp
    )

    if (onClick != null) {

        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = cardColors,
            elevation = cardElevation
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement =
                    Arrangement.spacedBy(8.dp),
                content = content
            )
        }

    } else {

        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = cardColors,
            elevation = cardElevation
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement =
                    Arrangement.spacedBy(8.dp),
                content = content
            )
        }
    }
}


// ==============================
// NASLOV RAZDELKA
// ==============================

@Composable
fun FitGridSectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )

        if (!subtitle.isNullOrBlank()) {

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme
                    .onSurfaceVariant
            )
        }
    }
}


// ==============================
// VRSTE STATUSOV
// ==============================

enum class FitGridStatusType {

    SUCCESS,
    WARNING,
    ERROR,
    INFO,
    NEUTRAL
}


// ==============================
// OZNAKA STATUSA
// ==============================

@Composable
fun FitGridStatus(
    text: String,
    type: FitGridStatusType,
    modifier: Modifier = Modifier
) {

    val colors = when (type) {

        FitGridStatusType.SUCCESS ->
            SuccessBackground to SuccessGreen

        FitGridStatusType.WARNING ->
            WarningBackground to WarningAmber

        FitGridStatusType.ERROR ->
            ErrorBackground to ErrorRed

        FitGridStatusType.INFO ->
            InfoBackground to InfoBlue

        FitGridStatusType.NEUTRAL ->
            MaterialTheme.colorScheme.surfaceVariant to
                    MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = colors.first,
        contentColor = colors.second
    ) {

        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 6.dp
            ),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}


// ==============================
// NALAGANJE
// ==============================

@Composable
fun FitGridLoadingState(
    modifier: Modifier = Modifier,
    message: String = "Nalagam podatke ..."
) {

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        CircularProgressIndicator(
            modifier = Modifier.size(40.dp),
            strokeWidth = 3.dp
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}


// ==============================
// PRAZNO STANJE
// ==============================

@Composable
fun FitGridEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    symbol: String = "—",
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Box(
            modifier = Modifier
                .size(72.dp)
                .background(
                    color = MaterialTheme.colorScheme
                        .primaryContainer,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = symbol,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme
                    .onPrimaryContainer
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        if (actionText != null && onAction != null) {

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            FitGridSecondaryButton(
                text = actionText,
                onClick = onAction
            )
        }
    }
}


// ==============================
// NAPAKA
// ==============================

@Composable
fun FitGridErrorState(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null
) {

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Box(
            modifier = Modifier
                .size(64.dp)
                .background(
                    color = MaterialTheme.colorScheme
                        .errorContainer,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = "!",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme
                    .onErrorContainer,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "Prišlo je do težave",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        if (onRetry != null) {

            FitGridPrimaryButton(
                text = "Poskusi znova",
                onClick = onRetry
            )
        }
    }
}


// ==============================
// INFORMACIJSKO OBVESTILO
// ==============================

@Composable
fun FitGridNotice(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    type: FitGridStatusType = FitGridStatusType.INFO
) {

    val colors = when (type) {

        FitGridStatusType.SUCCESS ->
            SuccessBackground to SuccessGreen

        FitGridStatusType.WARNING ->
            WarningBackground to WarningAmber

        FitGridStatusType.ERROR ->
            MaterialTheme.colorScheme.errorContainer to
                    MaterialTheme.colorScheme.onErrorContainer

        FitGridStatusType.INFO ->
            InfoBackground to InfoBlue

        FitGridStatusType.NEUTRAL ->
            MaterialTheme.colorScheme.surfaceVariant to
                    MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.first,
        contentColor = colors.second
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            if (!title.isNullOrBlank()) {

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}