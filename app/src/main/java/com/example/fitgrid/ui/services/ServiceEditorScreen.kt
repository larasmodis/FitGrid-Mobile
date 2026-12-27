package com.example.fitgrid.ui.services

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

private val EditorGreen = Color(0xFF12372A)
private val EditorLime = Color(0xFFD4F478)
private val EditorBg = Color(0xFFF6F7F4)
private val EditorBorder = Color(0xFFDFE4DE)
private val EditorMuted = Color(0xFF68746B)

@Composable
fun ServiceEditorScreen(
    state: ServiceEditorUiState,
    viewModel: ServiceEditorViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    LaunchedEffect(state.saved) { if (state.saved) onSaved() }
    BackHandler { if (!state.saving) onBack() }
    Scaffold(containerColor = EditorBg, topBar = {
        Surface(color = EditorBg) {
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = onBack, enabled = !state.saving,
                    border = BorderStroke(1.dp, EditorBorder)) { Text("‹ Nazaj", color = EditorGreen) }
                Spacer(Modifier.weight(1f))
                Text("FitGrid.", color = EditorGreen, fontWeight = FontWeight.Bold)
            }
        }
    }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()) {
            when {
                state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = EditorGreen) }
                !state.ready -> Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(state.error ?: "Nalaganje obrazca ni uspelo.", color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { state.target?.let { viewModel.open(it) } }) { Text("Poskusi znova") }
                }
                else -> ServiceForm(state, viewModel)
            }
        }
    }
}

@Composable
private fun ServiceForm(state: ServiceEditorUiState, viewModel: ServiceEditorViewModel) {
    val service = state.service
    val enabled = !state.saving && !state.saved
    var title by rememberSaveable(state.target) { mutableStateOf(service?.title.orEmpty()) }
    var sport by rememberSaveable(state.target) { mutableStateOf(service?.sport.orEmpty()) }
    var serviceType by rememberSaveable(state.target) { mutableStateOf(service?.serviceType ?: "court") }
    var venueId by rememberSaveable(state.target) { mutableStateOf<Int?>(service?.venueId ?: state.venues.firstOrNull()?.id) }
    var price by rememberSaveable(state.target) { mutableStateOf(service?.pricePerSlot?.toString().orEmpty()) }
    var capacity by rememberSaveable(state.target) { mutableStateOf(service?.maxCapacity?.toString() ?: "1") }
    var description by rememberSaveable(state.target) { mutableStateOf(service?.description.orEmpty()) }
    val types = mapOf("court" to "Igrišče", "group_training" to "Skupinska vadba", "individual" to "Individualna vadba")
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(if (state.target == 0) "Nova storitev" else "Uredi storitev", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = EditorGreen)
            Text(if (state.target == 0) "Razširi svojo športno ponudbo." else "Posodobi podatke svoje aktivnosti.", color = EditorMuted)
            EditorSection("Osnovni podatki") {
                EditorField(title, { title = it }, "Naziv storitve", enabled)
                Text("Vrsta storitve", style = MaterialTheme.typography.labelMedium, color = EditorMuted)
                EditorDropdown(types[serviceType] ?: serviceType, types.values.toList(), enabled) { selected -> serviceType = types.entries.first { it.value == selected }.key }
                EditorField(sport, { sport = it }, "Šport", enabled)
                EditorField(description, { description = it }, "Opis storitve", enabled, singleLine = false)
                Text("${description.length}/2000", style = MaterialTheme.typography.labelSmall, color = EditorMuted)
            }
            EditorSection("Lokacija") {
                val selected = state.venues.firstOrNull { it.id == venueId }
                EditorDropdown(selected?.let { "${it.name} (#${it.id})" } ?: "Izberi športni objekt",
                    state.venues.map { "${it.name} (#${it.id})" }, enabled && state.venues.isNotEmpty()) { name ->
                    venueId = state.venues.first { "${it.name} (#${it.id})" == name }.id
                }
                if (state.venues.isEmpty()) Text("Najprej ustvarite športni objekt v spletni aplikaciji FitGrid.", color = MaterialTheme.colorScheme.error)
            }
            EditorSection("Podrobnosti storitve") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    EditorField(price, { price = it }, "Cena (€ / termin)", enabled, Modifier.weight(1f), KeyboardType.Decimal)
                    EditorField(capacity, { capacity = it }, "Kapaciteta", enabled, Modifier.weight(1f), KeyboardType.Number)
                }
                HorizontalDivider(color = EditorBorder)
                Text("Trajanje termina", fontWeight = FontWeight.SemiBold, color = EditorGreen)
                Text("Trajanje določiš pri ustvarjanju posameznega termina z začetno in končno uro.", style = MaterialTheme.typography.bodySmall, color = EditorMuted)
            }
            state.error?.let { message -> Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(12.dp)) {
                Text(message, Modifier.fillMaxWidth().padding(14.dp), color = MaterialTheme.colorScheme.onErrorContainer)
            } }
        }
        Surface(color = Color.White) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) {
                Button(onClick = { viewModel.save(title, serviceType, sport, venueId, price, capacity, description) },
                    enabled = enabled && state.venues.isNotEmpty(), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = EditorLime, contentColor = EditorGreen)) {
                    if (state.saving) { CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp); Spacer(Modifier.width(10.dp)); Text("Shranjujem ...") }
                    else Text(if (state.target == 0) "Objavi storitev" else "Shrani spremembe", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun EditorSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, color = EditorGreen)
    OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, EditorBorder),
        colors = CardDefaults.outlinedCardColors(containerColor = Color.White, contentColor = Color(0xFF19271E))) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
private fun EditorField(value: String, onChange: (String) -> Unit, label: String, enabled: Boolean,
                        modifier: Modifier = Modifier.fillMaxWidth(), keyboard: KeyboardType = KeyboardType.Text, singleLine: Boolean = true) {
    OutlinedTextField(value = value, onValueChange = onChange, label = { Text(label) }, enabled = enabled,
        modifier = modifier, singleLine = singleLine, minLines = if (singleLine) 1 else 3,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard), shape = RoundedCornerShape(12.dp))
}

@Composable
private fun EditorDropdown(selected: String, options: List<String>, enabled: Boolean, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { expanded = true }, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, EditorBorder)) {
            Text(selected, Modifier.weight(1f), color = EditorGreen)
            Text("⌄", color = EditorGreen)
        }
        DropdownMenu(expanded = expanded && enabled, onDismissRequest = { expanded = false }) {
            options.forEach { option -> DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option); expanded = false }) }
        }
    }
}
