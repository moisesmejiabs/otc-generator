package com.example.otcgenerator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.runtime.*
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import java.security.MessageDigest
import java.util.*
import androidx.compose.ui.platform.LocalContext


class OTCGeneratorActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OTCGeneratorScreen()
        }
    }
}

@Composable
fun OTCGeneratorScreen() {
    var uniqueId by remember { mutableStateOf("") }
    var selectedDuration by remember { mutableStateOf("Daily (24h)") }
    var result by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }

    val durationOptions = listOf("Daily (24h)", "Weekly (7d)", "Monthly (30d)")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = uniqueId,
            onValueChange = { uniqueId = it },
            label = { Text("Paste Unique App ID here") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Dropdown menu for duration
        Box {
            Button(onClick = { showMenu = true }) {
                Text(selectedDuration)
            }
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false }
            ) {
                durationOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            selectedDuration = option
                            showMenu = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Generate button
        Button(onClick = {
            if (uniqueId.isNotBlank()) {
                val intervalMillis = when (selectedDuration) {
                    "Weekly (7d)" -> 1000L * 60 * 60 * 24 * 7
                    "Monthly (30d)" -> 1000L * 60 * 60 * 24 * 30
                    else -> 1000L * 60 * 60 * 24 // daily
                }

                val timeSlice = System.currentTimeMillis() / intervalMillis
                val raw = "MySuperSecret2025-$uniqueId-$timeSlice"
                val code = sha256(raw).substring(0, 6).uppercase(Locale.US)
                result = "OTC for $selectedDuration:\n$code"
            } else {
                result = "Please enter a Unique App ID"
            }
        }) {
            Text("Generate OTC")
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(text = result, style = MaterialTheme.typography.bodyLarge)

        Spacer(modifier = Modifier.height(16.dp))

        // Copy button (only enabled when code exists)
        val context = LocalContext.current
        Button(
            onClick = {
                val clipboard =
                    context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("OTC", result)
                clipboard.setPrimaryClip(clip)
                result = "✅ OTC copied to clipboard!"
            },
            enabled = result.isNotBlank()
        ) {
            Text("Copy OTC")
        }
    }
}

fun sha256(input: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val hash = digest.digest(input.toByteArray())
    return hash.joinToString("") { "%02x".format(it) }
}
