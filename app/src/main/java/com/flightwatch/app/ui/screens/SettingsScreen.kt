package com.flightwatch.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.flightwatch.app.ui.FlightViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: FlightViewModel, onBack: () -> Unit) {
    var apiKey by remember { mutableStateOf(viewModel.currentApiKey()) }
    var saved by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Impostazioni") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = null) }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Chiave API AviationStack", style = MaterialTheme.typography.titleMedium)
            Text(
                "Serve una chiave gratuita per vedere stato, orari e ritardi dei voli. " +
                    "Registrati gratis, poi incolla qui la tua Access Key.",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedButton(onClick = {
                uriHandler.openUri("https://aviationstack.com/signup/free")
            }) {
                Text("Apri pagina di registrazione gratuita")
            }

            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it; saved = false },
                label = { Text("La tua Access Key") },
                singleLine = true,
                keyboardOptions = KeyboardOptions.Default,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    viewModel.saveApiKey(apiKey)
                    saved = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Salva")
            }

            if (saved) {
                Text("Chiave salvata ✓", color = MaterialTheme.colorScheme.primary)
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "La chiave resta solo su questo telefono, non viene mai inviata a nessuno " +
                    "tranne ad AviationStack quando cerchi un volo.",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
