package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WordDraft
import com.example.ui.EditorState
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.PlumDark
import com.example.ui.theme.PlumParent

@Composable
fun ParentListEditorScreen(
    state: EditorState,
    onTitleChanged: (String) -> Unit,
    onBulkInputChanged: (String) -> Unit,
    onParseBulkWords: () -> Unit,
    onAddBlankWord: () -> Unit,
    onWordTextChanged: (String, String) -> Unit,
    onWordSentenceChanged: (String, String) -> Unit,
    onRemoveWord: (String) -> Unit,
    onPreviewVoice: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    BackHandler { onCancel() }

    val isEditing = state.editingListId != null

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header with Back & Save
                item(key = "editor_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onCancel,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(PlumContainer)
                                    .testTag("editor_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.parent_cancel),
                                    tint = PlumDark
                                )
                            }
                            Text(
                                text = stringResource(
                                    if (isEditing) R.string.editor_edit_title else R.string.editor_new_title
                                ),
                                style = MaterialTheme.typography.headlineSmall,
                                color = PlumDark
                            )
                        }

                        Button(
                            onClick = onSave,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MintSuccess,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("editor_save_button")
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(text = stringResource(R.string.editor_save))
                        }
                    }
                }

                // Weekly List Title
                item(key = "list_title_input") {
                    OutlinedTextField(
                        value = state.title,
                        onValueChange = onTitleChanged,
                        label = { Text(stringResource(R.string.editor_list_name_label)) },
                        placeholder = { Text(stringResource(R.string.editor_list_name_placeholder)) },
                        isError = state.titleError,
                        supportingText = if (state.titleError) {
                            { Text(stringResource(R.string.editor_error_empty_title)) }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_title_input")
                    )
                }

                // Quick Bulk Input Card (Comma or Line Separated)
                item(key = "bulk_input_card") {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.5.dp, PlumParent.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.editor_bulk_section_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = PlumDark
                            )
                            Text(
                                text = stringResource(R.string.editor_bulk_helper),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = state.bulkInput,
                                onValueChange = onBulkInputChanged,
                                placeholder = { Text(stringResource(R.string.editor_bulk_placeholder)) },
                                minLines = 3,
                                maxLines = 6,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("editor_bulk_input")
                            )
                            FilledTonalButton(
                                onClick = onParseBulkWords,
                                enabled = state.bulkInput.isNotBlank(),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = PlumContainer,
                                    contentColor = PlumDark
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("editor_parse_words_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.editor_parse_add_button))
                            }
                        }
                    }
                }

                // Words Section Header
                item(key = "words_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.editor_words_section_title, state.words.size),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            OutlinedButton(
                                onClick = onAddBlankWord,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("editor_add_single_word_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.editor_add_single_word),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        if (state.wordsError) {
                            Text(
                                text = stringResource(R.string.editor_error_no_words),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.testTag("editor_words_error")
                            )
                        }
                    }
                }

                // Editable Word + Optional Example Sentence Cards
                itemsIndexed(
                    items = state.words,
                    key = { _, item -> item.localId }
                ) { index, draft ->
                    WordDraftCard(
                        index = index + 1,
                        draft = draft,
                        onWordChanged = { onWordTextChanged(draft.localId, it) },
                        onSentenceChanged = { onWordSentenceChanged(draft.localId, it) },
                        onPreviewVoice = { onPreviewVoice(draft.word) },
                        onRemove = { onRemoveWord(draft.localId) }
                    )
                }

                item(key = "bottom_save") {
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onSave,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MintSuccess,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("editor_bottom_save_button")
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.editor_save),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun WordDraftCard(
    index: Int,
    draft: WordDraft,
    onWordChanged: (String) -> Unit,
    onSentenceChanged: (String) -> Unit,
    onPreviewVoice: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("word_draft_card_$index")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(PlumContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = index.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = PlumDark
                    )
                }

                OutlinedTextField(
                    value = draft.word,
                    onValueChange = onWordChanged,
                    label = { Text(stringResource(R.string.editor_word_label)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = onPreviewVoice,
                    enabled = draft.word.isNotBlank(),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.editor_test_voice_cd),
                        tint = PlumParent
                    )
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.editor_remove_word_cd),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            OutlinedTextField(
                value = draft.exampleSentence,
                onValueChange = onSentenceChanged,
                label = { Text(stringResource(R.string.editor_sentence_label)) },
                placeholder = { Text(stringResource(R.string.editor_sentence_placeholder)) },
                maxLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
