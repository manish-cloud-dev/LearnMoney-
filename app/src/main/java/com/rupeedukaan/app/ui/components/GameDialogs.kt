package com.rupeedukaan.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rupeedukaan.app.model.WalletPreset

@Composable
fun SettingsDialog(
    currentPreset: WalletPreset,
    voiceEnabled: Boolean,
    showPriceHint: Boolean,
    onSelectPreset: (WalletPreset) -> Unit,
    onToggleVoice: (Boolean) -> Unit,
    onTogglePriceHint: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Dukaan Settings • सेटिंग्स", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Wallet Money (बटुआ राशि):", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                WalletPreset.entries.forEach { preset ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = preset == currentPreset,
                                onClick = { onSelectPreset(preset) }
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = preset == currentPreset, onClick = { onSelectPreset(preset) })
                        Text(text = preset.title, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Vendor Voice (आवाज़)")
                    Switch(checked = voiceEnabled, onCheckedChange = onToggleVoice)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Show Price Tag Hint")
                    Switch(checked = showPriceHint, onCheckedChange = onTogglePriceHint)
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Done") }
        }
    )
}

@Composable
fun QuitGameDialog(
    starsEarned: Int,
    onConfirmQuit: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Quit Rupee Dukaan?", fontWeight = FontWeight.Bold) },
        text = {
            Text("Aapne ab tak $starsEarned ⭐ stars jeete hain! Kya aap game band karna chahte hain?")
        },
        confirmButton = {
            Button(
                onClick = onConfirmQuit,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
            ) {
                Text("Quit Game")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep Playing")
            }
        }
    )
}
