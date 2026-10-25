package com.example.spiele_statistiken.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spiele_statistiken.R
import com.example.spiele_statistiken.data.Spieler
import com.example.spiele_statistiken.viewmodel.SpielerStatistikViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun NeuesEventScreen(
    viewModel: SpielerStatistikViewModel,
    innerPadding: PaddingValues,
    onSpielerClick: (Long) -> Unit
) {
    val alleSpieler: List<Spieler>? = viewModel.spielerListe.collectAsStateWithLifecycle().value
    val ausgewaehlt by viewModel.ausgewaehlteSpieler.collectAsStateWithLifecycle()
    val alleSpielTypen by viewModel.spielTypListe.collectAsStateWithLifecycle()
    val ausgewaehlterSpielTyp by viewModel.ausgewaehlterSpielTyp.collectAsStateWithLifecycle()

    var datum by remember { mutableStateOf(LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))) }
    var startzeit by remember { mutableStateOf("") }
    var endzeit by remember { mutableStateOf("") }
    var anzahlSpiele by remember { mutableStateOf("") }
    var punkte by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var fehler: Int? by remember { mutableStateOf<Int?>(null) }
    var erfolg: Boolean by remember { mutableStateOf(false) }

    val spielMitRunden: Boolean = ausgewaehlterSpielTyp?.rundenRelevant == true

    if (alleSpieler == null) {
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.ime)
        ,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.neues_event_screen_titel), style = MaterialTheme.typography.headlineSmall)

        if (alleSpielTypen.isEmpty()) {
            Text(stringResource(R.string.neues_event_screen_info_spieltyp_fehlt), color = MaterialTheme.colorScheme.error)
        } else {
            Text(stringResource(R.string.neues_event_screen_select_type_text), style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                alleSpielTypen.forEach { spielTyp ->  FilterChip(
                    selected = ausgewaehlterSpielTyp?.id == spielTyp.id,
                    onClick = { viewModel.spielTypAuswaehlen(spielTyp) },
                    label = { Text(spielTyp.name)}
                ) }
            }
        }

        OutlinedTextField(
            value = datum,
            onValueChange = { datum = it },
            label = { Text(stringResource(R.string.neues_event_screen_datum_format_display)) },
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { startzeit = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (startzeit.isEmpty()) stringResource(R.string.neues_event_screen_btn_startet_spiel) else stringResource(R.string.neues_event_screen_label_beginn,startzeit) )
            }

            Button(
                onClick = { endzeit = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) },
                modifier = Modifier.weight(1f),
                enabled = startzeit.isNotEmpty()
            ) {
                Text(if (endzeit.isEmpty()) stringResource(R.string.neues_event_screen_btn_endet_spiel) else stringResource(R.string.neues_event_screen_label_ende, endzeit) )
            }

        }

        if ( spielMitRunden) {
            OutlinedTextField(
                value = anzahlSpiele,
                onValueChange = { anzahlSpiele = it },
                label = { Text(stringResource(R.string.neues_event_screen_label_input_anzahl_spiele)) },
                supportingText = { Text(stringResource(R.string.neues_event_screen_info_anzahl_spiele)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Text(stringResource(R.string.neues_event_screen_text_spieler_wahl), style = MaterialTheme.typography.titleMedium)

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            alleSpieler.forEach { spieler ->
                val istAusgewaehlt = ausgewaehlt.contains(spieler.id)
                FilterChip(
                    selected = istAusgewaehlt,
                    onClick = { viewModel.spielerToggle(spieler.id) },
                    label = { Text("${spieler.vorname} ${spieler.nachname}".trim()) }
                )
            }
        }

        if (ausgewaehlt.size >= 2) {
            Text(stringResource(R.string.neues_event_screen_input_scores), style = MaterialTheme.typography.titleMedium)
            alleSpieler.filter { ausgewaehlt.contains(it.id) }.forEach { spieler ->
                OutlinedTextField(
                    value = punkte[spieler.id] ?: "",
                    onValueChange = { punkte = punkte + (spieler.id to it) },
                    label = { Text("${spieler.vorname} ${spieler.nachname}".trim()) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        fehler?.let {
            Text(stringResource(it), color = MaterialTheme.colorScheme.error)
        }

        if (erfolg) {
            Text(stringResource(R.string.neues_event_screen_save_success), color = MaterialTheme.colorScheme.primary)
        }

        Button(
            onClick = {
                fehler = null
                erfolg = false

                val spiele: Int? =  if (spielMitRunden) anzahlSpiele.toIntOrNull() else 1

                if (datum.isBlank()) { fehler = R.string.fehler_kein_datum; return@Button }
                val datumParsed = try {
                    LocalDate.parse(datum, DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                } catch (e: Exception) {
                    fehler = R.string.fehler_datum_format
                    return@Button
                }
                if (datumParsed.isAfter(LocalDate.now())) {
                    fehler = R.string.fehler_datum_in_zukunft
                    return@Button
                }

                if (spiele == null || spiele < 1) { fehler =
                    R.string.fehler_einzelspiele_fehlt; return@Button }

                if (ausgewaehlt.size < 2) { fehler =
                    R.string.fehler_minimum_spieler_anzahl; return@Button }
                val teilnehmerMap = ausgewaehlt.associateWith { id ->
                    punkte[id]?.trim()?.toIntOrNull() ?: -1
                }
                if (teilnehmerMap.values.any { it < 0 }) { fehler =
                    R.string.fehler_punkte_fehlen; return@Button }
                if (ausgewaehlterSpielTyp == null) {
                    fehler = R.string.fehler_kein_spiel_typ
                    return@Button
                }
                viewModel.eventHinzufuegen(datum, spiele, startzeit, endzeit, teilnehmerMap, ausgewaehlterSpielTyp!!.id)
                anzahlSpiele = ""
                startzeit = ""
                endzeit = ""
                punkte = emptyMap()
                erfolg = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.neues_event_screen_btn_speichern))
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        // wird umziehen daher ressourcen-schema etwas anders
        Text(stringResource(R.string.spieler_titel_spieler_verwalten), style = MaterialTheme.typography.titleMedium)

        var neuerVorname by remember { mutableStateOf("") }
        var neuerNachname by remember { mutableStateOf("") }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = neuerVorname,
                onValueChange = { neuerVorname = it },
                label = { Text(stringResource(R.string.spieler_label_vorname)) },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = neuerNachname,
                onValueChange = { neuerNachname = it },
                label = { Text(stringResource(R.string.spieler_label_nachname)) },
                modifier = Modifier.weight(1f)
            )
        }

        Button(
            onClick = {
                if (neuerVorname.isNotBlank()) {
                    viewModel.spielerHinzufuegen(neuerVorname.trim(), neuerNachname.trim())
                    neuerVorname = ""
                    neuerNachname = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.spieler_label_spieler_anlegen))
        }

        alleSpieler.forEach { spieler ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSpielerClick(spieler.id) },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${spieler.vorname} ${spieler.nachname}".trim())
                Icon(
                    Icons.Filled.ArrowForward,
                    contentDescription = stringResource(R.string.spieler_content_desc_details),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}