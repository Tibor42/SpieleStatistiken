package com.example.spiele_statistiken.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spiele_statistiken.R
import com.example.spiele_statistiken.data.Spieler
import com.example.spiele_statistiken.data.SpielEvent
import com.example.spiele_statistiken.data.SpielEventTeilnehmer
import com.example.spiele_statistiken.data.SpielTyp
import com.example.spiele_statistiken.viewmodel.SpielerStatistikViewModel

@Composable
fun EventsScreen(
    viewModel: SpielerStatistikViewModel,
    innerPadding: PaddingValues
) {
    val alleEvents by viewModel.alleEvents.collectAsStateWithLifecycle(emptyList())

    // val alleSpieler by viewModel.spielerListe.collectAsStateWithLifecycle()
    val alleSpieler: List<Spieler>? = viewModel.spielerListe.collectAsStateWithLifecycle().value
    val alleSpielTypen by viewModel.spielTypListe.collectAsStateWithLifecycle()

    if (alleSpieler.isNullOrEmpty()) {
        return
    }
    if (alleEvents.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(stringResource(R.string.events_screen_info_no_events))
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        items(alleEvents) { event ->
            EventCard(
                event = event,
                alleSpieler = alleSpieler,
                alleSpielTypen = alleSpielTypen,
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun EventCard(
    event: SpielEvent,
    alleSpieler: List<Spieler>,
    alleSpielTypen: List<SpielTyp>,
    viewModel: SpielerStatistikViewModel
) {
    val teilnehmer by viewModel.getTeilnehmerFuerEvent(event.id)
        .collectAsStateWithLifecycle(emptyList())


    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {

                    val spielTypName = alleSpielTypen.find { it.id == event.spielTypId }?.name ?: ""

                    Text(
                        text = event.datum + (spielTypName.takeIf { it.isNotEmpty() }?.let { " - $it" } ?: ""),
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (event.startzeit.isNotEmpty()) {
                        Text(
                            text = if (event.endzeit.isNotEmpty())
                                stringResource(
                                    R.string.events_screen_uhr_start_ende,
                                    event.startzeit,
                                    event.endzeit
                                )
                            else stringResource(R.string.events_screen_uhr_start, event.startzeit),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    val runden = if (teilnehmer.isNotEmpty())
                        event.anzahlSpiele / teilnehmer.size else 0

                    val rundenRelevant = alleSpielTypen.find {it.id == event.spielTypId }?.rundenRelevant ?: true

                    if (rundenRelevant) {
                        Text(
                            text = stringResource(
                                R.string.events_screen_label_spiele_runden,
                                event.anzahlSpiele,
                                runden
                            ),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                }
                IconButton(onClick = { viewModel.eventLoeschen(event) }) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.event_screen_content_description_delete))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            val spielTyp: SpielTyp? = alleSpielTypen.find { it.id == event.spielTypId }
            val meistePunkteGewinnt: Boolean = spielTyp?.gewinnmodus == "meiste"

            val winner: SpielEventTeilnehmer? = if (meistePunkteGewinnt) {
                teilnehmer.maxByOrNull { it.punkte }
            } else {
                teilnehmer.minByOrNull { it.punkte }
            }

            val sortierteTeilnehmer: List<SpielEventTeilnehmer> = if (meistePunkteGewinnt) {
                teilnehmer.sortedByDescending { it.punkte }
            } else {
                teilnehmer.sortedBy { it.punkte }
            }

            sortierteTeilnehmer.forEach { t ->
                val spieler = alleSpieler.find { it.id == t.spielerId }
                val name = spieler?.let { "${it.vorname} ${it.nachname}".trim() } ?: stringResource(
                    R.string.events_screen_player_name_leer
                )
                val istGewinner = t.spielerId == winner?.spielerId
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (istGewinner) "🏆 $name" else name,
                        style = if (istGewinner)
                            MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.primary
                            )
                        else MaterialTheme.typography.bodyMedium
                    )
                    Text(stringResource(R.string.events_screen_score, t.punkte))
                }
            }
        }
    }
}

