package com.example.fitgrid.ui.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.fitgrid.ui.components.*
import com.example.fitgrid.ui.theme.*


// ==============================
// PRIJAVNI ZASLON
// ==============================

@Composable
fun LoginScreen(
    state: AuthUiState.SignedOut,
    onLogin: (String, String) -> Unit,
    onGuest: () -> Unit,
    onRegister: (() -> Unit)? = null
) {

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    val focusManager = LocalFocusManager.current

    val canLogin =
        !state.isLoading &&
                email.isNotBlank() &&
                password.isNotBlank()

    fun submitLogin() {

        if (!canLogin) return

        passwordVisible = false

        focusManager.clearFocus()

        onLogin(email, password)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ==============================
            // PREDSTAVITVENI DEL
            // ==============================

            LoginHeroSection(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            )

            // ==============================
            // PRIJAVNI OBRAZEC
            // ==============================

            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(
                        horizontal = 24.dp,
                        vertical = 20.dp
                    ),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Dobrodošli nazaj!",
                    style = MaterialTheme.typography
                        .headlineMedium,
                    color = MaterialTheme.colorScheme
                        .onBackground
                )

                Text(
                    text = "Prijavite se v svoj FitGrid račun.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                // ==============================
                // E-POŠTNI NASLOV
                // ==============================

                OutlinedTextField(
                    value = email,

                    onValueChange = {
                        email = it
                    },

                    label = {
                        Text("E-poštni naslov")
                    },

                    placeholder = {
                        Text("ime@primer.si")
                    },

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(16.dp),

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),

                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(
                                FocusDirection.Next
                            )
                        }
                    ),

                    singleLine = true,

                    enabled = !state.isLoading
                )

                // ==============================
                // GESLO
                // ==============================

                OutlinedTextField(
                    value = password,

                    onValueChange = {
                        password = it
                    },

                    label = {
                        Text("Geslo")
                    },

                    placeholder = {
                        Text("Vnesite geslo")
                    },

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(16.dp),

                    singleLine = true,

                    enabled = !state.isLoading,

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),

                    keyboardActions = KeyboardActions(
                        onDone = {
                            submitLogin()
                        }
                    ),

                    visualTransformation =
                        if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },

                    trailingIcon = {

                        TextButton(
                            onClick = {
                                passwordVisible =
                                    !passwordVisible
                            },
                            enabled = !state.isLoading
                        ) {

                            Text(
                                text =
                                    if (passwordVisible) {
                                        "Skrij"
                                    } else {
                                        "Pokaži"
                                    },
                                style = MaterialTheme
                                    .typography.labelMedium
                            )
                        }
                    }
                )

                // ==============================
                // PRIKAZ NAPAKE
                // ==============================

                state.error?.let { message ->

                    FitGridNotice(
                        title = "Prijava ni uspela",
                        message = message,
                        type = FitGridStatusType.ERROR
                    )
                }

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                // ==============================
                // GLAVNI GUMB ZA PRIJAVO
                // ==============================

                FitGridPrimaryButton(
                    text = "Prijavi se",
                    onClick = {
                        submitLogin()
                    },
                    enabled = canLogin,
                    loading = state.isLoading,
                    loadingText = "Prijavljam ..."
                )

                // ==============================
                // REGISTRACIJA
                // ==============================

                if (onRegister != null) {

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        HorizontalDivider(
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text = "Še nimate računa?",
                            style = MaterialTheme.typography
                                .bodySmall,
                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant
                        )

                        HorizontalDivider(
                            modifier = Modifier.weight(1f)
                        )
                    }

                    FitGridSecondaryButton(
                        text = "Ustvari račun",
                        enabled = !state.isLoading,
                        onClick = {

                            password = ""
                            passwordVisible = false

                            focusManager.clearFocus()

                            onRegister()
                        }
                    )
                }

                // ==============================
                // GOSTUJOČI NAČIN
                // ==============================

                TextButton(
                    onClick = {

                        password = ""
                        passwordVisible = false

                        focusManager.clearFocus()

                        onGuest()
                    },

                    enabled = !state.isLoading,

                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        text = "Nadaljuj kot gost  →",
                        style = MaterialTheme.typography
                            .labelLarge,
                        color =
                            if (state.isLoading) {
                                MaterialTheme.colorScheme
                                    .onSurface.copy(alpha = 0.38f)
                            } else {
                                MaterialTheme.colorScheme
                                    .onSurfaceVariant
                            }
                    )
                }

                Text(
                    text = "Odkrij aktivnosti tudi brez računa.",
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )
            }
        }
    }
}


// ==============================
// PREDSTAVITVENI DEL FITGRID
// ==============================

