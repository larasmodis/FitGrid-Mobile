package com.example.fitgrid.ui.profile

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.fitgrid.data.remote.UserDto

private val ProfileGreen = Color(0xFF12372A)
private val ProfileMint = Color(0xFFE0EEE4)
private val ProfileBackground = Color(0xFFF6F7F4)
private val ProfileBorder = Color(0xFFE3E7E1)
private val ProfileInk = Color(0xFF19271E)
private val ProfileMuted = Color(0xFF68746B)
private val ProfileRed = Color(0xFFA34545)

@Composable
fun ProfileScreen(
    user: UserDto,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    logoutEnabled: Boolean = true
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    val roleName = when (user.role) {
        "athlete" -> "Športnik"
        "owner" -> "Lastnik / trener"
        "admin" -> "Administrator"
        else -> "Uporabnik"
    }
    val initials = remember(user.fullName) {
        user.fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            .let { words -> if (words.size > 1) listOf(words.first(), words.last()) else words }
            .joinToString("") { it.first().uppercaseChar().toString() }.ifBlank { "FG" }
    }
    val progress = remember(user.id) { Animatable(0f) }
    LaunchedEffect(user.id) {
        progress.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
    }

    Column(
        modifier = modifier.fillMaxSize().background(ProfileBackground)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier.widthIn(max = 600.dp).fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 26.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("FitGrid.", color = ProfileGreen, style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold)
            Column(
                Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp).graphicsLayer {
                    alpha = progress.value
                    translationY = (1f - progress.value) * 8.dp.toPx()
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = CircleShape, color = ProfileMint) {
                    Box(Modifier.size(88.dp), contentAlignment = Alignment.Center) {
                        Text(initials, color = ProfileGreen, style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(user.fullName, color = ProfileGreen, style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(user.email, color = ProfileMuted, style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center)
                Surface(shape = CircleShape, color = ProfileMint) {
                    Text(roleName, Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        color = ProfileGreen, style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium)
                }
            }
            Text("Moj račun", color = ProfileInk, style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold)
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ProfileBorder),
                colors = CardDefaults.outlinedCardColors(containerColor = Color.White, contentColor = ProfileInk)
            ) {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    ProfileRow("user", "Ime in priimek", user.fullName)
                    HorizontalDivider(color = ProfileBorder)
                    ProfileRow("mail", "E-poštni naslov", user.email)
                    HorizontalDivider(color = ProfileBorder)
                    ProfileRow("phone", "Telefon", user.phone?.takeIf { it.isNotBlank() } ?: "Ni vnesen")
                    HorizontalDivider(color = ProfileBorder)
                    ProfileRow("status", "Status računa", if (user.isActive) "Aktiven račun" else "Neaktiven račun",
                        if (user.isActive) ProfileGreen else ProfileRed)
                }
            }
            Text("Moja vloga", color = ProfileInk, style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold)
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ProfileBorder),
                colors = CardDefaults.outlinedCardColors(containerColor = Color.White, contentColor = ProfileInk)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(roleName, color = ProfileGreen, style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold)
                    Text(when (user.role) {
                        "athlete" -> "Odkrij športne aktivnosti, rezerviraj termine in deli svoje izkušnje."
                        "owner" -> "Objavljaj športne storitve, upravljaj termine in spremljaj rezervacije."
                        "admin" -> "Prijavljen si z administratorskim računom."
                        else -> "Dobrodošli v skupnosti FitGrid."
                    }, color = ProfileMuted, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(4.dp))
            OutlinedButton(
                onClick = { showLogoutDialog = true }, enabled = logoutEnabled,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ProfileBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ProfileRed)
            ) {
                ProfileIcon("logout", if (logoutEnabled) ProfileRed else ProfileMuted)
                Spacer(Modifier.width(10.dp))
                Text("Odjava iz računa", fontWeight = FontWeight.Medium)
            }
            Text("FitGrid · Tvoj šport. Tvoj termin.", Modifier.fillMaxWidth().padding(top = 8.dp),
                color = ProfileMuted, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        }
    }
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Odjava iz računa") },
            text = { Text("Ali ste prepričani, da se želite odjaviti iz aplikacije FitGrid?") },
            confirmButton = {
                TextButton(enabled = logoutEnabled, onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) { Text("Odjava", color = if (logoutEnabled) ProfileRed else ProfileMuted) }
            },
            dismissButton = { TextButton(onClick = { showLogoutDialog = false }) { Text("Prekliči") } }
        )
    }
}

@Composable
private fun ProfileRow(icon: String, label: String, value: String, valueColor: Color = ProfileInk) {
    Row(Modifier.fillMaxWidth().padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        ProfileIcon(icon, ProfileGreen)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, color = ProfileMuted, style = MaterialTheme.typography.labelMedium)
            Text(value, color = valueColor, style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium)
        }
    }
}

// Enostavne linijske ikone brez dodatnih knjižnic.
@Composable
private fun ProfileIcon(name: String, color: Color) {
    Canvas(Modifier.size(22.dp)) {
        val u = size.minDimension / 24f
        val stroke = Stroke(width = 1.65f * u, cap = StrokeCap.Round)
        fun line(x: Float, y: Float, a: Float, b: Float) =
            drawLine(color, Offset(x*u, y*u), Offset(a*u, b*u), stroke.width, StrokeCap.Round)
        fun path(block: Path.() -> Unit) = drawPath(Path().apply(block), color, style = stroke)
        when (name) {
            "user" -> {
                drawCircle(color, 4*u, Offset(12*u,7*u), style = stroke)
                path { moveTo(4*u,21*u); cubicTo(4*u,11*u,20*u,11*u,20*u,21*u) }
            }
            "mail" -> {
                drawRect(color, Offset(3*u,5*u), Size(18*u,14*u), style = stroke)
                line(3f,6f,12f,13f); line(12f,13f,21f,6f)
            }
            "phone" -> path {
                moveTo(5*u,3*u); lineTo(9*u,3*u); lineTo(11*u,8*u); lineTo(8*u,10*u)
                cubicTo(9*u,13*u,11*u,15*u,14*u,16*u); lineTo(16*u,13*u)
                lineTo(21*u,15*u); lineTo(21*u,19*u)
                cubicTo(20*u,24*u,4*u,19*u,3*u,7*u); close()
            }
            "status" -> {
                drawCircle(color, 9*u, Offset(12*u,12*u), style = stroke)
                line(8f,12f,11f,15f); line(11f,15f,16f,9f)
            }
            "logout" -> {
                path { moveTo(11*u,4*u); lineTo(4*u,4*u); lineTo(4*u,20*u); lineTo(11*u,20*u) }
                line(9f,12f,21f,12f); line(16f,7f,21f,12f); line(21f,12f,16f,17f)
            }
        }
    }
}
