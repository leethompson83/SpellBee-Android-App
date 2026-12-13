package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.ui.PinDialogPurpose
import com.example.ui.PinDialogState
import com.example.ui.PinStep
import com.example.ui.SpellBeeViewModel
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.PlumDark
import com.example.ui.theme.PlumParent

@Composable
fun ParentPinDialog(
    state: PinDialogState,
    onDigitPress: (Char) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!state.isVisible) return

    val titleRes = when {
        state.purpose == PinDialogPurpose.CREATE_INITIAL && state.step == PinStep.ENTER_NEW ->
            R.string.pin_create_title
        state.step == PinStep.CONFIRM_NEW ->
            R.string.pin_confirm_title
        state.purpose == PinDialogPurpose.CHANGE_PIN && state.step == PinStep.ENTER_NEW ->
            R.string.pin_create_title
        else ->
            R.string.pin_enter_title
    }

    val subtitleRes = when {
        state.purpose == PinDialogPurpose.CREATE_INITIAL && state.step == PinStep.ENTER_NEW ->
            R.string.pin_create_subtitle
        state.step == PinStep.CONFIRM_NEW ->
            R.string.pin_confirm_subtitle
        state.purpose == PinDialogPurpose.CHANGE_PIN && state.step == PinStep.ENTER_NEW ->
            R.string.pin_create_subtitle
        else ->
            R.string.pin_enter_subtitle
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("parent_pin_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(PlumContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = PlumParent,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Text(
                    text = stringResource(titleRes),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = stringResource(subtitleRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // 4 PIN Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    repeat(SpellBeeViewModel.PIN_LENGTH) { idx ->
                        val filled = idx < state.enteredDigits.length
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(
                                    if (filled) PlumParent else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                    }
                }

                if (state.errorMessageRes != null) {
                    Text(
                        text = stringResource(state.errorMessageRes),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("pin_error_message")
                    )
                } else {
                    Spacer(Modifier.height(4.dp))
                }

                // Tactile Numeric Keypad
                val rows = listOf(
                    listOf('1', '2', '3'),
                    listOf('4', '5', '6'),
                    listOf('7', '8', '9')
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    rows.forEach { rowDigits ->
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            rowDigits.forEach { digit ->
                                PinDigitKey(
                                    digit = digit,
                                    onClick = { onDigitPress(digit) }
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        PinActionKey(
                            onClick = onClear,
                            testTag = "pin_key_clear"
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = stringResource(R.string.pin_clear_cd),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        PinDigitKey(
                            digit = '0',
                            onClick = { onDigitPress('0') }
                        )

                        PinActionKey(
                            onClick = onBackspace,
                            testTag = "pin_key_backspace"
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = stringResource(R.string.pin_backspace_cd),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("pin_cancel_button")
                ) {
                    Text(
                        text = stringResource(R.string.pin_cancel),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun PinDigitKey(
    digit: Char,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = PlumContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, PlumParent.copy(alpha = 0.18f)),
        modifier = Modifier
            .size(62.dp)
            .testTag("pin_key_$digit")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = digit.toString(),
                style = MaterialTheme.typography.headlineSmall,
                color = PlumDark
            )
        }
    }
}

@Composable
private fun PinActionKey(
    onClick: () -> Unit,
    testTag: String,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Transparent,
        modifier = Modifier
            .size(62.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}
