package com.example.fitgrid.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.example.fitgrid.ui.theme.*


// ==============================
// NAVIGACIJSKI ZAVIHKI
// ==============================

enum class FitGridTab(
    val label: String
) {

    DISCOVER("Odkrij"),

    OFFER("Ponudba"),

    BOOKINGS("Rezervacije"),

    PROFILE("Profil"),

    LOGIN("Prijava")
}


// ==============================
// SPODNJA NAVIGACIJA
// ==============================

@Composable
fun FitGridBottomBar(
    userRole: String?,
    selectedTab: FitGridTab,
    onTabSelected: (FitGridTab) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    bookingsEnabled: Boolean = true
) {

    // Zavihek je odvisen od uporabniške vloge.

    val tabs = when (userRole) {

        "athlete" -> listOf(
            FitGridTab.DISCOVER,
            FitGridTab.BOOKINGS,
            FitGridTab.PROFILE
        )

        "owner" -> listOf(
            FitGridTab.DISCOVER,
            FitGridTab.OFFER,
            FitGridTab.BOOKINGS,
            FitGridTab.PROFILE
        )

        null -> listOf(
            FitGridTab.DISCOVER,
            FitGridTab.LOGIN
        )

        else -> listOf(
            FitGridTab.DISCOVER,
            FitGridTab.PROFILE
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp
    ) {

        Column {

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {

                tabs.forEach { tab ->

                    val selected = selectedTab == tab

                    val tabEnabled =
                        enabled &&
                                (
                                        tab != FitGridTab.BOOKINGS ||
                                                bookingsEnabled
                                        )

                    NavigationBarItem(

                        selected = selected,

                        enabled = tabEnabled,

                        onClick = {
                            onTabSelected(tab)
                        },

                        icon = {

                            val iconColor = when {

                                !tabEnabled ->
                                    MaterialTheme.colorScheme
                                        .onSurface.copy(alpha = 0.38f)

                                selected ->
                                    DeepGreen

                                else ->
                                    MaterialTheme.colorScheme
                                        .onSurfaceVariant
                            }

                            FitGridNavigationIcon(
                                tab = tab,
                                color = iconColor
                            )
                        },

                        label = {

                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography
                                    .labelSmall,
                                maxLines = 1
                            )
                        },

                        alwaysShowLabel = true,

                        colors = NavigationBarItemDefaults.colors(

                            selectedIconColor = DeepGreen,

                            selectedTextColor =
                                MaterialTheme.colorScheme.primary,

                            indicatorColor = EnergyLime,

                            unselectedIconColor =
                                MaterialTheme.colorScheme
                                    .onSurfaceVariant,

                            unselectedTextColor =
                                MaterialTheme.colorScheme
                                    .onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}


// ==============================
// NAVIGACIJSKE IKONE
// ==============================

@Composable
private fun FitGridNavigationIcon(
    tab: FitGridTab,
    color: Color,
    modifier: Modifier = Modifier
) {

    Canvas(
        modifier = modifier.size(24.dp)
    ) {

        val factor = size.minDimension / 24f

        val stroke = Stroke(
            width = 1.8f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        scale(
            scaleX = factor,
            scaleY = factor,
            pivot = Offset.Zero
        ) {

            when (tab) {

                // ==============================
                // ODKRIJ – KOMPAS
                // ==============================

                FitGridTab.DISCOVER -> {

                    drawCircle(
                        color = color,
                        radius = 9f,
                        center = Offset(12f, 12f),
                        style = stroke
                    )

                    val needle = Path().apply {

                        moveTo(16.5f, 7.5f)
                        lineTo(14f, 14f)
                        lineTo(7.5f, 16.5f)
                        lineTo(10f, 10f)
                        close()
                    }

                    drawPath(
                        path = needle,
                        color = color,
                        style = stroke
                    )
                }


                // ==============================
                // PONUDBA – MREŽA
                // ==============================

                FitGridTab.OFFER -> {

                    for (x in listOf(3f, 13f)) {

                        for (y in listOf(3f, 13f)) {

                            drawRoundRect(
                                color = color,
                                topLeft = Offset(x, y),
                                size = Size(8f, 8f),
                                cornerRadius = CornerRadius(1.8f),
                                style = stroke
                            )
                        }
                    }
                }


                // ==============================
                // REZERVACIJE – KOLEDAR
                // ==============================

                FitGridTab.BOOKINGS -> {

                    drawRoundRect(
                        color = color,
                        topLeft = Offset(3f, 5f),
                        size = Size(18f, 16f),
                        cornerRadius = CornerRadius(2f),
                        style = stroke
                    )

                    drawLine(
                        color = color,
                        start = Offset(7f, 2.5f),
                        end = Offset(7f, 7f),
                        strokeWidth = 1.8f,
                        cap = StrokeCap.Round
                    )

                    drawLine(
                        color = color,
                        start = Offset(17f, 2.5f),
                        end = Offset(17f, 7f),
                        strokeWidth = 1.8f,
                        cap = StrokeCap.Round
                    )

                    drawLine(
                        color = color,
                        start = Offset(3f, 10f),
                        end = Offset(21f, 10f),
                        strokeWidth = 1.8f
                    )

                    val check = Path().apply {

                        moveTo(8f, 15f)
                        lineTo(11f, 18f)
                        lineTo(16f, 13f)
                    }

                    drawPath(
                        path = check,
                        color = color,
                        style = stroke
                    )
                }


                // ==============================
                // PROFIL – UPORABNIK
                // ==============================

                FitGridTab.PROFILE -> {

                    drawCircle(
                        color = color,
                        radius = 4f,
                        center = Offset(12f, 7f),
                        style = stroke
                    )

                    val shoulders = Path().apply {

                        moveTo(4f, 21f)
                        lineTo(4f, 19f)

                        cubicTo(
                            4f, 12f,
                            20f, 12f,
                            20f, 19f
                        )

                        lineTo(20f, 21f)
                    }

                    drawPath(
                        path = shoulders,
                        color = color,
                        style = stroke
                    )
                }


                // ==============================
                // PRIJAVA – VHOD
                // ==============================

                FitGridTab.LOGIN -> {

                    val door = Path().apply {

                        moveTo(12f, 3f)
                        lineTo(20f, 3f)
                        lineTo(20f, 21f)
                        lineTo(12f, 21f)
                    }

                    drawPath(
                        path = door,
                        color = color,
                        style = stroke
                    )

                    val arrow = Path().apply {

                        moveTo(10f, 7f)
                        lineTo(15f, 12f)
                        lineTo(10f, 17f)
                    }

                    drawPath(
                        path = arrow,
                        color = color,
                        style = stroke
                    )

                    drawLine(
                        color = color,
                        start = Offset(3f, 12f),
                        end = Offset(15f, 12f),
                        strokeWidth = 1.8f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}