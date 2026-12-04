package com.layzen.bdotools.feature.portraitconstructor.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import com.layzen.bdotools.composable.portrait.drawable
import com.layzen.bdotools.core.game.canDetectGameProcess
import com.layzen.bdotools.feature.portraitconstructor.presentation.event.PortraitsEvent
import com.layzen.bdotools.feature.portraitconstructor.presentation.state.PortraitsState
import com.layzen.bdotools.feature.portraitconstructor.presentation.state.ReorderState
import com.layzen.bdotools.feature.portraitconstructor.presentation.state.ReorderMode
import com.layzen.bdotools.feature.portraitconstructor.presentation.state.ReplaceTarget
import com.layzen.bdotools.feature.portraitconstructor.resources.Res
import com.layzen.bdotools.feature.portraitconstructor.resources.menu_backups
import com.layzen.bdotools.feature.portraitconstructor.resources.menu_order_background
import com.layzen.bdotools.feature.portraitconstructor.resources.menu_order_characters
import com.layzen.bdotools.feature.portraitconstructor.resources.menu_favorites
import com.layzen.bdotools.feature.portraitconstructor.resources.menu_notes
import com.layzen.bdotools.feature.portraitconstructor.resources.menu_reorder
import com.layzen.bdotools.feature.portraitconstructor.resources.menu_upload
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_favorites_button
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_favorites_hint
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_notes_button
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_notes_hint
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_reorder_button
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_reorder_background
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_reorder_background_tooltip
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_reorder_characters
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_reorder_characters_tooltip
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_reorder_game_running
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_game_status_unknown
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_reorder_cancel
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_reorder_cancel_hint
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_reorder_hotkey
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_restore_button
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_restore_hint
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_upload
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_upload_hint
import com.layzen.bdotools.uikit.components.HoverTooltip
import com.layzen.bdotools.uikit.components.ActionMenuItem
import com.layzen.bdotools.uikit.components.HoverMenuBox
import com.layzen.bdotools.uikit.components.WarningText
import com.layzen.bdotools.uikit.components.ActionButton
import com.layzen.bdotools.uikit.components.ActionButtonState
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Строка действий под сеткой портретов, главное «Загрузить» — последним справа. Папка и «Обновить» —
 * значками у заголовка ([PortraitsFolderTools]): так пяти подписям хватает места без многоточия.
 * Пока портреты грузятся, действия неактивны. В режиме изменения порядка его пункт подсвечен и выключает режим.
 * Подписи короткие, поэтому у каждого действия при наведении — подсказка, что оно делает.
 */
@Composable
internal fun PortraitsActions(state: PortraitsState, onEvent: (PortraitsEvent) -> Unit) {
    val idle = state.loading == null
    val hasPortraits = idle && state.portraits.isNotEmpty()
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceXs)) {
        ReorderAction(state, idle, onEvent)
        HintedAction(
            hint = stringResource(Res.string.portraits_restore_hint),
            text = stringResource(Res.string.portraits_restore_button),
            icon = painterResource(Res.drawable.menu_backups),
            enabled = idle && state.backups.isNotEmpty(),
            onClick = { onEvent(PortraitsEvent.OpenRestore(ReplaceTarget.All)) },
        )
        HintedAction(
            hint = stringResource(Res.string.portraits_favorites_hint),
            text = stringResource(Res.string.portraits_favorites_button),
            icon = painterResource(Res.drawable.menu_favorites),
            enabled = hasPortraits,
            onClick = { onEvent(PortraitsEvent.OpenFavorites) },
        )
        HintedAction(
            hint = stringResource(Res.string.portraits_notes_hint),
            text = stringResource(Res.string.portraits_notes_button),
            icon = painterResource(Res.drawable.menu_notes),
            enabled = hasPortraits && state.accountId != null,
            onClick = { onEvent(PortraitsEvent.OpenNotesSync) },
        )
        HintedAction(
            hint = stringResource(Res.string.portraits_upload_hint),
            text = stringResource(Res.string.portraits_upload),
            icon = painterResource(Res.drawable.menu_upload),
            enabled = hasPortraits,
            onClick = { onEvent(PortraitsEvent.OpenSource(ReplaceTarget.All)) },
        )
    }
}

