package com.example.forgemodcompiler

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ForgeApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgeApp() {
    var version by remember { mutableStateOf("1.12.2") }
    var target by remember { mutableStateOf("GitHub Actions") }
    var sourcePath by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Idle") }
    var progress by remember { mutableStateOf(0) }
    var message by remember { mutableStateOf("Pilih versi, target, dan source path, lalu tekan Build.") }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("ForgeModCompiler") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Versi Minecraft
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Versi Minecraft", style = MaterialTheme.typography.titleMedium)
                    Row {
                        listOf("1.7.10", "1.12.2", "1.16.5").forEach { v ->
                            Button(
                                onClick = { version = v },
                                colors = if (version == v) ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary) else ButtonDefaults.buttonColors()
                            ) { Text(v) }
                        }
                    }
                }
            }

            // Target build
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Target Build", style = MaterialTheme.typography.titleMedium)
                    Row {
                        listOf("GitHub Actions", "Lokal (Termux)").forEach { t ->
                            Button(
                                onClick = { target = t },
                                colors = if (target == t) ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary) else ButtonDefaults.buttonColors()
                            ) { Text(t) }
                        }
                    }
                }
            }

            // Source path
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = sourcePath,
                        onValueChange = { sourcePath = it },
                        label = { Text("Path source mod (opsional; kosongkan untuk contoh) - contoh: /sdcard/Download/mod.zip") }
                    )
                }
            }

            // Tombol build
            Button(
                onClick = {
                    status = "Memproses..."
                    progress = 10
                    message = "Build untuk versi $version via $target..."
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Text("Mulai Build")
                }
            }

            // Progress dan status
            LinearProgressIndicator(
                progress = progress / 100f,
                modifier = Modifier.fillMaxWidth()
            )
            Text(text = message)
            Text(text = "Status: $status")
        }
    }
}