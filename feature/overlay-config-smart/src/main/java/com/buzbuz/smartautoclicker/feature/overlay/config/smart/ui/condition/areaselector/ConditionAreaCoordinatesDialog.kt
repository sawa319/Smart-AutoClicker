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
package com.buzbuz.smartautoclicker.feature.overlay.config.smart.ui.condition.areaselector

import android.graphics.Rect

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.dropUnlessResumed

import com.buzbuz.smartautoclicker.core.common.designsystem.components.buttons.ActionIconButton
import com.buzbuz.smartautoclicker.core.common.designsystem.components.buttons.IconButtonStyle
import com.buzbuz.smartautoclicker.core.common.designsystem.components.dialogs.DialogScaffold
import com.buzbuz.smartautoclicker.core.common.designsystem.components.fields.TextInputField
import com.buzbuz.smartautoclicker.core.common.designsystem.components.fields.digits
import com.buzbuz.smartautoclicker.core.common.designsystem.theme.KlickrTheme
import com.buzbuz.smartautoclicker.core.common.overlays.navigation.DialogDestination
import com.buzbuz.smartautoclicker.core.common.overlays.navigation.OverlayBackStack
import com.buzbuz.smartautoclicker.feature.overlay.config.smart.R

/**
 * Lets the user type the coordinates of the detection area, which is more precise than dragging its borders.
 *
 * The overlay windows are not restored after a process death, holding [onAreaConfirmed] in the destination is safe.
 *
 * @param currentArea the area selected when the dialog is opened, in screen positions.
 * @param onAreaConfirmed called with the typed area, before closing the dialog. The selector keeps it within the
 * screen and above its minimal size.
 */
internal class ConditionAreaCoordinatesDestination(
    val currentArea: Rect,
    val onAreaConfirmed: (Rect) -> Unit,
) : DialogDestination

@Composable
internal fun ConditionAreaCoordinatesScreen(
    backStack: OverlayBackStack,
    destination: ConditionAreaCoordinatesDestination,
) {
    val close: () -> Unit = { backStack.popUpTo(inclusive = true) { it === destination } }

    var left by rememberSaveable { mutableStateOf(destination.currentArea.left.toString()) }
    var top by rememberSaveable { mutableStateOf(destination.currentArea.top.toString()) }
    var right by rememberSaveable { mutableStateOf(destination.currentArea.right.toString()) }
    var bottom by rememberSaveable { mutableStateOf(destination.currentArea.bottom.toString()) }

    BackHandler(onBack = close)

    ConditionAreaCoordinatesDialog(
        left = left,
        top = top,
        right = right,
        bottom = bottom,
        onLeftChanged = { left = it },
        onTopChanged = { top = it },
        onRightChanged = { right = it },
        onBottomChanged = { bottom = it },
        onDismissClicked = dropUnlessResumed(block = close),
        onConfirmClicked = dropUnlessResumed {
            val current = destination.currentArea
            destination.onAreaConfirmed(
                Rect(
                    left.toIntOrNull() ?: current.left,
                    top.toIntOrNull() ?: current.top,
                    right.toIntOrNull() ?: current.right,
                    bottom.toIntOrNull() ?: current.bottom,
                )
            )
            close()
        },
    )
}

@Composable
internal fun ConditionAreaCoordinatesDialog(
    left: String,
    top: String,
    right: String,
    bottom: String,
    onLeftChanged: (String) -> Unit,
    onTopChanged: (String) -> Unit,
    onRightChanged: (String) -> Unit,
    onBottomChanged: (String) -> Unit,
    onDismissClicked: () -> Unit,
    onConfirmClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DialogScaffold(
        title = stringResource(R.string.dialog_title_area_coordinates),
        onDismissClick = onDismissClicked,
        modifier = modifier,
        actions = {
            ActionIconButton(
                icon = R.drawable.ds_ic_confirm,
                contentDescription = stringResource(R.string.content_desc_confirm),
                onClick = onConfirmClicked,
                style = IconButtonStyle.Filled,
            )
        },
    ) {
        Column(
            modifier = Modifier.padding(KlickrTheme.spacing.l),
            verticalArrangement = Arrangement.spacedBy(KlickrTheme.spacing.m),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(KlickrTheme.spacing.m)) {
                CoordinateField(value = left, label = "X1", onValueChange = onLeftChanged, modifier = Modifier.weight(1f))
                CoordinateField(value = top, label = "Y1", onValueChange = onTopChanged, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(KlickrTheme.spacing.m)) {
                CoordinateField(value = right, label = "X2", onValueChange = onRightChanged, modifier = Modifier.weight(1f))
                CoordinateField(value = bottom, label = "Y2", onValueChange = onBottomChanged, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CoordinateField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    TextInputField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        inputTransformation = InputTransformation.digits(),
    )
}
