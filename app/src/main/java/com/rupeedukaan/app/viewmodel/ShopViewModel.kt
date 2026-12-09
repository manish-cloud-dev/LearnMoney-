package com.rupeedukaan.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rupeedukaan.app.audio.VoiceShopManager
import com.rupeedukaan.app.model.CurrencyItem
import com.rupeedukaan.app.model.DifficultyLevel
import com.rupeedukaan.app.model.GroceryCatalogData
import com.rupeedukaan.app.model.GroceryProduct
import com.rupeedukaan.app.model.ShopUiState
import com.rupeedukaan.app.model.WalletPreset
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class ShopViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(ShopUiState())
    val uiState: StateFlow<ShopUiState> = _uiState.asStateFlow()

    private var shelfPriceMap: Map<String, Int> = emptyMap()

    private val voiceManager = VoiceShopManager(
        context = application,
        onListeningStateChanged = { listening -> _uiState.update { it.copy(isListening = listening) } },
        onSpeakingStateChanged = { speaking -> _uiState.update { it.copy(isVendorSpeaking = speaking) } },
        onSpeechMatched = { revealPriceWithVoice() },
        onSpeechError = { msg -> _uiState.update { it.copy(vendorSpeechText = msg) } }
    )

    init {
        val items = GroceryCatalogData.allItems
        shelfPriceMap = assignShelfPrices(items, DifficultyLevel.EASY)
        val firstItem = items.first()
        _uiState.update {
            it.copy(
                catalog = items,
                selectedItem = firstItem,
                currentItemPrice = shelfPriceMap[firstItem.id] ?: 5,
                walletItems = buildWallet(WalletPreset.STANDARD_50)
            )
        }
    }

    private fun buildWallet(preset: WalletPreset): List<CurrencyItem> =
        preset.denominations.map { CurrencyItem(value = it) }

    private fun generatePriceForLevel(level: DifficultyLevel): Int =
        Random.nextInt(level.priceRange.first, level.priceRange.last + 1)

    private fun assignShelfPrices(items: List<GroceryProduct>, level: DifficultyLevel): Map<String, Int> =
        items.associate { it.id to generatePriceForLevel(level) }

    fun selectDifficulty(level: DifficultyLevel) {
        val items = _uiState.value.catalog
        shelfPriceMap = assignShelfPrices(items, level)
        val currentItem = _uiState.value.selectedItem ?: items.first()
        _uiState.update {
            it.copy(
                difficulty = level,
                selectedItem = currentItem,
                currentItemPrice = shelfPriceMap[currentItem.id] ?: generatePriceForLevel(level),
                isPriceRevealed = false,
                counterItems = emptyList(),
                walletItems = buildWallet(it.walletPreset),
                vendorSpeechText = "Naya level! ${currentItem.englishName} par tap karke daam poochein."
            )
        }
    }

    fun selectGroceryItem(item: GroceryProduct) {
        if (_uiState.value.selectedItem?.id == item.id) return

        val lockedPrice = shelfPriceMap[item.id] ?: generatePriceForLevel(_uiState.value.difficulty)
        _uiState.update {
            it.copy(
                selectedItem = item,
                currentItemPrice = lockedPrice,
                isPriceRevealed = false,
                counterItems = emptyList(),
                walletItems = buildWallet(it.walletPreset),
                vendorSpeechText = "Aapne ${item.englishName} chuna! Mic dabakar poochein: 'Yeh kitne ka hai?'"
            )
        }
    }

    fun startVoiceQuestion() {
        val item = _uiState.value.selectedItem ?: return
        voiceManager.startListening(listOf(item.englishName, item.ttsHindiName))
    }

    fun revealPriceWithVoice() {
        val state = _uiState.value
        val item = state.selectedItem ?: return
        val reply = "Yeh ${item.ttsHindiName} ${state.currentItemPrice} rupaye ka hai!"
        _uiState.update {
            it.copy(isPriceRevealed = true, vendorSpeechText = reply)
        }
        voiceManager.speak(reply, state.voiceEnabled)
    }

    fun moveToCounter(currency: CurrencyItem) {
        _uiState.update { state ->
            if (state.walletItems.none { it.id == currency.id }) return@update state
            state.copy(
                walletItems = state.walletItems.filterNot { it.id == currency.id },
                counterItems = state.counterItems + currency
            )
        }
    }

    fun returnToWallet(currency: CurrencyItem) {
        _uiState.update { state ->
            if (state.counterItems.none { it.id == currency.id }) return@update state
            state.copy(
                counterItems = state.counterItems.filterNot { it.id == currency.id },
                walletItems = (state.walletItems + currency).sortedByDescending { it.value }
            )
        }
    }

    fun clearCounter() {
        _uiState.update { state ->
            state.copy(
                counterItems = emptyList(),
                walletItems = buildWallet(state.walletPreset)
            )
        }
    }

    fun verifyPayment() {
        val state = _uiState.value
        val target = state.currentItemPrice
        val paid = state.counterTotal
        when {
            paid == target -> {
                val praise = "Shabaash! Bilkul sahi! ₹$target poore hue!"
                val updatedBought = state.boughtItemIds + (state.selectedItem?.id ?: "")
                _uiState.update {
                    it.copy(
                        vendorSpeechText = praise,
                        showCelebration = true,
                        starsEarned = it.starsEarned + 1,
                        boughtItemIds = updatedBought
                    )
                }
                voiceManager.speak(praise, state.voiceEnabled)
                viewModelScope.launch {
                    delay(2400)
                    advanceToNextItem()
                }
            }
            paid < target -> {
                val diff = target - paid
                val hint = if (state.showPriceHint) "Thoda aur chahiye! Abhi ₹$diff aur rakhein." else "Thoda aur chahiye! Aur sikke ya note rakhein."
                _uiState.update { it.copy(vendorSpeechText = hint) }
                voiceManager.speak("Thoda aur chahiye!", state.voiceEnabled)
            }
            else -> {
                val hint = if (state.showPriceHint) "Yeh zyada ho gaya! ₹$target hi dene hain." else "Yeh zyada ho gaya! Kuch paise wapas wallet mein rakhein."
                _uiState.update { it.copy(vendorSpeechText = hint) }
                voiceManager.speak("Yeh zyada ho gaya!", state.voiceEnabled)
            }
        }
    }

    private fun advanceToNextItem() {
        val state = _uiState.value
        val remaining = state.catalog.filterNot { it.id in state.boughtItemIds }
        val isNewRound = remaining.isEmpty()

        if (isNewRound) {
            shelfPriceMap = assignShelfPrices(state.catalog, state.difficulty)
        }

        val next = remaining.firstOrNull() ?: state.catalog.first()
        val resetBought = if (isNewRound) emptySet() else state.boughtItemIds

        _uiState.update {
            it.copy(
                showCelebration = false,
                boughtItemIds = resetBought,
                selectedItem = next,
                currentItemPrice = shelfPriceMap[next.id] ?: generatePriceForLevel(it.difficulty),
                isPriceRevealed = false,
                counterItems = emptyList(),
                walletItems = buildWallet(it.walletPreset),
                vendorSpeechText = "Ab ${next.englishName} kharidein! Poochein: 'Yeh kitne ka hai?'"
            )
        }
    }

    fun toggleSettingsDialog(show: Boolean) = _uiState.update { it.copy(showSettingsDialog = show) }
    fun toggleQuitDialog(show: Boolean) = _uiState.update { it.copy(showQuitDialog = show) }

    fun updateWalletPreset(preset: WalletPreset) {
        _uiState.update {
            it.copy(
                walletPreset = preset,
                counterItems = emptyList(),
                walletItems = buildWallet(preset)
            )
        }
    }

    fun toggleVoice(enabled: Boolean) = _uiState.update { it.copy(voiceEnabled = enabled) }
    fun togglePriceHint(enabled: Boolean) = _uiState.update { it.copy(showPriceHint = enabled) }

    override fun onCleared() {
        voiceManager.release()
        super.onCleared()
    }
}
