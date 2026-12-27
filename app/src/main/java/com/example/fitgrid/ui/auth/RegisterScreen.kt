package com.example.fitgrid.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitgrid.ui.components.*
import com.example.fitgrid.ui.theme.*


// ==============================
// REGISTRACIJSKI ZASLON
// ==============================

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onBack: () -> Unit,
    onRegistered: () -> Unit
) {

    val state by viewModel.state.collectAsStateWithLifecycle()

    var showDiscardDialog by remember {
        mutableStateOf(false)
    }

    val hasInput =
        state.fullName.isNotBlank() ||
                state.email.isNotBlank() ||
                state.phone.isNotBlank() ||
                state.password.isNotEmpty() ||
                state.confirmPassword.isNotEmpty() ||
                state.role != "athlete"

    fun requestBack() {

        if (state.submitting) return

        when {

            state.registered -> {
                onRegistered()
            }

            state.submissionUncertain -> {
                viewModel.clear()
                onBack()
            }

            hasInput -> {
                showDiscardDialog = true
            }

            else -> {
                viewModel.clear()
                onBack()
            }
        }
    }

    BackHandler {
        requestBack()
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

            RegistrationHeroSection(
                onBack = { requestBack() },
                backEnabled = !state.submitting,
                registered = state.registered,
                uncertain = state.submissionUncertain,
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            )

            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(
                        horizontal = 24.dp,
                        vertical = 24.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                when {

                    state.registered -> {

                        RegistrationSuccessContent(
                            userName =
                                state.registeredUser
                                    ?.fullName.orEmpty(),

                            email =
                                state.registeredUser
                                    ?.email.orEmpty(),

                            onLogin = onRegistered
                        )
                    }

                    state.submissionUncertain -> {

                        RegistrationUncertainContent(
                            message = state.error.orEmpty(),
                            onLogin = {
                                viewModel.clear()
                                onBack()
                            }
                        )
                    }

                    else -> {

                        RegistrationForm(
                            state = state,
                            viewModel = viewModel,
                            onLogin = { requestBack() }
                        )
                    }
                }
            }
        }
    }

    // ==============================
    // POTRDITEV ZAPUSTITVE OBRAZCA
    // ==============================

    if (showDiscardDialog) {

        AlertDialog(
            onDismissRequest = {
                showDiscardDialog = false
            },

            title = {
                Text("Zapusti registracijo?")
            },

            text = {
                Text(
                    "Vneseni podatki ne bodo shranjeni. " +
                            "Ali se želite vrniti na prijavo?"
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        viewModel.clear()
                        onBack()
                    }
                ) {
                    Text("Zapusti")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showDiscardDialog = false
                    }
                ) {
                    Text("Nadaljuj registracijo")
                }
            }
        )
    }
}


// ==============================
// PREDSTAVITVENI DEL
// ==============================

@Composable
private fun RegistrationHeroSection(
    onBack: () -> Unit,
    backEnabled: Boolean,
    registered: Boolean,
    uncertain: Boolean,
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

        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        // Nazaj in logotip

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(
                onClick = onBack,
                enabled = backEnabled,

                colors = ButtonDefaults.textButtonColors(
                    contentColor = PureWhite,
                    disabledContentColor =
                        PureWhite.copy(alpha = 0.38f)
                ),

                contentPadding = PaddingValues(
                    horizontal = 0.dp,
                    vertical = 8.dp
                )
            ) {
                Text("←  Nazaj")
            }

            Spacer(modifier = Modifier.weight(1f))

            CompositionLocalProvider(
                LocalContentColor provides PureWhite
            ) {

                MaterialTheme(
                    colorScheme =
                        MaterialTheme.colorScheme.copy(
                            primary = PureWhite
                        )
                ) {

                    FitGridBrand(
                        compact = true
                    )
                }
            }
        }

        // Predstavitvena oznaka

        Surface(
            shape = RoundedCornerShape(50),
            color = EnergyLime
        ) {

            Text(
                text = when {
                    registered -> "DOBRODOŠLI V EKIPI"
                    uncertain -> "PREVERITE REGISTRACIJO"
                    else -> "POSTANI DEL EKIPE"
                },

                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 6.dp
                ),

                style = MaterialTheme.typography.labelSmall,
                color = DeepGreen,
                fontWeight = FontWeight.Bold
            )
        }

        // Naslov

        Text(
            text = when {
                registered -> "Tvoja športna zgodba se začenja."
                uncertain -> "Preverimo tvoj račun."
                else -> "Začni svojo\nšportno zgodbo."
            },

            style = MaterialTheme.typography.headlineLarge,
            color = PureWhite,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = when {
                registered ->
                    "Dobrodošli v skupnosti FitGrid."

                uncertain ->
                    "Registracije trenutno ne moremo potrditi."

                else ->
                    "Tvoj prvi korak do aktivnega življenja."
            },

            style = MaterialTheme.typography.bodyMedium,
            color = LightGreen
        )
    }
}


