package com.example.spiele_statistiken.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.spiele_statistiken.data.AppPreferences
import com.example.spiele_statistiken.viewmodel.SpielerStatistikViewModel
import com.example.spiele_statistiken.R

@Composable
fun EinstellungenScreen(
    viewModel: SpielerStatistikViewModel,
    innerPadding: PaddingValues,
    onAboutClick: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { AppPreferences(context) }

    // Bereich B (lokal): Gruppe erstellen/beitreten
    var gruppenName by remember { mutableStateOf("") }
    var kennwort by remember { mutableStateOf("") }
    var meldung by remember { mutableStateOf("") }
    // neue Meldungen: Ressourcen-ID + Platzhalterwerte (Übergang: meldung als
    // String bleibt, bis alle Aufrufe umgestellt sind)
    var meldungId: Int? by remember { mutableStateOf<Int?>(null) }
    var meldungParameter: List<Any> by remember { mutableStateOf<List<Any>>(emptyList()) }
    var istFehler by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var zeigeResetDialog by remember { mutableStateOf(false) }

    // Bereich A (online): Kontakt-E-Mail fuer den Reset
    var emailEingabe by remember { mutableStateOf("") }
    var emailKennwort by remember { mutableStateOf("") }
    var emailMeldung by remember { mutableStateOf("") }
    var emailIstFehler by remember { mutableStateOf(false) }
    var emailLoading by remember { mutableStateOf(false) }

    // Online-Status als eigener State -> sofortiges Ein-/Ausblenden.
    var istOnline by remember { mutableStateOf(prefs.istOnline) }
    var gruppenEmail by remember { mutableStateOf(prefs.email) }
    var showEmailForm by remember { mutableStateOf(gruppenEmail.isEmpty()) }

    val aktuelleGruppe = prefs.gruppenName

    if (zeigeResetDialog) {
        PasswortResetDialog(
            viewModel = viewModel,
            initialerGruppenName = gruppenName,
            onDismiss = { zeigeResetDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource( R.string.allgemein_settings ), style = MaterialTheme.typography.headlineSmall)

        // ---------- Bereich A: aktueller Sync-Status (immer sichtbar) ----------
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(stringResource(R.string.einstellungen_screen_text_sync_mode), style = MaterialTheme.typography.titleSmall)
                Text(
                    if (istOnline) stringResource(R.string.einstellungen_screen_text_online_gruppe, aktuelleGruppe)
                    else stringResource(R.string.einstellungen_screen_text_no_server),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (istOnline) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (istOnline) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            prefs.abmelden()
                            viewModel.setSyncModus("lokal")
                            istOnline = false
                            // lokalen UI-Zustand zuruecksetzen, damit nach dem
                            // Abmelden nichts Altes durchblitzt
                            gruppenEmail = ""
                            showEmailForm = true
                            gruppenName = ""
                            kennwort = ""
                            meldung = ""
                            meldungId = R.string.einstellungen_screen_info_abgemeldet
                            meldungParameter = emptyList()
                            istFehler = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text(stringResource(R.string.einstellungen_screen_btn_logout_titel))
                    }
                }
            }
        }

        // ---------- Bereich A (Forts.): Kontakt-E-Mail fuer Passwort-Reset ----------
        // Nur online sinnvoll: man muss das aktuelle Kennwort kennen, um die
        // E-Mail zu hinterlegen, an die spaeter der Reset-Code geht.
        if (istOnline) {
            HorizontalDivider()

            Text(
                stringResource(R.string.einstellungen_screen_text_contact_email),
                style = MaterialTheme.typography.titleMedium
            )

            // Umschalt-Button: Text und Farbe richten sich nach dem Zustand.
            Button(
                onClick = { showEmailForm = !showEmailForm },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text(if (showEmailForm) stringResource(R.string.einstellungen_screen_btn_email_form_close) else stringResource(
                    R.string.einstellungen_screen_btn_email_form_change
                ))
            }

            // Kurzinfo, welche E-Mail aktuell hinterlegt ist (nur wenn zugeklappt).
            if (!showEmailForm) {
                Text(
                    if (gruppenEmail.isNotEmpty()) stringResource(R.string.einstellungen_screen_text_email_hinterlegt, gruppenEmail)
                    else stringResource(R.string.einstellungen_screen_text_keine_email),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (showEmailForm) {
                Text(
                    stringResource(R.string.einstellungen_screen_info_email_form),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = emailEingabe,
                    onValueChange = { emailEingabe = it },
                    label = { Text(stringResource(R.string.einstellungen_screen_label_email)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = emailKennwort,
                    onValueChange = { emailKennwort = it },
                    label = { Text(stringResource(R.string.einstellungen_screen_label_aktuelles_kennwort)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (emailMeldung.isNotEmpty()) {
                    Text(
                        text = emailMeldung,
                        color = if (emailIstFehler) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary
                    )
                }

                if (emailLoading) {
                    CircularProgressIndicator()
                } else {
                    Button(
                        onClick = {
                            if (emailEingabe.isNotBlank() && emailKennwort.isNotBlank()) {
                                emailLoading = true
                                emailMeldung = ""
                                viewModel.gruppenEmailSetzen(
                                    aktuelleGruppe, emailKennwort, emailEingabe.trim()
                                ) { ergebnis ->
                                    emailLoading = false
                                    emailMeldung = ergebnis.nachricht
                                    emailIstFehler = !ergebnis.erfolg
                                    if (ergebnis.erfolg) {
                                        val neueEmail = emailEingabe.trim()
                                        gruppenEmail = neueEmail   // Anzeige aktualisieren
                                        prefs.email = neueEmail    // dauerhaft merken
                                        emailKennwort = ""         // Kennwort nicht im UI lassen
                                        showEmailForm = false      // Formular zuklappen
                                    }
                                }
                            }
                        }
                    ) {
                        Text(stringResource(R.string.einstellungen_screen_btn_email_speichern))
                    }
                }
            }
        }

        // ---------- Bereich B: Gruppe erstellen/beitreten (NUR lokal) ----------
        if (!istOnline) {
            HorizontalDivider()

            Text(
                stringResource(R.string.einstellungen_screen_titel_gruppe),
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = gruppenName,
                onValueChange = { gruppenName = it },
                label = { Text(stringResource(R.string.einstellungen_screen_label_gruppenname)) },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = kennwort,
                onValueChange = { kennwort = it },
                label = { Text(stringResource(R.string.einstellungen_screen_label_kennwort)) },
                modifier = Modifier.fillMaxWidth()
            )

            val meldungText: String? = meldungId?.let { stringResource(it, *meldungParameter.toTypedArray()) }
                ?: meldung.ifEmpty { null }
            if (meldungText != null) {
                Text(
                    text = meldungText,
                    color = if (istFehler) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary
                )
            }

            if (isLoading) {
                CircularProgressIndicator()
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (gruppenName.isNotBlank() && kennwort.isNotBlank()) {
                                isLoading = true
                                viewModel.gruppeErstellen(gruppenName.trim(), kennwort.trim()) { ergebnis ->
                                    isLoading = false
                                    meldung = ergebnis.nachricht
                                    meldungId = null
                                    meldungParameter = emptyList()
                                    istFehler = !ergebnis.erfolg
                                    if (ergebnis.erfolg && ergebnis.gruppenId != null) {
                                        prefs.syncModus = "online"
                                        prefs.gruppenName = gruppenName.trim()
                                        prefs.istFreigeschaltet = ergebnis.freigeschaltet
                                        prefs.gruppenId = ergebnis.gruppenId
                                        gruppenEmail = prefs.email
                                        showEmailForm = gruppenEmail.isEmpty()
                                        istOnline = true
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.einstellungen_screen_btn_erstellen))
                    }
                    Button(
                        onClick = {
                            if (gruppenName.isNotBlank() && kennwort.isNotBlank()) {
                                isLoading = true
                                viewModel.gruppeBeitreten(gruppenName.trim(), kennwort.trim()) { ergebnis ->
                                    isLoading = false
                                    meldung = ""
                                    meldungId = ergebnis.nachrichtRessourceId
                                    meldungParameter = ergebnis.nachrichtParameter
                                    istFehler = !ergebnis.erfolg
                                    if (ergebnis.erfolg && ergebnis.gruppenId != null) {
                                        prefs.syncModus = "online"
                                        prefs.gruppenName = gruppenName.trim()
                                        prefs.istFreigeschaltet = ergebnis.freigeschaltet
                                        prefs.gruppenId = ergebnis.gruppenId
                                        gruppenEmail = prefs.email
                                        showEmailForm = gruppenEmail.isEmpty()
                                        istOnline = true
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.einstellungen_screen_btn_beitreten))
                    }
                }

                // Reset-Einstieg: nur relevant, wenn man beitreten will.
                TextButton(onClick = { zeigeResetDialog = true }) {
                    Text(stringResource(R.string.einstellungen_screen_btn_kennwort_vergessen))
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        HorizontalDivider()

        TextButton(
            onClick = onAboutClick,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(stringResource(R.string.einstellungen_screen_btn_about))
        }
    }
}

// =====================================================================
// Reset-Dialog: zweistufig.
//  Schritt 1: Gruppenname -> Code anfordern (Antwort bewusst neutral).
//  Schritt 2: Code + neues Kennwort -> aendern.
// =====================================================================
@Composable
private fun PasswortResetDialog(
    viewModel: SpielerStatistikViewModel,
    initialerGruppenName: String,
    onDismiss: () -> Unit
) {
    var schritt by remember { mutableStateOf(1) }
    var gruppenName by remember { mutableStateOf(initialerGruppenName) }
    var code by remember { mutableStateOf("") }
    var neuesKennwort by remember { mutableStateOf("") }
    var meldung by remember { mutableStateOf("") }
    var istFehler by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = { Text(if (schritt == 1) stringResource(R.string.einstellungen_reset_dialog_titel_vergessen) else stringResource(R.string.einstellungen_reset_dialog_titel_code)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (schritt == 1) {
                    Text(
                        stringResource(R.string.einstellungen_reset_dialog_info_schritt1),
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = gruppenName,
                        onValueChange = { gruppenName = it },
                        label = { Text(stringResource(R.string.einstellungen_screen_label_gruppenname)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        stringResource(R.string.einstellungen_reset_dialog_info_schritt2),
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text(stringResource(R.string.einstellungen_reset_dialog_label_code)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = neuesKennwort,
                        onValueChange = { neuesKennwort = it },
                        label = { Text(stringResource(R.string.einstellungen_reset_dialog_label_neues_kennwort)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (meldung.isNotEmpty()) {
                    Text(
                        meldung,
                        color = if (istFehler) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            }
        },
        confirmButton = {
            if (schritt == 1) {
                TextButton(
                    enabled = !isLoading && gruppenName.isNotBlank(),
                    onClick = {
                        isLoading = true
                        meldung = ""
                        viewModel.kennwortResetAnfordern(gruppenName.trim()) { ergebnis ->
                            isLoading = false
                            // Immer zu Schritt 2 - die Antwort ist absichtlich neutral,
                            // damit nicht erkennbar ist, ob die Gruppe existiert.
                            meldung = ergebnis.nachricht
                            istFehler = false
                            schritt = 2
                        }
                    }
                ) { Text(stringResource(R.string.einstellungen_reset_dialog_btn_code_anfordern)) }
            } else {
                TextButton(
                    enabled = !isLoading && code.isNotBlank() && neuesKennwort.length >= 8,
                    onClick = {
                        isLoading = true
                        meldung = ""
                        viewModel.kennwortResetDurchfuehren(
                            gruppenName.trim(), code.trim(), neuesKennwort
                        ) { ergebnis ->
                            isLoading = false
                            meldung = ergebnis.nachricht
                            istFehler = !ergebnis.erfolg
                            if (ergebnis.erfolg) {
                                onDismiss()
                            }
                        }
                    }
                ) { Text(stringResource(R.string.einstellungen_reset_dialog_btn_kennwort_aendern)) }
            }
        },
        dismissButton = {
            TextButton(enabled = !isLoading, onClick = onDismiss) { Text(stringResource(R.string.einstellungen_reset_dialog_btn_abbrechen)) }
        }
    )
}