package com.layzen.bdotools.uikit.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.layzen.bdotools.uikit.resources.Res
import com.layzen.bdotools.uikit.resources.field_done
import com.layzen.bdotools.uikit.resources.field_edit
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.painterResource

/**
 * Выпадающий список: тёмное поле со значением по центру и треугольником справа. Повторный клик по полю закрывает список.
 * [fieldText] — постоянная подпись поля вместо выбранного значения (список действий вроде «Готовые пресеты»);
 * [selected] тогда может быть `null` — в списке ничего не подсвечено. [trailing] — элемент справа от варианта в списке,
 * как у [OptionsMenu]. [icon] — картинка слева от названия варианта: в списке и в поле у выбранного (портрет персонажа).
 * [minHeight] — наименьшая высота поля: так соседние списки делают одной высоты, даже если в одном из них портрет.
 * [searchPlaceholder] — строка поиска наверху списка, как у [OptionsMenu]. [query] и [onQueryChange] — набор с клавиатуры,
 * пока список открыт, уходит в своё поле поиска над списком ([OptionsMenu]). [onMove] — пункты переставляются мышью.
 * [groupOf], [groupHeader] и [onMoveGroup] — сворачиваемые и перетаскиваемые группы, как у [OptionsMenu].
 * С [onEditTextCommit] в поле — название открытого варианта [editText] (пустое — подсказка [editPlaceholder]) и слева
 * карандаш ([editTooltip]): он делает название полем ввода с курсором и сменяется галкой ([editDoneTooltip]), галка или
 * Enter отдают набранное в [onEditTextCommit]. Пока название правят, список открывает только треугольник; в остальное
 * время всё поле — как треугольник.
 */
