package com.example.data

import androidx.compose.ui.graphics.Color

enum class BoardTheme(
    val id: String,
    val label: String,
    val previewColor: Color
) {
    SUNNY_MEADOW("sunny_meadow", "Meadow", Color(0xFF60A5FA)),
    STARRY_SPACE("starry_space", "Space", Color(0xFF312E81)),
    CANDY_CLOUDS("candy_clouds", "Clouds", Color(0xFFF472B6)),
    OCEAN_REEF("ocean_reef", "Ocean", Color(0xFF06B6D4));

    companion object {
        fun fromId(id: String?): BoardTheme =
            entries.firstOrNull { it.id == id } ?: SUNNY_MEADOW
    }
}

data class StickerDefinition(
    val id: String,
    val name: String,
    val requiredStars: Int,
    val badgeColor: Color
)

object StickerCatalog {
    val allStickers: List<StickerDefinition> = listOf(
        StickerDefinition("golden_bee", "Happy Bee", 1, Color(0xFFFEF3C7)),
        StickerDefinition("shooting_star", "Shooting Star", 2, Color(0xFFDBEAFE)),
        StickerDefinition("rainbow_arc", "Sunny Rainbow", 3, Color(0xFFFFE4E6)),
        StickerDefinition("space_rocket", "Space Rocket", 5, Color(0xFFE0E7FF)),
        StickerDefinition("royal_crown", "Spelling Crown", 7, Color(0xFFFEF9C3)),
        StickerDefinition("party_cupcake", "Sweet Cupcake", 9, Color(0xFFFCE7F3)),
        StickerDefinition("saturn_planet", "Ringed Planet", 12, Color(0xFFEDE9FE)),
        StickerDefinition("friendly_dino", "Super Dino", 15, Color(0xFFD1FAE5)),
        StickerDefinition("magic_wand", "Magic Wand", 18, Color(0xFFF3E8FF)),
        StickerDefinition("butterfly", "Flutter Wing", 21, Color(0xFFFFEDD5)),
        StickerDefinition("trophy_cup", "Champion Cup", 25, Color(0xFFFEF3C7)),
        StickerDefinition("super_lightning", "Mega Bolt", 30, Color(0xFFE0F2FE))
    )

    fun byId(id: String): StickerDefinition? = allStickers.firstOrNull { it.id == id }

    fun unlockedForStars(totalStars: Int): List<StickerDefinition> =
        allStickers.filter { totalStars >= it.requiredStars }

    fun newlyUnlocked(previousStars: Int, newStars: Int): List<StickerDefinition> =
        allStickers.filter { it.requiredStars > previousStars && it.requiredStars <= newStars }

    fun nextLocked(totalStars: Int): StickerDefinition? =
        allStickers.firstOrNull { totalStars < it.requiredStars }
}
