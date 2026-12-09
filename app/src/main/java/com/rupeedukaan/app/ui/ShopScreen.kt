package com.rupeedukaan.app.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.rupeedukaan.app.model.DifficultyLevel
import com.rupeedukaan.app.ui.components.*
import com.rupeedukaan.app.viewmodel.ShopViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShopScreen(viewModel: ShopViewModel, onQuitApp: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.startVoiceQuestion() else viewModel.revealPriceWithVoice()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFFFFF8E1)
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. Compact Header + Inline Level Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🏪 Rupee Dukaan", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF4E342E))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Surface(shape = CircleShape, color = Color(0xFFFFECB3)) {
                            Row(Modifier.padding(horizontal = 8.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFF8F00), modifier = Modifier.size(15.dp))
                                Text(" ${state.starsEarned}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4E342E))
                            }
                        }
                        IconButton(onClick = { viewModel.toggleSettingsDialog(true) }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color(0xFF5D4037), modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { viewModel.toggleQuitDialog(true) }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Quit", tint = Color(0xFFD32F2F), modifier = Modifier.size(20.dp))
                        }
                    }
                }
                // Level Chips (Compact Height)
                Row(modifier = Modifier.fillMaxWidth().height(32.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DifficultyLevel.entries.forEach { level ->
                        FilterChip(
                            selected = state.difficulty == level,
                            onClick = { viewModel.selectDifficulty(level) },
                            label = { Text("Lvl ${level.levelNum}", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 2. Compact Vendor Card (Fixes the squeezed Ask Price button)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IndianShopkeeperCanvas(isSpeaking = state.isVendorSpeaking, modifier = Modifier.size(72.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFE8F5E9), modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = state.vendorSpeechText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    fontSize = 12.sp,
                                    lineHeight = 15.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    color = Color(0xFF1B5E20)
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    onClick = {
                                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                        if (granted) viewModel.startVoiceQuestion() else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(1.3f).height(34.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (state.isListening) Color(0xFFD32F2F) else Color(0xFFFF8F00)
                                    )
                                ) {
                                    Icon(Icons.Default.Mic, contentDescription = "Speak", modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (state.isListening) "Listening..." else "Bolkar Poochein", fontSize = 11.sp, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.revealPriceWithVoice() },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(0.9f).height(34.dp)
                                ) {
                                    Text("Ask Price", fontSize = 11.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                // 3. Compact Grocery Shelf
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(state.catalog, key = { it.id }) { item ->
                        val isSelected = state.selectedItem?.id == item.id
                        val isBought = item.id in state.boughtItemIds
                        Card(
                            modifier = Modifier
                                .width(84.dp)
                                .clickable { viewModel.selectGroceryItem(item) }
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) Color(0xFFFF8F00) else Color(0xFFD7CCC8),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = if (isBought) Color(0xFFE0F2F1) else Color.White)
                        ) {
                            Column(
                                modifier = Modifier.padding(6.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(item.emoji, fontSize = 24.sp)
                                Text(item.englishName, fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
                                Text(
                                    text = if (isSelected && (state.isPriceRevealed || state.showPriceHint)) "₹${state.currentItemPrice}" else item.hindiName.substringBefore(" "),
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal,
                                    color = if (isSelected) Color(0xFF2E7D32) else Color.Gray,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                // 4. Compact Payment Counter Tray
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFECB3)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Counter: ₹${state.counterTotal}", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF3E2723))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(
                                    onClick = { viewModel.clearCounter() },
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Reset", modifier = Modifier.size(16.dp))
                                }
                                Button(
                                    onClick = { viewModel.verifyPayment() },
                                    enabled = state.counterItems.isNotEmpty(),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier.height(32.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                                ) {
                                    Text("Pay ₹${state.counterTotal}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (state.counterItems.isEmpty()) {
                                Text("Wallet se coins aur notes par tap karein 👇", color = Color(0xFF6D4C41), fontSize = 12.sp)
                            } else {
                                state.counterItems.forEach { token ->
                                    IndianCurrencyToken(currency = token, onClick = { viewModel.returnToWallet(token) })
                                }
                            }
                        }
                    }
                }

                // 5. Compact Wallet Section
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFEBE9)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("My Wallet (Remaining: ₹${state.walletTotal})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            state.walletItems.forEach { token ->
                                IndianCurrencyToken(currency = token, onClick = { viewModel.moveToCounter(token) })
                            }
                        }
                    }
                }
            }

            if (state.showCelebration) {
                CelebrationConfettiOverlay(modifier = Modifier.fillMaxSize())
            }

            if (state.showSettingsDialog) {
                SettingsDialog(
                    currentPreset = state.walletPreset,
                    voiceEnabled = state.voiceEnabled,
                    showPriceHint = state.showPriceHint,
                    onSelectPreset = viewModel::updateWalletPreset,
                    onToggleVoice = viewModel::toggleVoice,
                    onTogglePriceHint = viewModel::togglePriceHint,
                    onDismiss = { viewModel.toggleSettingsDialog(false) }
                )
            }

            if (state.showQuitDialog) {
                QuitGameDialog(
                    starsEarned = state.starsEarned,
                    onConfirmQuit = onQuitApp,
                    onDismiss = { viewModel.toggleQuitDialog(false) }
                )
            }
        }
    }
}