@Composable
fun <T> DropdownSelect(
    selected: T?,
    options: List<T>,
    onSelect: (T) -> Unit,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    fieldText: String? = null,
    trailing: (@Composable (T) -> Unit)? = null,
    icon: (@Composable (T) -> Unit)? = null,
    minHeight: Dp = AppTheme.dimens.inputHeight,
    searchPlaceholder: String? = null,
    query: String? = null,
    onQueryChange: (String) -> Unit = {},
    onMove: ((from: Int, to: Int) -> Unit)? = null,
    groupOf: ((T) -> Any?)? = null,
    groupHeader: @Composable (first: T, open: Boolean) -> Unit = { _, _ -> },
    onMoveGroup: ((from: Int, to: Int) -> Unit)? = null,
    editText: String = "",
    onEditTextCommit: ((String) -> Unit)? = null,
    editPlaceholder: String = "",
    editTooltip: String = "",
    editDoneTooltip: String = "",
    hoverCard: ((T) -> (@Composable () -> Unit)?)? = null,
) {
    val colors = AppTheme.colors
    val dimens = AppTheme.dimens
    var expanded by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val anchorHovered by interaction.collectIsHoveredAsState()
    var anchorWidth by remember { mutableStateOf(Dp.Unspecified) }
    val density = LocalDensity.current
    var editing by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    // открыли другой вариант или название применилось — правка закончена
    LaunchedEffect(editText) { editing = false }
    val commit = { onEditTextCommit?.invoke(draft.trim()); editing = false }
    Box(modifier) {
        val card = selected?.let { hoverCard?.invoke(it) }
        HoverTooltip(
            tooltip = { card?.invoke() },
            enabled = card != null && !expanded,
            modifier = Modifier.fillMaxWidth(),
            beside = true,
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .onSizeChanged { anchorWidth = with(density) { it.width.toDp() } }
                    .heightIn(min = minHeight)
                    .then(if (editing) Modifier else Modifier.pointerHoverIcon(PointerIcon.Hand).clickable(interaction, null, role = Role.DropdownList) { expanded = !expanded })
                    .background(colors.backgroundItem)
                    .border(dimens.borderWidth, colors.border)
                    .padding(horizontal = dimens.spaceM),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (fieldText == null && selected != null && icon != null) {
                    icon(selected)
                    Spacer(Modifier.width(dimens.spaceS))
                }
                if (onEditTextCommit != null) {
                    IconAction(
                        painterResource(if (editing) Res.drawable.field_done else Res.drawable.field_edit),
                        if (editing) editDoneTooltip else editTooltip,
                        onClick = { if (editing) commit() else { draft = editText; editing = true } },
                        highlighted = editing,
                    )
                    Spacer(Modifier.width(dimens.spaceS))
                }
                if (editing) {
                    FieldTextInput(draft, { draft = it }, editPlaceholder, commit, Modifier.weight(1f))
                } else {
                    val name = if (onEditTextCommit != null) editText.ifEmpty { null } else fieldText ?: selected?.let { label(it) }.orEmpty()
                    Text(
                        name ?: editPlaceholder,
                        style = AppTheme.typography.bodyBold,
                        color = if (name == null) colors.textMuted else colors.textPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
                // Стандартный шрифт web-сборки не содержит символов вроде ▼, поэтому стрелка рисуется; в поле ввода список
                // открывает только она
                val arrowClick = if (editing) {
                    Modifier.pointerHoverIcon(PointerIcon.Hand).clickable(interaction, null, role = Role.DropdownList) { expanded = !expanded }
                        .padding(start = dimens.spaceS, top = dimens.spaceS, bottom = dimens.spaceS)
                } else {
                    Modifier
                }
                Canvas(arrowClick.then(Modifier.size(width = dimens.dropdownArrowWidth, height = dimens.dropdownArrowHeight))) {
                    drawPath(
                        Path().apply {
                            moveTo(0f, 0f)
                            lineTo(size.width, 0f)
                            lineTo(size.width / 2, size.height)
                            close()
                        },
                        colors.textBeige,
                    )
                }
            }
        }
        OptionsMenu(
            expanded = expanded,
            // Клик по самому полю закрывает список через clickable, а не через «клик мимо»: иначе список закрылся бы
            // и тут же открылся снова
            onDismissRequest = { if (!anchorHovered) expanded = false },
            options = options,
            selected = selected,
            onSelect = onSelect,
            label = label,
            icon = icon,
            trailing = trailing,
            searchPlaceholder = searchPlaceholder,
            query = query,
            onQueryChange = onQueryChange,
            onMove = onMove,
            groupOf = groupOf,
            groupHeader = groupHeader,
            onMoveGroup = onMoveGroup,
            hoverCard = hoverCard,
            modifier = if (anchorWidth != Dp.Unspecified) Modifier.width(anchorWidth) else Modifier,
        )
    }
}

/**
 * Ввод текста в поле [DropdownSelect]: по центру, как значение списка; пустое — приглушённая подсказка [placeholder].
 * Появляется с курсором в конце текста, Enter — [onDone].
 */
@Composable
private fun FieldTextInput(text: String, onTextChange: (String) -> Unit, placeholder: String, onDone: () -> Unit, modifier: Modifier) {
    val colors = AppTheme.colors
    val focus = remember { FocusRequester() }
    var value by remember { mutableStateOf(TextFieldValue(text, TextRange(text.length))) }
    LaunchedEffect(Unit) { focus.requestFocus() }
    BasicTextField(
        value = value,
        onValueChange = { value = it; onTextChange(it.text) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        textStyle = AppTheme.typography.bodyBold.copy(color = colors.textPrimary, textAlign = TextAlign.Center),
        cursorBrush = SolidColor(colors.accentGold),
        modifier = modifier.focusRequester(focus),
        decorationBox = { inner ->
            Box(contentAlignment = Alignment.Center) {
                if (value.text.isEmpty()) Text(placeholder, style = AppTheme.typography.bodyBold, color = colors.textMuted, maxLines = 1)
                inner()
            }
        },
    )
}
