package com.example.fitgrid.ui.services

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fitgrid.R
import com.example.fitgrid.data.remote.ServiceDto
import com.example.fitgrid.data.remote.UserDto
import com.example.fitgrid.ui.reviews.ReviewsScreen
import java.util.Locale
import java.text.Normalizer

private val DetailGreen = Color(0xFF12372A)
private val DetailLime = Color(0xFFD4F478)
private val DetailBackground = Color(0xFFF6F7F4)
private val DetailInk = Color(0xFF19271E)
private val DetailMuted = Color(0xFF626D65)
private val DetailBorder = Color(0xFFE3E7E1)

@Composable
fun ServiceDetailScreen(
    serviceId: Int,
    onBack: () -> Unit,
    user: UserDto? = null,
    onBook: ((ServiceDto) -> Unit)? = null,
    onLogin: (() -> Unit)? = null,
    viewModel: ServiceDetailViewModel = viewModel(key = "detail-$serviceId")
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(serviceId) { viewModel.loadService(serviceId) }
    BackHandler { onBack() }

    Scaffold(containerColor = DetailBackground) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = onBack, border = BorderStroke(1.dp, DetailBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = DetailGreen)) {
                    Text("‹ Nazaj")
                }
                Spacer(Modifier.weight(1f))
                Text("FitGrid.", color = DetailGreen, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
            when (val current = state) {
                ServiceDetailUiState.Loading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        CircularProgressIndicator(color = DetailGreen)
                        Text("Nalagam podrobnosti storitve ...", color = DetailMuted)
                    }
                }
                is ServiceDetailUiState.Error -> Column(Modifier.fillMaxWidth().weight(1f).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(current.message, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { viewModel.loadService(serviceId) }) { Text("Poskusi znova") }
                }
                is ServiceDetailUiState.Success -> {
                    val service = current.service
                    val canBook = !current.offline && user != null && user.role in listOf("athlete", "owner") && user.id != service.ownerId && onBook != null
                    val isOwnService = user != null && user.role == "owner" && user.id == service.ownerId
                    val type = when (service.serviceType) {
                        "court" -> "Najem igrišča"
                        "group_training" -> "Skupinska vadba"
                        "individual" -> "Individualna vadba"
                        else -> service.serviceType
                    }
                    Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        if (current.offline) {
                            DetailPanel {
                                Text("Ni internetne povezave.", fontWeight = FontWeight.Bold, color = DetailInk)
                                Text("Prikazani so zadnji shranjeni podatki. Rezervacije in ocene trenutno niso na voljo.", color = DetailMuted)
                                OutlinedButton(onClick = { viewModel.loadService(serviceId) }) { Text("Osveži") }
                            }
                        }
                        Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFE0EEE4), modifier = Modifier.fillMaxWidth()) {
                            Box(Modifier.height(144.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                val illustration = detailIllustration(service)
                                if (illustration != null) Image(painterResource(illustration), contentDescription = null, modifier = Modifier.fillMaxSize().padding(8.dp), contentScale = ContentScale.Fit)
                                else Text(service.sport, color = DetailGreen, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${service.sport.uppercase(Locale.ROOT)} · ${type.uppercase(Locale.ROOT)}", color = DetailGreen, style = MaterialTheme.typography.labelMedium)
                            Text(service.title, color = DetailInk, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Text(service.venueName, color = DetailInk, style = MaterialTheme.typography.titleMedium)
                            Text(service.location, color = DetailMuted, style = MaterialTheme.typography.bodyMedium)
                            if (user != null && !current.offline) {
                                val rating = service.averageRating
                                if (rating != null && service.reviewCount > 0) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Text("★", color = Color(0xFFB77D18))
                                        Text(String.format(Locale.forLanguageTag("sl-SI"), "%.1f", rating), fontWeight = FontWeight.Bold, color = DetailInk)
                                        Text("(${service.reviewCount} ${detailReviewLabel(service.reviewCount)})", color = DetailMuted)
                                    }
                                } else Text("Še brez ocen", color = DetailMuted, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        HorizontalDivider(color = DetailBorder)
                        Text("O aktivnosti", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = DetailInk)
                        Text(service.description?.takeIf { it.isNotBlank() } ?: "Opis storitve ni na voljo.", color = DetailMuted, style = MaterialTheme.typography.bodyLarge)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DetailPanel(Modifier.weight(1f)) {
                                DetailMetricIcon(clock = false)
                                Text("Kapaciteta", color = DetailMuted, style = MaterialTheme.typography.labelMedium)
                                Text(detailCapacityLabel(service.maxCapacity), color = DetailInk, fontWeight = FontWeight.SemiBold)
                            }
                            DetailPanel(Modifier.weight(1f)) {
                                DetailMetricIcon(clock = true)
                                Text("Trajanje termina", color = DetailMuted, style = MaterialTheme.typography.labelMedium)
                                Text(current.durationLabel, color = DetailInk, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        when {
                            current.offline -> Unit
                            user == null -> DetailPanel { Text("Za rezervacijo termina se morate prijaviti.", color = DetailMuted) }
                            isOwnService -> DetailPanel {
                                Text("Moja storitev", fontWeight = FontWeight.Bold, color = DetailGreen)
                                Text("Lastne storitve ne morete rezervirati.", color = DetailMuted)
                            }
                            user.role == "admin" -> Text("Administratorji ne morejo rezervirati terminov.", color = DetailMuted)
                            canBook -> Unit
                            else -> Text("Rezervacija trenutno ni na voljo.", color = DetailMuted)
                        }
                        HorizontalDivider(color = DetailBorder)
                        if (current.offline) {
                            Text("Ocene in komentarji", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = DetailInk)
                            DetailPanel { Text("Za ogled ocen in komentarjev potrebujete internetno povezavo.", color = DetailMuted) }
                        } else ReviewsScreen(serviceId = service.id, user = user, onLogin = onLogin)
                    }
                    Surface(color = Color.White, shadowElevation = 2.dp) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(Modifier.weight(1f)) {
                                Text("Cena / termin", color = DetailMuted, style = MaterialTheme.typography.labelMedium)
                                Text(String.format(Locale.forLanguageTag("sl-SI"), "%.2f €", service.pricePerSlot), color = DetailGreen, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                            if (current.offline || canBook || (user == null && onLogin != null)) {
                                Button(onClick = { if (canBook) onBook?.invoke(service) else if (!current.offline && user == null) onLogin?.invoke() },
                                    enabled = !current.offline,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = DetailLime, contentColor = DetailGreen),
                                    modifier = Modifier.heightIn(min = 48.dp)) {
                                    Text(if (!current.offline && user == null) "Prijavi se" else "Rezerviraj termin", fontWeight = FontWeight.SemiBold)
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
private fun DetailPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = Color.White, border = BorderStroke(1.dp, DetailBorder)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
    }
}

private fun detailReviewLabel(count: Int): String = when (count % 100) {
    1 -> "ocena"
    2 -> "oceni"
    3, 4 -> "ocene"
    else -> "ocen"
}

private fun detailIllustration(service: ServiceDto): Int? {
    val name = Normalizer.normalize("${service.sport} ${service.title}", Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT)
    fun matches(vararg words: String) = words.any { name.contains(it) }
    return when {
        matches("namizni tenis", "ping pong", "ping-pong", "table tennis") -> R.drawable.sport_table_tennis
        matches("osebni trener", "osebno trenerstvo", "personal train", "osebna vadba") -> R.drawable.sport_personal_trainer
        matches("pilates") -> R.drawable.sport_pilates
        matches("funkcional", "functional", "crossfit") -> R.drawable.sport_functional
        matches("badminton") -> R.drawable.sport_badminton
        matches("tenis", "tennis") -> R.drawable.sport_tennis
        matches("odbojk", "volleyball") -> R.drawable.sport_volleyball
        matches("kosark", "basketball") -> R.drawable.sport_basketball
        matches("nogomet", "football", "soccer") -> R.drawable.sport_football
        matches("plavan", "swim") -> R.drawable.sport_swimming
        matches("golf") -> R.drawable.sport_golf
        matches("ples", "dance", "zumba") -> R.drawable.sport_dance
        matches("fitnes", "fitness", "gym") -> R.drawable.sport_fitness
        else -> null
    }
}


private fun detailCapacityLabel(count: Int): String = "$count " + when (count % 100) {
    1 -> "oseba"
    2 -> "osebi"
    3, 4 -> "osebe"
    else -> "oseb"
}

@Composable
private fun DetailMetricIcon(clock: Boolean) {
    Canvas(Modifier.size(24.dp)) {
        val u = size.minDimension / 24f
        val stroke = Stroke(width = 1.7f * u, cap = StrokeCap.Round)
        if (clock) {
            drawCircle(DetailGreen, 9f * u, center, style = stroke)
            drawLine(DetailGreen, Offset(12f*u, 6f*u), center, stroke.width, StrokeCap.Round)
            drawLine(DetailGreen, center, Offset(16f*u, 14f*u), stroke.width, StrokeCap.Round)
        } else {
            drawCircle(DetailGreen, 3.5f*u, Offset(9f*u, 7f*u), style = stroke)
            drawArc(DetailGreen, 180f, 180f, false, Offset(2f*u, 12f*u), androidx.compose.ui.geometry.Size(14f*u, 12f*u), style = stroke)
            drawArc(DetailGreen, -90f, 180f, false, Offset(13f*u, 3.5f*u), androidx.compose.ui.geometry.Size(7f*u, 7f*u), style = stroke)
            drawArc(DetailGreen, 270f, 90f, false, Offset(8f*u, 12f*u), androidx.compose.ui.geometry.Size(14f*u, 12f*u), style = stroke)
        }
    }
}
