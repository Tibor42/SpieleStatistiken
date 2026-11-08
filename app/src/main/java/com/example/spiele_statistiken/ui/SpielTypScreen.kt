package com.example.spiele_statistiken.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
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
import com.example.spiele_statistiken.data.SpielTyp
import com.example.spiele_statistiken.viewmodel.SpielerStatistikViewModel

@Composable
fun SpielTypScreen(
    viewModel: SpielerStatistikViewModel,
    innerPadding: PaddingValues
) {

    val alleSpielTypen by viewModel.alleSpielTypen.collectAsStateWithLifecycle(initialValue = emptyList<SpielTyp>())

    var neuerName by remember { mutableStateOf("") }
    var gewinnmodus by remember { mutableStateOf("wenigste") }

    var rundenRelevant by remember { mutableStateOf(true) }

    val spielTypFehler by viewModel.spielTypFehler.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(stringResource(R.string.spiel_typ_screen_titel), style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = neuerName,
                onValueChange = { neuerName = it },
                label = { Text(stringResource(R.string.spiel_typ_screen_label_spiel_name)) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(stringResource(R.string.spiel_typ_screen_label_gewinn_modus), style = MaterialTheme.typography.titleSmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = gewinnmodus == "wenigste",
                    onClick = { gewinnmodus = "wenigste" }
                )
                Text(stringResource(R.string.spiel_typ_screen_rb_least_points_win))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = gewinnmodus == "meiste",
                    onClick = { gewinnmodus = "meiste" }
                )
                Text(stringResource(R.string.spiel_typ_screen_rb_most_points_win))
            }
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()) {

                Text(stringResource(R.string.spiel_typ_screen_label_runden_relevant))
                Switch(
                    checked = rundenRelevant,
                    onCheckedChange = { rundenRelevant = it }
                )

            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (neuerName.isNotBlank()) {
                        viewModel.spielTypHinzufuegen(neuerName.trim(), gewinnmodus, rundenRelevant)
                        neuerName = ""
                        gewinnmodus = "wenigste"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.spiel_typ_screen_btn_add_type))
            }

            if (spielTypFehler.isNotEmpty()) {
                Text(
                    text = spielTypFehler,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))
            Text(stringResource(R.string.spiel_typ_screen_titel_existing_types), style = MaterialTheme.typography.titleMedium)
        }

        if (alleSpielTypen.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.spiel_typ_screen_text_no_types),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(alleSpielTypen) { spielTyp ->
            SpielTypZeile(spielTyp = spielTyp, viewModel = viewModel)
        }
    }
}

@Composable
fun SpielTypZeile(spielTyp: SpielTyp, viewModel: SpielerStatistikViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(spielTyp.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                if (spielTyp.gewinnmodus == "wenigste")
                    stringResource(R.string.spiel_typ_screen_text_wenigste_gewinnt)
                else stringResource(R.string.spiel_typ_screen_text_meiste_gewinnt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                if (spielTyp.rundenRelevant) {
                    stringResource(R.string.spiel_typ_screen_test_rounds_are_relevant)
                } else stringResource(R.string.spiel_typ_screen_text_rounds_not_rel),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = { viewModel.spielTypLoeschen(spielTyp) }) {
            Icon(Icons.Filled.Delete, contentDescription = "Löschen")
        }
    }
    HorizontalDivider()
}