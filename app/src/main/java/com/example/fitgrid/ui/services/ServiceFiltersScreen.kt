package com.example.fitgrid.ui.services

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ServiceFiltersScreen(viewModel: ServicesViewModel) {
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val sports by viewModel.availableSports.collectAsStateWithLifecycle()
    val locations by viewModel.availableLocations.collectAsStateWithLifecycle()
    var expanded by rememberSaveable { mutableStateOf(false) }
    val forest = Color(0xFF12372A)
    val lime = Color(0xFFD4F478)
    val shape = RoundedCornerShape(16.dp)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = filters.searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                modifier = Modifier.weight(1f).semantics { contentDescription = "Iskanje aktivnosti" },
                placeholder = { Text("Poišči aktivnost ...", maxLines = 1) },
                singleLine = true,
                shape = shape,
                leadingIcon = { SearchFilterIcon(false, Color(0xFF43765B)) },
                trailingIcon = if (filters.searchQuery.isNotEmpty()) ({ IconButton(onClick = { viewModel.updateSearchQuery("") }) { Text("✕", modifier = Modifier.semantics { contentDescription = "Počisti iskanje" }) } }) else null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                )
            )
            Surface(onClick = { expanded = !expanded }, shape = shape, color = if (expanded) lime else forest, modifier = Modifier.size(54.dp).semantics { contentDescription = if (expanded) "Skrij filtre" else "Odpri filtre" }) {
                Box(contentAlignment = Alignment.Center) {
                    SearchFilterIcon(true, if (expanded) forest else Color.White)
                    if (filters.hasActiveFilters) Box(Modifier.align(Alignment.TopEnd).padding(5.dp)) { Badge(containerColor = if (expanded) forest else lime) }
                }
            }
        }
        if (filters.hasActiveFilters) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Aktivni filtri", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = viewModel::clearFilters) { Text("Ponastavi") }
            }
        }
        if (expanded) {
            Card(Modifier.fillMaxWidth(), shape = shape, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Prilagodi iskanje", style = MaterialTheme.typography.titleMedium)
                    FilterDropdown("Šport", filters.sport, sports.map { it to it }, "Vsi športi", viewModel::updateSport)
                    FilterDropdown("Lokacija", filters.location, locations.map { it to it }, "Vse lokacije", viewModel::updateLocation)
                    FilterDropdown("Tip storitve", filters.serviceType, listOf("court" to "Igrišče", "group_training" to "Skupinska vadba", "individual" to "Individualna vadba"), "Vsi tipi storitev", viewModel::updateServiceType)
                    Text("Cena na termin (€)", style = MaterialTheme.typography.labelLarge)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(filters.minPrice, viewModel::updateMinPrice, Modifier.weight(1f), label = { Text("Od (€)") }, singleLine = true, shape = shape, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), isError = filters.priceError != null)
                        OutlinedTextField(filters.maxPrice, viewModel::updateMaxPrice, Modifier.weight(1f), label = { Text("Do (€)") }, singleLine = true, shape = shape, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), isError = filters.priceError != null)
                    }
                    Button(onClick = { expanded = false }, enabled = filters.priceError == null, modifier = Modifier.fillMaxWidth()) { Text("Prikaži rezultate") }
                }
            }
        }
        filters.priceError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun SearchFilterIcon(filter: Boolean, color: Color) {
    Canvas(Modifier.size(24.dp)) {
        val u = size.minDimension / 24f
        fun line(x: Float, y: Float, x2: Float, y2: Float) = drawLine(color, Offset(x*u,y*u), Offset(x2*u,y2*u), 1.8f*u, StrokeCap.Round)
        if (filter) {
            for ((y,x) in listOf(5f to 14f, 12f to 8f, 19f to 16f)) {
                line(3f,y,x-2,y); line(x+2,y,21f,y); line(x,y-3,x,y+3)
            }
        } else {
            drawCircle(color, 6.5f*u, Offset(10*u,10*u), style = Stroke(1.8f*u))
            line(15f,15f,21f,21f)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterDropdown(label: String, selectedValue: String?, options: List<Pair<String,String>>, allLabel: String, onSelected: (String?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selectedValue }?.second ?: allLabel
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(value = selectedLabel, onValueChange = {}, readOnly = true, singleLine = true, label = { Text(label) }, shape = RoundedCornerShape(16.dp), trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }, modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable))
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text(allLabel) }, onClick = { onSelected(null); expanded = false })
            options.forEach { option -> DropdownMenuItem(text = { Text(option.second) }, onClick = { onSelected(option.first); expanded = false }) }
        }
    }
}