@Composable
private fun LoginHeroSection(
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .clip(
                RoundedCornerShape(
                    bottomStart = 32.dp,
                    bottomEnd = 32.dp
                )
            )
            .background(ForestGreen)
            .padding(
                horizontal = 24.dp,
                vertical = 20.dp
            ),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        // ==============================
        // LOGOTIP
        // ==============================

        CompositionLocalProvider(
            LocalContentColor provides PureWhite
        ) {

            MaterialTheme(
                colorScheme = MaterialTheme.colorScheme.copy(
                    primary = PureWhite
                )
            ) {

                FitGridBrand(
                    compact = true
                )
            }
        }

        // ==============================
        // SLOGAN IN ANIMIRANA ŽOGICA
        // ==============================

        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            Column(
                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                // Predstavitvena oznaka

                Surface(
                    shape = RoundedCornerShape(50),
                    color = EnergyLime
                ) {

                    Text(
                        text = "AKTIVNO ŽIVLJENJE",

                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        ),

                        style = MaterialTheme.typography
                            .labelSmall,

                        color = DeepGreen,

                        fontWeight = FontWeight.Bold
                    )
                }

                // Glavni slogan

                Text(
                    text = "Tvoj šport.\nTvoj termin.",

                    style = MaterialTheme.typography
                        .headlineLarge,

                    color = PureWhite,

                    fontWeight = FontWeight.Bold
                )
            }

            // Animirana žogica

            AnimatedSportBall(
                modifier = Modifier
                    .width(100.dp)
                    .height(130.dp)
            )
        }

        // ==============================
        // OPIS APLIKACIJE
        // ==============================

        Text(
            text = "Odkrij športne aktivnosti in rezerviraj " +
                    "termin, ki ti ustreza.",

            style = MaterialTheme.typography.bodyMedium,

            color = LightGreen
        )
    }
}


// ==============================
// ANIMIRANA ŠPORTNA ŽOGICA
// ==============================

@Composable
private fun AnimatedSportBall(
    modifier: Modifier = Modifier
) {

    val infiniteTransition = rememberInfiniteTransition(
        label = "FitGridBallAnimation"
    )

    // ==============================
    // POSKAKOVANJE
    // ==============================

    val bounce by infiniteTransition.animateFloat(

        initialValue = 0f,

        targetValue = 1f,

        animationSpec = infiniteRepeatable(

            animation = tween(
                durationMillis = 650,
                easing = LinearOutSlowInEasing
            ),

            repeatMode = RepeatMode.Reverse
        ),

        label = "BallBounce"
    )

    // ==============================
    // VRTENJE
    // ==============================

    val rotation by infiniteTransition.animateFloat(

        initialValue = 0f,

        targetValue = 360f,

        animationSpec = infiniteRepeatable(

            animation = tween(
                durationMillis = 2600,
                easing = LinearEasing
            ),

            repeatMode = RepeatMode.Restart
        ),

        label = "BallRotation"
    )

    Canvas(
        modifier = modifier
    ) {

        val centerX = size.width / 2f

        val ballRadius = size.minDimension * 0.20f

        val groundY = size.height * 0.86f

        val bounceHeight = size.height * 0.42f

        val ballY =
            groundY - ballRadius - bounce * bounceHeight

        val ballCenter = Offset(
            x = centerX,
            y = ballY
        )

        // ==============================
        // DEKORATIVNI KROGI
        // ==============================

        drawCircle(
            color = EnergyLime.copy(alpha = 0.05f),

            radius = size.minDimension * 0.48f,

            center = Offset(
                centerX,
                size.height * 0.46f
            )
        )

        drawCircle(
            color = EnergyLime.copy(alpha = 0.08f),

            radius = size.minDimension * 0.36f,

            center = Offset(
                centerX,
                size.height * 0.46f
            )
        )

        // ==============================
        // DINAMIČNA SENCA
        // ==============================

        val shadowWidth =
            ballRadius * 2.2f * (1f - bounce * 0.45f)

        val shadowHeight = 6.dp.toPx()

        drawOval(
            color = EnergyLime.copy(
                alpha = 0.24f - bounce * 0.16f
            ),

            topLeft = Offset(
                centerX - shadowWidth / 2f,
                groundY + 4.dp.toPx()
            ),

            size = Size(
                shadowWidth,
                shadowHeight
            )
        )

        // ==============================
        // VRTLJIVA ŽOGICA
        // ==============================

        rotate(
            degrees = rotation,
            pivot = ballCenter
        ) {

            // Osnovna oblika žogice

            drawCircle(
                color = EnergyLime,
                radius = ballRadius,
                center = ballCenter
            )

            // Prva ukrivljena črta

            val leftSeam = Path().apply {

                moveTo(
                    ballCenter.x - ballRadius * 0.65f,
                    ballCenter.y - ballRadius * 0.76f
                )

                quadraticBezierTo(
                    ballCenter.x + ballRadius * 0.05f,
                    ballCenter.y,
                    ballCenter.x - ballRadius * 0.65f,
                    ballCenter.y + ballRadius * 0.76f
                )
            }

            drawPath(
                path = leftSeam,
                color = ForestGreen,
                style = Stroke(
                    width = 1.5.dp.toPx()
                )
            )

            // Druga ukrivljena črta

            val rightSeam = Path().apply {

                moveTo(
                    ballCenter.x + ballRadius * 0.65f,
                    ballCenter.y - ballRadius * 0.76f
                )

                quadraticBezierTo(
                    ballCenter.x - ballRadius * 0.05f,
                    ballCenter.y,
                    ballCenter.x + ballRadius * 0.65f,
                    ballCenter.y + ballRadius * 0.76f
                )
            }

            drawPath(
                path = rightSeam,
                color = ForestGreen,
                style = Stroke(
                    width = 1.5.dp.toPx()
                )
            )
        }
    }
}