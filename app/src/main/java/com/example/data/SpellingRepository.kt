package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.UUID

class SpellingRepository(
    private val dao: SpellingDao,
    private val stickerDao: StickerDao,
    private val preferences: PreferencesStore
) {
    val allLists: Flow<List<SpellingListWithWords>> = dao.observeAllListsWithWords()
    val placedStickers: Flow<List<PlacedStickerEntity>> = stickerDao.observePlacedStickers()
    val hasPinSet: Flow<Boolean> = preferences.hasPinSet
    val isSlowSpeech: Flow<Boolean> = preferences.isSlowSpeech
    val boardThemeId: Flow<String> = preferences.boardThemeId

    suspend fun getListWithWords(listId: Long): SpellingListWithWords? =
        dao.getListWithWords(listId)

    suspend fun saveList(
        existingListId: Long?,
        title: String,
        words: List<WordDraft>
    ): Long = dao.saveListWithWords(existingListId, title, words)

    suspend fun deleteList(listId: Long) = dao.deleteListById(listId)

    suspend fun recordPracticeResult(listId: Long, starsEarned: Int) {
        dao.recordPracticeStars(
            listId = listId,
            stars = starsEarned.coerceIn(0, 3),
            timestamp = System.currentTimeMillis()
        )
    }

    suspend fun placeSticker(sticker: PlacedStickerEntity): Long =
        stickerDao.insertPlacedSticker(sticker)

    suspend fun updatePlacedSticker(sticker: PlacedStickerEntity) =
        stickerDao.updatePlacedSticker(sticker)

    suspend fun removePlacedSticker(placedId: Long) =
        stickerDao.deletePlacedSticker(placedId)

    suspend fun clearStickerBoard() = stickerDao.clearBoard()

    suspend fun setBoardTheme(theme: BoardTheme) = preferences.setBoardThemeId(theme.id)

    suspend fun saveParentPin(pin: String) = preferences.savePin(pin)

    suspend fun verifyParentPin(pin: String): Boolean = preferences.verifyPin(pin)

    suspend fun setSlowSpeech(enabled: Boolean) = preferences.setSlowSpeech(enabled)

    suspend fun ensureStarterListsSeeded() {
        if (preferences.hasSeededStarters()) return
        if (dao.countLists() == 0) {
            val now = System.currentTimeMillis()
            dao.saveListWithWords(
                existingListId = null,
                title = "Week 1: Everyday Adventures",
                words = listOf(
                    WordDraft(
                        localId = UUID.randomUUID().toString(),
                        word = "garden",
                        exampleSentence = "We planted bright sunflowers in our backyard garden."
                    ),
                    WordDraft(
                        localId = UUID.randomUUID().toString(),
                        word = "pencil",
                        exampleSentence = "Maya sharpened her yellow pencil before writing."
                    ),
                    WordDraft(
                        localId = UUID.randomUUID().toString(),
                        word = "rainbow",
                        exampleSentence = "A colorful rainbow stretched across the sky after the rain."
                    ),
                    WordDraft(
                        localId = UUID.randomUUID().toString(),
                        word = "friend",
                        exampleSentence = "My best friend helped me build a giant fort."
                    ),
                    WordDraft(
                        localId = UUID.randomUUID().toString(),
                        word = "puzzle",
                        exampleSentence = "We finished the hundred-piece dinosaur puzzle together."
                    )
                ),
                now = now
            )
            dao.saveListWithWords(
                existingListId = null,
                title = "Week 2: Space & Nature",
                words = listOf(
                    WordDraft(
                        localId = UUID.randomUUID().toString(),
                        word = "planet",
                        exampleSentence = "Saturn is a giant planet with icy rings."
                    ),
                    WordDraft(
                        localId = UUID.randomUUID().toString(),
                        word = "rocket",
                        exampleSentence = "The silver rocket blasted off toward the stars."
                    ),
                    WordDraft(
                        localId = UUID.randomUUID().toString(),
                        word = "forest",
                        exampleSentence = "Tall pine trees grow throughout the quiet forest."
                    ),
                    WordDraft(
                        localId = UUID.randomUUID().toString(),
                        word = "island",
                        exampleSentence = "Sea turtles rested on the warm sandy island."
                    ),
                    WordDraft(
                        localId = UUID.randomUUID().toString(),
                        word = "whisper",
                        exampleSentence = "She leaned in to whisper a funny secret."
                    )
                ),
                now = now - 60_000L
            )
        }
        preferences.markStartersSeeded()
    }

    companion object {
        /**
         * Parses comma-, semicolon-, or newline-separated words entered or pasted by a parent.
         * Preserves internal apostrophes and hyphens (e.g., "don't", "ice-cream") while trimming
         * surrounding whitespace and stray punctuation.
         */
        fun parseBulkWords(rawInput: String): List<String> {
            return rawInput
                .split(',', '\n', '\r', ';')
                .map { token ->
                    token.trim()
                        .trim { ch -> !ch.isLetterOrDigit() && ch != '\'' && ch != '-' }
                }
                .filter { it.isNotEmpty() }
        }
    }
}
