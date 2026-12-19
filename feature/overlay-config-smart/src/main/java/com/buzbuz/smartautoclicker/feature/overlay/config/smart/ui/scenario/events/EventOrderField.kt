/*
 * Copyright (C) 2026 Kevin Buzeau
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.buzbuz.smartautoclicker.feature.overlay.config.smart.ui.scenario.events

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import com.buzbuz.smartautoclicker.core.common.designsystem.components.fields.digits
import com.buzbuz.smartautoclicker.core.common.designsystem.theme.KlickrTheme


/**
 * Small field displaying the position of an event in its group (starting at 1), and allowing to type another one to
 * move the event there, which is faster than dragging it through a long list.
 *
 * The new position is applied when the keyboard action is validated, which makes the field lose the focus. It is
 * coerced into the list bounds, and an empty or unchanged value does nothing.
 *
 * @param position the current position of the event in its group, starting at 1.
 * @param count the number of events in the group.
 * @param onPositionChanged called with the requested position, between 1 and [count].
 */
@Composable
internal fun EventOrderField(
    position: Int,
    count: Int,
    onPositionChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberTextFieldState(position.toString())
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val focusManager = LocalFocusManager.current

    val currentPosition by rememberUpdatedState(position)
    val currentCount by rememberUpdatedState(count)
    val currentOnPositionChanged by rememberUpdatedState(onPositionChanged)

    fun commit() {
        val requested = state.text.toString().toIntOrNull()?.coerceIn(1, currentCount)
        if (requested != null && requested != currentPosition) currentOnPositionChanged(requested)
        else state.setTextAndPlaceCursorAtEnd(currentPosition.toString())
    }

    val wasFocused = remember { booleanArrayOf(false) }

    // One effect for both cases, so the typed value is applied before the field is synchronized with the position
    LaunchedEffect(position, isFocused) {
        if (wasFocused[0] && !isFocused) {
            // Focus just lost: apply what was typed. The field is synchronized once the new position is known.
            wasFocused[0] = false
            commit()
            return@LaunchedEffect
        }

        wasFocused[0] = isFocused
        // Follow the position while it is not being edited: it changes when another event is moved or dragged
        if (!isFocused && state.text.toString() != position.toString()) {
            state.setTextAndPlaceCursorAtEnd(position.toString())
        }
    }

    Box(
        modifier = modifier
            .width(56.dp)
            .padding(horizontal = KlickrTheme.spacing.xs)
            .border(
                width = 1.dp,
                color = if (isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(8.dp),
            )
            .padding(horizontal = KlickrTheme.spacing.s, vertical = KlickrTheme.spacing.s),
        contentAlignment = Alignment.Center,
    ) {
        BasicTextField(
            state = state,
            textStyle = LocalTextStyle.current.merge(
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            inputTransformation = InputTransformation.digits(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            // The position is applied once, when the focus is lost
            onKeyboardAction = { focusManager.clearFocus() },
            lineLimits = TextFieldLineLimits.SingleLine,
            interactionSource = interactionSource,
        )
    }
}
