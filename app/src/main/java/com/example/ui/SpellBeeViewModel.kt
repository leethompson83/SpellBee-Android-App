package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BoardTheme
import com.example.data.PlacedStickerEntity
import com.example.data.PreferencesStore
import com.example.data.SpellingListWithWords
import com.example.data.SpellingRepository
import com.example.data.SpellingWordEntity
import com.example.data.StickerCatalog
import com.example.data.StickerDefinition
import com.example.data.WordDraft
import com.example.tts.SpeechManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

sealed interface AppDestination {
    data object KidHome : AppDestination
    data object Practice : AppDestination
    data object PracticeSummary : AppDestination
    data object StickerBoard : AppDestination
    data object ParentDashboard : AppDestination
    data object ParentListEditor : AppDestination
}

sealed interface WordFeedback {
    data object None : WordFeedback
    data class Correct(val word: String, val cheerMessage: String) : WordFeedback
    data class Missed(val typed: String, val expected: String) : WordFeedback
}

data class PracticeSessionState(
    val listId: Long = 0L,
    val listTitle: String = "",
    val queue: List<SpellingWordEntity> = emptyList(),
    val currentIndex: Int = 0,
    val missedInCurrentRound: List<SpellingWordEntity> = emptyList(),
    val isReviewRound: Boolean = false,
    val reviewRoundNumber: Int = 0,
    val totalWordsInList: Int = 0,
    val firstTryCorrectCount: Int = 0,
    val streak: Int = 0,
    val typedInput: String = "",
    val feedback: WordFeedback = WordFeedback.None,
    val starsEarned: Int = 0,
    val newlyUnlockedStickers: List<StickerDefinition> = emptyList()
) {
    val currentWord: SpellingWordEntity?
        get() = queue.getOrNull(currentIndex)

    val isLastWordInRound: Boolean
        get() = queue.isNotEmpty() && currentIndex == queue.lastIndex

    val hasMissedWordsToReview: Boolean
        get() = missedInCurrentRound.isNotEmpty()
}

enum class PinDialogPurpose {
    CREATE_INITIAL,
    ENTER_TO_UNLOCK,
    CHANGE_PIN
}

enum class PinStep {
    ENTER_CURRENT,
    ENTER_NEW,
    CONFIRM_NEW
}

data class PinDialogState(
    val isVisible: Boolean = false,
    val purpose: PinDialogPurpose = PinDialogPurpose.ENTER_TO_UNLOCK,
    val step: PinStep = PinStep.ENTER_CURRENT,
    val enteredDigits: String = "",
    val firstNewPin: String = "",
    val errorMessageRes: Int? = null
)

data class EditorState(
    val editingListId: Long? = null,
    val title: String = "",
    val bulkInput: String = "",
    val words: List<WordDraft> = emptyList(),
    val titleError: Boolean = false,
    val wordsError: Boolean = false
)

class SpellBeeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SpellingRepository
    val speechManager: SpeechManager

    val spellingLists: StateFlow<List<SpellingListWithWords>>
    val placedStickers: StateFlow<List<PlacedStickerEntity>>
    val boardTheme: StateFlow<BoardTheme>
    val hasPinSet: StateFlow<Boolean>
    val isSlowSpeech: StateFlow<Boolean>

    private val _destination = MutableStateFlow<AppDestination>(AppDestination.KidHome)
    val destination: StateFlow<AppDestination> = _destination.asStateFlow()

    private val _selectedPlacedStickerId = MutableStateFlow<Long?>(null)
    val selectedPlacedStickerId: StateFlow<Long?> = _selectedPlacedStickerId.asStateFlow()

    private val _practiceState = MutableStateFlow(PracticeSessionState())
    val practiceState: StateFlow<PracticeSessionState> = _practiceState.asStateFlow()

    private val _pinDialog = MutableStateFlow(PinDialogState())
    val pinDialog: StateFlow<PinDialogState> = _pinDialog.asStateFlow()

    private val _editorState = MutableStateFlow(EditorState())
    val editorState: StateFlow<EditorState> = _editorState.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private val cheerMessages = listOf(
        "Super speller!",
        "Way to go!",
        "You nailed it!",
        "Brilliant!",
        "Gold star work!"
    )

    init {
        val db = AppDatabase.getInstance(application)
        val prefs = PreferencesStore(application)
        repository = SpellingRepository(db.spellingDao(), db.stickerDao(), prefs)
        speechManager = SpeechManager(application)

        spellingLists = repository.allLists.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )
        placedStickers = repository.placedStickers.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )
        boardTheme = repository.boardThemeId
            .map { BoardTheme.fromId(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = BoardTheme.SUNNY_MEADOW
            )
        hasPinSet = repository.hasPinSet.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = false
        )
        isSlowSpeech = repository.isSlowSpeech.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = false
        )

        viewModelScope.launch {
            repository.ensureStarterListsSeeded()
        }
    }

    // ---------- Practice Mode ----------

    fun startPractice(listWithWords: SpellingListWithWords) {
        val ordered = listWithWords.orderedWords
        if (ordered.isEmpty()) return

        _practiceState.value = PracticeSessionState(
            listId = listWithWords.list.id,
            listTitle = listWithWords.list.title,
            queue = ordered,
            currentIndex = 0,
            missedInCurrentRound = emptyList(),
            isReviewRound = false,
            reviewRoundNumber = 0,
            totalWordsInList = ordered.size,
            firstTryCorrectCount = 0,
            streak = 0,
            typedInput = "",
            feedback = WordFeedback.None,
            starsEarned = 0
        )
        _destination.value = AppDestination.Practice
        speakCurrentWord()
    }

    fun restartPractice() {
        val listId = _practiceState.value.listId
        viewModelScope.launch {
            val fresh = repository.getListWithWords(listId)
            if (fresh != null && fresh.orderedWords.isNotEmpty()) {
                startPractice(fresh)
            } else {
                navigateHome()
            }
        }
    }

    fun updateTypedInput(newValue: String) {
        if (_practiceState.value.feedback != WordFeedback.None) return
        _practiceState.update { it.copy(typedInput = newValue) }
    }

    fun clearTypedInput() {
        if (_practiceState.value.feedback != WordFeedback.None) return
        _practiceState.update { it.copy(typedInput = "") }
    }

    fun toggleSlowSpeech() {
        val next = !isSlowSpeech.value
        viewModelScope.launch {
            repository.setSlowSpeech(next)
        }
        val current = _practiceState.value.currentWord
        if (_destination.value == AppDestination.Practice && current != null) {
            speechManager.speakWord(current.word, slow = next)
        }
    }

    fun speakCurrentWord() {
        val word = _practiceState.value.currentWord ?: return
        speechManager.speakWord(word.word, slow = isSlowSpeech.value)
    }

    fun speakCurrentSentence() {
        val word = _practiceState.value.currentWord ?: return
        speechManager.speakInSentence(
            word = word.word,
            exampleSentence = word.exampleSentence,
            slow = isSlowSpeech.value
        )
    }

    fun previewWordVoice(word: String) {
        if (word.isNotBlank()) {
            speechManager.speakWord(word, slow = false)
        }
    }

    fun checkSpelling() {
        val state = _practiceState.value
        val current = state.currentWord ?: return
        if (state.feedback != WordFeedback.None) return

        val typed = state.typedInput.trim()
        if (typed.isEmpty()) return

        val isCorrect = typed.equals(current.word.trim(), ignoreCase = true)

        if (isCorrect) {
            val cheer = cheerMessages[(state.currentIndex + state.streak) % cheerMessages.size]
            _practiceState.update {
                it.copy(
                    firstTryCorrectCount = if (!it.isReviewRound) it.firstTryCorrectCount + 1 else it.firstTryCorrectCount,
                    streak = it.streak + 1,
                    feedback = WordFeedback.Correct(word = current.word, cheerMessage = cheer)
                )
            }
            speechManager.speakEncouragement(cheer)
        } else {
            val updatedMissed = if (state.missedInCurrentRound.any { it.id == current.id }) {
                state.missedInCurrentRound
            } else {
                state.missedInCurrentRound + current
            }
            _practiceState.update {
                it.copy(
                    missedInCurrentRound = updatedMissed,
                    streak = 0,
                    feedback = WordFeedback.Missed(typed = typed, expected = current.word)
                )
            }
            speechManager.speakWord(current.word, slow = true)
        }
    }

    fun advanceToNextWord() {
        val state = _practiceState.value
        if (state.feedback == WordFeedback.None) return

        if (state.currentIndex + 1 < state.queue.size) {
            _practiceState.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    typedInput = "",
                    feedback = WordFeedback.None
                )
            }
            speakCurrentWord()
        } else if (state.missedInCurrentRound.isNotEmpty()) {
            // Automatic re-quiz of missed words at the end of the list
            val reviewQueue = state.missedInCurrentRound
            _practiceState.update {
                it.copy(
                    queue = reviewQueue,
                    currentIndex = 0,
                    missedInCurrentRound = emptyList(),
                    isReviewRound = true,
                    reviewRoundNumber = it.reviewRoundNumber + 1,
                    typedInput = "",
                    feedback = WordFeedback.None
                )
            }
            speakCurrentWord()
        } else {
            // Entire list mastered! Calculate stars (1..3) and persist locally
            val accuracy = if (state.totalWordsInList > 0) {
                state.firstTryCorrectCount.toFloat() / state.totalWordsInList.toFloat()
            } else {
                1f
            }
            val stars = when {
                accuracy >= 0.90f -> 3
                accuracy >= 0.65f -> 2
                else -> 1
            }
            val previousTotalStars = spellingLists.value.sumOf { it.list.totalStarsEarned }
            val unlockedNow = StickerCatalog.newlyUnlocked(
                previousStars = previousTotalStars,
                newStars = previousTotalStars + stars
            )

            _practiceState.update {
                it.copy(
                    starsEarned = stars,
                    newlyUnlockedStickers = unlockedNow
                )
            }
            _destination.value = AppDestination.PracticeSummary

            viewModelScope.launch {
                repository.recordPracticeResult(state.listId, stars)
            }
            val celebrationPhrase = when {
                unlockedNow.isNotEmpty() ->
                    "Hooray! You earned $stars golden stars and unlocked a brand new sticker!"
                stars == 3 -> "Hooray! You earned three golden stars!"
                stars == 2 -> "Great job! You earned two golden stars!"
                else -> "You finished every word and earned a golden star!"
            }
            speechManager.speakEncouragement(celebrationPhrase)
        }
    }

    fun navigateHome() {
        speechManager.stop()
        _selectedPlacedStickerId.value = null
        _destination.value = AppDestination.KidHome
    }

    // ---------- Sticker Reward Board ----------

    fun openStickerBoard() {
        speechManager.stop()
        _selectedPlacedStickerId.value = null
        _destination.value = AppDestination.StickerBoard
    }

    fun selectBoardTheme(theme: BoardTheme) {
        viewModelScope.launch {
            repository.setBoardTheme(theme)
        }
    }

    fun placeStickerOnBoard(sticker: StickerDefinition) {
        viewModelScope.launch {
            // Slight playful scatter near center so multiple stickers are all easy to see and drag
            val x = (0.30f + Random.nextFloat() * 0.40f).coerceIn(0.15f, 0.85f)
            val y = (0.28f + Random.nextFloat() * 0.44f).coerceIn(0.18f, 0.82f)
            val tilt = (-10..10).random().toFloat()
            val newId = repository.placeSticker(
                PlacedStickerEntity(
                    stickerId = sticker.id,
                    xFraction = x,
                    yFraction = y,
                    scale = 1.0f,
                    rotationDeg = tilt,
                    zOrder = System.currentTimeMillis()
                )
            )
            _selectedPlacedStickerId.value = newId
        }
    }

    fun selectPlacedSticker(placedId: Long?) {
        _selectedPlacedStickerId.value = placedId
    }

    fun movePlacedSticker(sticker: PlacedStickerEntity, newX: Float, newY: Float) {
        viewModelScope.launch {
            repository.updatePlacedSticker(
                sticker.copy(
                    xFraction = newX.coerceIn(0.08f, 0.92f),
                    yFraction = newY.coerceIn(0.10f, 0.90f),
                    zOrder = System.currentTimeMillis()
                )
            )
        }
    }

    fun scalePlacedSticker(sticker: PlacedStickerEntity, newScale: Float) {
        viewModelScope.launch {
            repository.updatePlacedSticker(
                sticker.copy(scale = newScale.coerceIn(0.65f, 1.65f))
            )
        }
    }

    fun rotatePlacedSticker(sticker: PlacedStickerEntity, newRotation: Float) {
        viewModelScope.launch {
            repository.updatePlacedSticker(
                sticker.copy(rotationDeg = newRotation.coerceIn(-45f, 45f))
            )
        }
    }

    fun removePlacedSticker(placedId: Long) {
        viewModelScope.launch {
            repository.removePlacedSticker(placedId)
            if (_selectedPlacedStickerId.value == placedId) {
                _selectedPlacedStickerId.value = null
            }
        }
    }

    fun clearStickerBoard() {
        viewModelScope.launch {
            repository.clearStickerBoard()
            _selectedPlacedStickerId.value = null
        }
    }

    // ---------- Parent PIN Protection ----------

    fun requestParentModeAccess() {
        viewModelScope.launch {
            val pinAlreadySet = repository.hasPinSet.first()
            _pinDialog.value = if (pinAlreadySet) {
                PinDialogState(
                    isVisible = true,
                    purpose = PinDialogPurpose.ENTER_TO_UNLOCK,
                    step = PinStep.ENTER_CURRENT
                )
            } else {
                PinDialogState(
                    isVisible = true,
                    purpose = PinDialogPurpose.CREATE_INITIAL,
                    step = PinStep.ENTER_NEW
                )
            }
        }
    }

    fun requestChangePin() {
        _pinDialog.value = PinDialogState(
            isVisible = true,
            purpose = PinDialogPurpose.CHANGE_PIN,
            step = PinStep.ENTER_CURRENT
        )
    }

    fun dismissPinDialog() {
        _pinDialog.value = PinDialogState(isVisible = false)
    }

    fun onPinDigitPressed(digit: Char) {
        val current = _pinDialog.value
        if (!current.isVisible || current.enteredDigits.length >= PIN_LENGTH) return

        val updatedDigits = current.enteredDigits + digit
        _pinDialog.update { it.copy(enteredDigits = updatedDigits, errorMessageRes = null) }

        if (updatedDigits.length == PIN_LENGTH) {
            handleCompletedPinEntry(updatedDigits)
        }
    }

    fun onPinBackspace() {
        _pinDialog.update { state ->
            if (state.enteredDigits.isEmpty()) state
            else state.copy(enteredDigits = state.enteredDigits.dropLast(1), errorMessageRes = null)
        }
    }

    fun onPinClear() {
        _pinDialog.update { it.copy(enteredDigits = "", errorMessageRes = null) }
    }

    private fun handleCompletedPinEntry(pin: String) {
        val current = _pinDialog.value
        viewModelScope.launch {
            when (current.purpose) {
                PinDialogPurpose.ENTER_TO_UNLOCK -> {
                    val ok = repository.verifyParentPin(pin)
                    if (ok) {
                        _pinDialog.value = PinDialogState(isVisible = false)
                        _destination.value = AppDestination.ParentDashboard
                    } else {
                        _pinDialog.update {
                            it.copy(
                                enteredDigits = "",
                                errorMessageRes = com.example.R.string.pin_error_incorrect
                            )
                        }
                    }
                }

                PinDialogPurpose.CREATE_INITIAL -> {
                    when (current.step) {
                        PinStep.ENTER_NEW -> {
                            _pinDialog.update {
                                it.copy(
                                    step = PinStep.CONFIRM_NEW,
                                    firstNewPin = pin,
                                    enteredDigits = "",
                                    errorMessageRes = null
                                )
                            }
                        }
                        PinStep.CONFIRM_NEW -> {
                            if (pin == current.firstNewPin) {
                                repository.saveParentPin(pin)
                                _pinDialog.value = PinDialogState(isVisible = false)
                                _destination.value = AppDestination.ParentDashboard
                            } else {
                                _pinDialog.update {
                                    it.copy(
                                        step = PinStep.ENTER_NEW,
                                        firstNewPin = "",
                                        enteredDigits = "",
                                        errorMessageRes = com.example.R.string.pin_error_mismatch
                                    )
                                }
                            }
                        }
                        else -> Unit
                    }
                }

                PinDialogPurpose.CHANGE_PIN -> {
                    when (current.step) {
                        PinStep.ENTER_CURRENT -> {
                            val ok = repository.verifyParentPin(pin)
                            if (ok) {
                                _pinDialog.update {
                                    it.copy(
                                        step = PinStep.ENTER_NEW,
                                        enteredDigits = "",
                                        errorMessageRes = null
                                    )
                                }
                            } else {
                                _pinDialog.update {
                                    it.copy(
                                        enteredDigits = "",
                                        errorMessageRes = com.example.R.string.pin_error_incorrect
                                    )
                                }
                            }
                        }
                        PinStep.ENTER_NEW -> {
                            _pinDialog.update {
                                it.copy(
                                    step = PinStep.CONFIRM_NEW,
                                    firstNewPin = pin,
                                    enteredDigits = "",
                                    errorMessageRes = null
                                )
                            }
                        }
                        PinStep.CONFIRM_NEW -> {
                            if (pin == current.firstNewPin) {
                                repository.saveParentPin(pin)
                                _pinDialog.value = PinDialogState(isVisible = false)
                                _statusBannerMessage.value = "Parent PIN updated!"
                            } else {
                                _pinDialog.update {
                                    it.copy(
                                        step = PinStep.ENTER_NEW,
                                        firstNewPin = "",
                                        enteredDigits = "",
                                        errorMessageRes = com.example.R.string.pin_error_mismatch
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    fun clearStatusBanner() {
        _statusBannerMessage.value = null
    }

    // ---------- Parent Mode List Management ----------

    fun openNewListEditor() {
        _editorState.value = EditorState(
            editingListId = null,
            title = "",
            bulkInput = "",
            words = emptyList()
        )
        _destination.value = AppDestination.ParentListEditor
    }

    fun openEditListEditor(listWithWords: SpellingListWithWords) {
        _editorState.value = EditorState(
            editingListId = listWithWords.list.id,
            title = listWithWords.list.title,
            bulkInput = "",
            words = listWithWords.orderedWords.map { wordEntity ->
                WordDraft(
                    localId = UUID.randomUUID().toString(),
                    word = wordEntity.word,
                    exampleSentence = wordEntity.exampleSentence
                )
            }
        )
        _destination.value = AppDestination.ParentListEditor
    }

    fun closeListEditor() {
        speechManager.stop()
        _destination.value = AppDestination.ParentDashboard
    }

    fun updateEditorTitle(title: String) {
        _editorState.update { it.copy(title = title, titleError = false) }
    }

    fun updateEditorBulkInput(bulk: String) {
        _editorState.update { it.copy(bulkInput = bulk, wordsError = false) }
    }

    fun parseAndAppendBulkWords() {
        val raw = _editorState.value.bulkInput
        val parsed = SpellingRepository.parseBulkWords(raw)
        if (parsed.isEmpty()) return

        _editorState.update { current ->
            val existingLower = current.words.map { it.word.trim().lowercase() }.toMutableSet()
            val newDrafts = parsed.mapNotNull { candidate ->
                val lower = candidate.lowercase()
                if (lower in existingLower) {
                    null
                } else {
                    existingLower.add(lower)
                    WordDraft(
                        localId = UUID.randomUUID().toString(),
                        word = candidate,
                        exampleSentence = ""
                    )
                }
            }
            current.copy(
                words = current.words + newDrafts,
                bulkInput = "",
                wordsError = false
            )
        }
    }

    fun addBlankWordRow() {
        _editorState.update { current ->
            current.copy(
                words = current.words + WordDraft(
                    localId = UUID.randomUUID().toString(),
                    word = "",
                    exampleSentence = ""
                ),
                wordsError = false
            )
        }
    }

    fun updateWordDraftText(localId: String, newWord: String) {
        _editorState.update { current ->
            current.copy(
                words = current.words.map { draft ->
                    if (draft.localId == localId) draft.copy(word = newWord) else draft
                },
                wordsError = false
            )
        }
    }

    fun updateWordDraftSentence(localId: String, newSentence: String) {
        _editorState.update { current ->
            current.copy(
                words = current.words.map { draft ->
                    if (draft.localId == localId) draft.copy(exampleSentence = newSentence) else draft
                }
            )
        }
    }

    fun removeWordDraft(localId: String) {
        _editorState.update { current ->
            current.copy(words = current.words.filterNot { it.localId == localId })
        }
    }

    fun saveCurrentList() {
        val state = _editorState.value

        // If parent pasted words in bulk box and forgot to tap "Add Words", include them automatically!
        val autoParsed = if (state.bulkInput.isNotBlank()) {
            val existingLower = state.words.map { it.word.trim().lowercase() }.toMutableSet()
            SpellingRepository.parseBulkWords(state.bulkInput).mapNotNull { candidate ->
                if (existingLower.add(candidate.lowercase())) {
                    WordDraft(localId = UUID.randomUUID().toString(), word = candidate)
                } else {
                    null
                }
            }
        } else {
            emptyList()
        }

        val combinedWords = (state.words + autoParsed).filter { it.word.trim().isNotEmpty() }
        val hasTitleError = state.title.trim().isEmpty()
        val hasWordsError = combinedWords.isEmpty()

        if (hasTitleError || hasWordsError) {
            _editorState.update {
                it.copy(
                    titleError = hasTitleError,
                    wordsError = hasWordsError
                )
            }
            return
        }

        viewModelScope.launch {
            repository.saveList(
                existingListId = state.editingListId,
                title = state.title.trim(),
                words = combinedWords
            )
            _statusBannerMessage.value = "Saved \"${state.title.trim()}\" (${combinedWords.size} words)"
            _destination.value = AppDestination.ParentDashboard
        }
    }

    fun deleteList(listId: Long, listTitle: String) {
        viewModelScope.launch {
            repository.deleteList(listId)
            _statusBannerMessage.value = "Deleted \"$listTitle\""
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechManager.shutdown()
    }

    companion object {
        const val PIN_LENGTH = 4
    }
}