/**
 * «Порядок»: по наведению — меню «Поменять персонажей» (только при закрытой игре и известном аккаунте) и «Поменять фон»,
 * клик без выбора — «Поменять фон», как раньше. В режиме изменения порядка кнопка его выключает, меню нет.
 */
@Composable
private fun RowScope.ReorderAction(state: PortraitsState, idle: Boolean, onEvent: (PortraitsEvent) -> Unit) {
    val reordering = state.reorder != null
    val enabled = reordering || idle && state.portraits.size >= ReorderState.SWAP_SIZE
    val reorderWarning = when {
        state.gameRunning == true -> Res.string.portraits_reorder_game_running
        canDetectGameProcess && state.gameRunning == null -> Res.string.portraits_game_status_unknown
        else -> null
    }
    val button = @Composable {
        ActionButton(
            ActionButtonState.Toggle(
                stringResource(if (reordering) Res.string.portraits_reorder_cancel else Res.string.portraits_reorder_button),
                reordering,
                painterResource(Res.drawable.menu_reorder),
                if (reordering) stringResource(Res.string.portraits_reorder_hotkey) else null,
                enabled,
                { onEvent(if (reordering) PortraitsEvent.CancelReorder else PortraitsEvent.StartReorder(ReorderMode.Background)) },
            ),
            Modifier.fillMaxWidth(),
        )
    }
    Box(Modifier.weight(1f)) {
        if (reordering) {
            HoverTooltip(stringResource(Res.string.portraits_reorder_cancel_hint), content = button)
            return@Box
        }
        HoverMenuBox(
            items = {
                // что делает пункт — подсказкой справа; пока игра запущена, у «Порядка персонажей» вместо неё красная причина
                HoverTooltip(tooltip = { MenuHint(Res.string.portraits_reorder_characters_tooltip, reorderWarning) }, beside = true) {
                    ActionMenuItem(
                        stringResource(Res.string.portraits_reorder_characters),
                        { onEvent(PortraitsEvent.StartReorder(ReorderMode.Characters)) },
                        enabled = state.canReorderCharacters,
                        icon = painterResource(Res.drawable.menu_order_characters),
                    )
                }
                HoverTooltip(tooltip = { MenuHint(Res.string.portraits_reorder_background_tooltip) }, beside = true) {
                    ActionMenuItem(
                        stringResource(Res.string.portraits_reorder_background),
                        { onEvent(PortraitsEvent.StartReorder(ReorderMode.Background)) },
                        icon = painterResource(Res.drawable.menu_order_background),
                    )
                }
            },
            enabled = enabled,
            content = button,
        )
    }
}

/** Текст подсказки пункта меню «Порядок»: что он делает или, если [warning], красная причина, почему он недоступен. */
@Composable
private fun MenuHint(hint: StringResource, warning: StringResource? = null) {
    val width = Modifier.widthIn(max = AppTheme.dimens.tooltipMaxWidth)
    if (warning != null) {
        WarningText(stringResource(warning), width)
    } else {
        Text(stringResource(hint), width, style = AppTheme.typography.caption, color = AppTheme.colors.textPrimary)
    }
}

/** Пункт строки действий равной ширины с подсказкой [hint] при наведении. */
@Composable
private fun RowScope.HintedAction(
    hint: String,
    text: String,
    icon: Painter,
    enabled: Boolean,
    onClick: () -> Unit,
    hotkey: String? = null,
    selected: Boolean = false,
) {
    // TooltipBox не передаёт weight в Row, поэтому вес — у обёртки, а подсказка внутри неё
    Box(Modifier.weight(1f)) {
        HoverTooltip(hint) {
            ActionButton(ActionButtonState.Toggle(text, selected, icon, hotkey, enabled, onClick), Modifier.fillMaxWidth())
        }
    }
}
