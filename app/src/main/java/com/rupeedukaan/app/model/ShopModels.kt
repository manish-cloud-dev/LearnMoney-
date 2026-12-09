package com.rupeedukaan.app.model

import java.util.UUID

enum class DifficultyLevel(val levelNum: Int, val label: String, val priceRange: IntRange) {
    EASY(1, "Level 1 • ₹1–₹15", 1..15),
    MEDIUM(2, "Level 2 • ₹16–₹35", 16..35),
    CHALLENGE(3, "Level 3 • ₹36–₹49", 36..49)
}

enum class WalletPreset(val title: String, val totalAmount: Int, val denominations: List<Int>) {
    STANDARD_50("Standard ₹50 Wallet", 50, listOf(20, 10, 5, 5, 2, 2, 2, 2, 1, 1)),
    SAVER_30("Starter ₹30 Wallet", 30, listOf(10, 10, 5, 2, 2, 1)),
    BIG_BASKET_75("Big Basket ₹75 Wallet", 75, listOf(20, 20, 10, 10, 5, 5, 2, 2, 1))
}

data class CurrencyItem(
    val id: String = UUID.randomUUID().toString(),
    val value: Int,
    val isNote: Boolean = value >= 10
)

data class GroceryProduct(
    val id: String,
    val englishName: String,
    val hindiName: String,
    val ttsHindiName: String,
    val emoji: String,
    val defaultPrice: Int
)

data class ShopUiState(
    val difficulty: DifficultyLevel = DifficultyLevel.EASY,
    val walletPreset: WalletPreset = WalletPreset.STANDARD_50,
    val voiceEnabled: Boolean = true,
    val showPriceHint: Boolean = true,
    val catalog: List<GroceryProduct> = emptyList(),
    val selectedItem: GroceryProduct? = null,
    val currentItemPrice: Int = 10,
    val isPriceRevealed: Boolean = false,
    val boughtItemIds: Set<String> = emptySet(),
    val walletItems: List<CurrencyItem> = emptyList(),
    val counterItems: List<CurrencyItem> = emptyList(),
    val vendorSpeechText: String = "Namaste! Kisi cheez par tap karein aur poochein: 'Yeh kitne ka hai?'",
    val isListening: Boolean = false,
    val isVendorSpeaking: Boolean = false,
    val showCelebration: Boolean = false,
    val starsEarned: Int = 0,
    val showSettingsDialog: Boolean = false,
    val showQuitDialog: Boolean = false
) {
    val counterTotal: Int get() = counterItems.sumOf { it.value }
    val walletTotal: Int get() = walletItems.sumOf { it.value }
}

object GroceryCatalogData {
    val allItems = listOf(
        GroceryProduct("milk", "Milk", "दूध (Doodh)", "doodh", "🥛", 12),
        GroceryProduct("bread", "Bread", "ब्रेड (Bread)", "bread", "🍞", 15),
        GroceryProduct("butter", "Butter", "मक्खन (Makkhan)", "makkhan", "🧈", 28),
        GroceryProduct("apple", "Apple", "सेब (Seb)", "seb", "🍎", 10),
        GroceryProduct("banana", "Banana", "केला (Kela)", "kela", "🍌", 6),
        GroceryProduct("tomato", "Tomato", "टमाटर (Tamatar)", "tamatar", "🍅", 8),
        GroceryProduct("potato", "Potato", "आलू (Aaloo)", "aaloo", "🥔", 5),
        GroceryProduct("biscuit", "Biscuit", "बिस्किट (Biscuit)", "biscuit", "🍪", 10),
        GroceryProduct("juice", "Mango Juice", "आम का जूस (Juice)", "aam ka juice", "🧃", 20)
    )
}
