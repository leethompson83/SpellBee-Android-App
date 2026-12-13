package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppDestination
import com.example.ui.SpellBeeViewModel
import com.example.ui.components.ParentPinDialog
import com.example.ui.screens.KidHomeScreen
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.ParentListEditorScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.PracticeSummaryScreen
import com.example.ui.screens.StickerBoardScreen
import com.example.ui.theme.SpellBeeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SpellBeeTheme {
                SpellBeeApp()
            }
        }
    }
}

@Composable
fun SpellBeeApp(
    viewModel: SpellBeeViewModel = viewModel()
) {
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val spellingLists by viewModel.spellingLists.collectAsStateWithLifecycle()
    val practiceState by viewModel.practiceState.collectAsStateWithLifecycle()
    val pinDialogState by viewModel.pinDialog.collectAsStateWithLifecycle()
    val editorState by viewModel.editorState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusBannerMessage.collectAsStateWithLifecycle()
    val isSlowSpeech by viewModel.isSlowSpeech.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.speechManager.isSpeaking.collectAsStateWithLifecycle()
    val isTtsUnavailable by viewModel.speechManager.isUnavailable.collectAsStateWithLifecycle()
    val placedStickers by viewModel.placedStickers.collectAsStateWithLifecycle()
    val boardTheme by viewModel.boardTheme.collectAsStateWithLifecycle()
    val selectedPlacedStickerId by viewModel.selectedPlacedStickerId.collectAsStateWithLifecycle()

    val totalStars = spellingLists.sumOf { it.list.totalStarsEarned }

    when (destination) {
        AppDestination.KidHome -> {
            KidHomeScreen(
                lists = spellingLists,
                onStartPractice = viewModel::startPractice,
                onOpenStickerBoard = viewModel::openStickerBoard,
                onOpenParentMode = viewModel::requestParentModeAccess
            )
        }

        AppDestination.Practice -> {
            PracticeScreen(
                state = practiceState,
                isSpeaking = isSpeaking,
                isTtsUnavailable = isTtsUnavailable,
                isSlowSpeech = isSlowSpeech,
                onRepeatWord = viewModel::speakCurrentWord,
                onHearSentence = viewModel::speakCurrentSentence,
                onToggleSlowSpeech = viewModel::toggleSlowSpeech,
                onInputChanged = viewModel::updateTypedInput,
                onClearInput = viewModel::clearTypedInput,
                onCheckSpelling = viewModel::checkSpelling,
                onAdvanceNext = viewModel::advanceToNextWord,
                onExit = viewModel::navigateHome
            )
        }

        AppDestination.PracticeSummary -> {
            PracticeSummaryScreen(
                state = practiceState,
                onOpenStickerBoard = viewModel::openStickerBoard,
                onPracticeAgain = viewModel::restartPractice,
                onBackHome = viewModel::navigateHome
            )
        }

        AppDestination.StickerBoard -> {
            StickerBoardScreen(
                totalStars = totalStars,
                boardTheme = boardTheme,
                placedStickers = placedStickers,
                selectedPlacedId = selectedPlacedStickerId,
                onSelectBoardTheme = viewModel::selectBoardTheme,
                onPlaceSticker = viewModel::placeStickerOnBoard,
                onSelectPlacedSticker = viewModel::selectPlacedSticker,
                onMoveSticker = viewModel::movePlacedSticker,
                onScaleSticker = viewModel::scalePlacedSticker,
                onRotateSticker = viewModel::rotatePlacedSticker,
                onRemovePlacedSticker = viewModel::removePlacedSticker,
                onClearBoard = viewModel::clearStickerBoard,
                onBack = viewModel::navigateHome
            )
        }

        AppDestination.ParentDashboard -> {
            ParentDashboardScreen(
                lists = spellingLists,
                statusMessage = statusMessage,
                onClearStatusMessage = viewModel::clearStatusBanner,
                onCreateNewList = viewModel::openNewListEditor,
                onEditList = viewModel::openEditListEditor,
                onDeleteList = viewModel::deleteList,
                onChangePin = viewModel::requestChangePin,
                onExitToKidsMode = viewModel::navigateHome
            )
        }

        AppDestination.ParentListEditor -> {
            ParentListEditorScreen(
                state = editorState,
                onTitleChanged = viewModel::updateEditorTitle,
                onBulkInputChanged = viewModel::updateEditorBulkInput,
                onParseBulkWords = viewModel::parseAndAppendBulkWords,
                onAddBlankWord = viewModel::addBlankWordRow,
                onWordTextChanged = viewModel::updateWordDraftText,
                onWordSentenceChanged = viewModel::updateWordDraftSentence,
                onRemoveWord = viewModel::removeWordDraft,
                onPreviewVoice = viewModel::previewWordVoice,
                onSave = viewModel::saveCurrentList,
                onCancel = viewModel::closeListEditor
            )
        }
    }

    ParentPinDialog(
        state = pinDialogState,
        onDigitPress = viewModel::onPinDigitPressed,
        onBackspace = viewModel::onPinBackspace,
        onClear = viewModel::onPinClear,
        onDismiss = viewModel::dismissPinDialog
    )
}