// ==============================
// REGISTRACIJSKI OBRAZEC
// ==============================

@Composable
private fun RegistrationForm(
    state: RegisterUiState,
    viewModel: RegisterViewModel,
    onLogin: () -> Unit
) {

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    var confirmPasswordVisible by remember {
        mutableStateOf(false)
    }

    val focusManager = LocalFocusManager.current

    val fieldsEnabled = !state.submitting

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // ==============================
        // NASLOV OBRAZCA
        // ==============================

        Text(
            text = "Ustvari račun",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "Vnesite svoje podatke za registracijo.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(4.dp))

        // ==============================
        // IME IN PRIIMEK
        // ==============================

        OutlinedTextField(
            value = state.fullName,
            onValueChange = viewModel::updateFullName,

            label = {
                Text("Ime in priimek")
            },

            placeholder = {
                Text("Ana Novak")
            },

            enabled = fieldsEnabled,
            singleLine = true,

            isError =
                state.fullName.isNotEmpty() &&
                        !state.fullNameValid,

            supportingText = {

                if (
                    state.fullName.isNotEmpty() &&
                    !state.fullNameValid
                ) {

                    Text(
                        "Vnesite ime in priimek " +
                                "(največ 120 znakov)."
                    )
                }
            },

            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next
            ),

            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        // ==============================
        // E-POŠTNI NASLOV
        // ==============================

        OutlinedTextField(
            value = state.email,
            onValueChange = viewModel::updateEmail,

            label = {
                Text("E-poštni naslov")
            },

            placeholder = {
                Text("ime@primer.si")
            },

            enabled = fieldsEnabled,
            singleLine = true,

            isError =
                state.email.isNotEmpty() &&
                        !state.emailValid,

            supportingText = {

                if (
                    state.email.isNotEmpty() &&
                    !state.emailValid
                ) {

                    Text("Vnesite veljaven e-poštni naslov.")
                }
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),

            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        // ==============================
        // TELEFON
        // ==============================

        OutlinedTextField(
            value = state.phone,
            onValueChange = viewModel::updatePhone,

            label = {
                Text("Telefon (neobvezno)")
            },

            placeholder = {
                Text("+386 40 123 456")
            },

            enabled = fieldsEnabled,
            singleLine = true,

            isError = !state.phoneValid,

            supportingText = {

                if (!state.phoneValid) {

                    Text(
                        "Telefonska številka lahko vsebuje " +
                                "največ 30 znakov."
                    )
                }
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next
            ),

            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        // ==============================
        // GESLO
        // ==============================

        OutlinedTextField(
            value = state.password,
            onValueChange = viewModel::updatePassword,

            label = {
                Text("Geslo")
            },

            enabled = fieldsEnabled,
            singleLine = true,

            isError =
                state.password.isNotEmpty() &&
                        !state.passwordValid,

            supportingText = {

                Text(
                    text = "Geslo mora vsebovati od 8 do 128 znakov."
                )
            },

            visualTransformation =
                if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },

            trailingIcon = {

                TextButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    },
                    enabled = fieldsEnabled
                ) {

                    Text(
                        text =
                            if (passwordVisible) {
                                "Skrij"
                            } else {
                                "Pokaži"
                            },

                        style = MaterialTheme.typography.labelMedium
                    )
                }
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            ),

            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        // ==============================
        // PONOVITEV GESLA
        // ==============================

        OutlinedTextField(
            value = state.confirmPassword,
            onValueChange = viewModel::updateConfirmPassword,

            label = {
                Text("Ponovi geslo")
            },

            enabled = fieldsEnabled,
            singleLine = true,

            isError =
                state.confirmPassword.isNotEmpty() &&
                        !state.passwordsMatch,

            supportingText = {

                if (
                    state.confirmPassword.isNotEmpty() &&
                    !state.passwordsMatch
                ) {

                    Text("Gesli se ne ujemata.")
                }
            },

            visualTransformation =
                if (confirmPasswordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },

            trailingIcon = {

                TextButton(
                    onClick = {
                        confirmPasswordVisible =
                            !confirmPasswordVisible
                    },

                    enabled = fieldsEnabled
                ) {

                    Text(
                        text =
                            if (confirmPasswordVisible) {
                                "Skrij"
                            } else {
                                "Pokaži"
                            },

                        style = MaterialTheme.typography.labelMedium
                    )
                }
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),

            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(4.dp))

        HorizontalDivider()

        Spacer(modifier = Modifier.height(4.dp))

        // ==============================
        // IZBIRA UPORABNIŠKE VLOGE
        // ==============================

        Text(
            text = "Izberite svojo vlogo",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Kako boste uporabljali FitGrid?",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),

            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            RegistrationRoleCard(
                symbol = "Š",
                title = "Športnik",
                description = "Rezerviram igrišča in vadbe.",
                selected = state.role == "athlete",
                enabled = fieldsEnabled,

                onClick = {
                    viewModel.selectRole("athlete")
                }
            )

            RegistrationRoleCard(
                symbol = "L",
                title = "Lastnik / trener",

                description =
                    "Objavljam ponudbo in upravljam rezervacije.",

                selected = state.role == "owner",
                enabled = fieldsEnabled,

                onClick = {
                    viewModel.selectRole("owner")
                }
            )
        }

        // ==============================
        // SPOROČILO O NAPAKI
        // ==============================

        state.error?.let { message ->

            FitGridNotice(
                title = "Registracija ni uspela",
                message = message,
                type = FitGridStatusType.ERROR
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ==============================
        // GUMB ZA REGISTRACIJO
        // ==============================

        FitGridPrimaryButton(
            text = "Ustvari račun",
            enabled = state.canSubmit,
            loading = state.submitting,
            loadingText = "Ustvarjam račun ...",

            onClick = {

                if (state.canSubmit) {

                    passwordVisible = false
                    confirmPasswordVisible = false

                    focusManager.clearFocus()

                    viewModel.register()
                }
            }
        )

        if (state.submitting) {

            Text(
                text =
                    "Počakajte, da strežnik potrdi registracijo.",

                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,

                modifier = Modifier.fillMaxWidth(),

                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        HorizontalDivider()

        // ==============================
        // PREHOD NA PRIJAVO
        // ==============================

        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Že imate račun?",
                style = MaterialTheme.typography.bodyMedium
            )

            TextButton(
                onClick = onLogin,
                enabled = !state.submitting
            ) {

                Text(
                    text = "Prijavite se",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}


// ==============================
// KARTICA UPORABNIŠKE VLOGE
// ==============================

@Composable
private fun RegistrationRoleCard(
    symbol: String,
    title: String,
    description: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {

    val containerColor =
        if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        }

    val contentColor =
        if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(18.dp),

        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,

            color =
                if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                }
        ),

        colors = CardDefaults.outlinedCardColors(
            containerColor = containerColor
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectable(
                    selected = selected,
                    enabled = enabled,
                    role = Role.RadioButton,
                    onClick = onClick
                )
                .padding(14.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Vizualna oznaka vloge

            Surface(
                modifier = Modifier.size(44.dp),

                shape = RoundedCornerShape(12.dp),

                color =
                    if (selected) {
                        ForestGreen
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
            ) {

                Box(
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = symbol,

                        style = MaterialTheme.typography.titleLarge,

                        fontWeight = FontWeight.Bold,

                        color =
                            if (selected) {
                                EnergyLime
                            } else {
                                MaterialTheme.colorScheme
                                    .onSurfaceVariant
                            }
                    )
                }
            }

            // Naziv in opis

            Column(
                modifier = Modifier.weight(1f),

                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = title,

                    style = MaterialTheme.typography.titleMedium,

                    fontWeight = FontWeight.Bold,

                    color = contentColor
                )

                Text(
                    text = description,

                    style = MaterialTheme.typography.bodySmall,

                    color =
                        if (selected) {
                            contentColor
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                )
            }

            RadioButton(
                selected = selected,
                onClick = null,
                enabled = enabled
            )
        }
    }
}


// ==============================
// USPEŠNA REGISTRACIJA
// ==============================

@Composable
private fun RegistrationSuccessContent(
    userName: String,
    email: String,
    onLogin: () -> Unit
) {

    Column(
        modifier = Modifier.fillMaxWidth(),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Spacer(modifier = Modifier.height(8.dp))

        // Zelena oznaka uspeha

        Surface(
            modifier = Modifier.size(88.dp),

            shape = RoundedCornerShape(28.dp),

            color = EnergyLime
        ) {

            Box(
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "✓",

                    style = MaterialTheme.typography.displayMedium,

                    fontWeight = FontWeight.Bold,

                    color = DeepGreen
                )
            }
        }

        Text(
            text = "Registracija je uspela!",

            style = MaterialTheme.typography.headlineMedium,

            fontWeight = FontWeight.Bold,

            textAlign = TextAlign.Center
        )

        Text(
            text = "Dobrodošli v FitGrid, $userName!",

            style = MaterialTheme.typography.titleMedium,

            textAlign = TextAlign.Center
        )

        Card(
            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(20.dp),

            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primaryContainer
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),

                horizontalAlignment = Alignment.CenterHorizontally,

                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Vaš račun je ustvarjen.",

                    fontWeight = FontWeight.Bold,

                    color =
                        MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = email,

                    color =
                        MaterialTheme.colorScheme.onPrimaryContainer,

                    fontWeight = FontWeight.Medium,

                    textAlign = TextAlign.Center
                )

                HorizontalDivider(
                    color =
                        MaterialTheme.colorScheme.onPrimaryContainer
                            .copy(alpha = 0.15f)
                )

                Text(
                    text =
                        "Z izbranim e-poštnim naslovom in geslom " +
                                "se lahko prijavite v mobilno ali " +
                                "spletno aplikacijo FitGrid.",

                    style = MaterialTheme.typography.bodyMedium,

                    color =
                        MaterialTheme.colorScheme.onPrimaryContainer,

                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        FitGridPrimaryButton(
            text = "Nadaljuj na prijavo",
            onClick = onLogin
        )
    }
}


// ==============================
// NEPOTRJENA REGISTRACIJA
// ==============================

@Composable
private fun RegistrationUncertainContent(
    message: String,
    onLogin: () -> Unit
) {

    Column(
        modifier = Modifier.fillMaxWidth(),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Registracija ni potrjena",

            style = MaterialTheme.typography.headlineMedium,

            fontWeight = FontWeight.Bold,

            textAlign = TextAlign.Center
        )

        FitGridNotice(
            title = "Registracije ni bilo mogoče potrditi",

            message = message.ifBlank {
                "Trenutno ni mogoče preveriti, " +
                        "ali je bil račun ustvarjen."
            },

            type = FitGridStatusType.ERROR
        )

        Text(
            text =
                "Ko bo povezava ponovno vzpostavljena, " +
                        "najprej preverite, ali se lahko prijavite " +
                        "z izbranimi podatki.",

            style = MaterialTheme.typography.bodyMedium,

            color = MaterialTheme.colorScheme.onSurfaceVariant,

            textAlign = TextAlign.Center
        )

        FitGridPrimaryButton(
            text = "Nazaj na prijavo",
            onClick = onLogin
        )
    }
}