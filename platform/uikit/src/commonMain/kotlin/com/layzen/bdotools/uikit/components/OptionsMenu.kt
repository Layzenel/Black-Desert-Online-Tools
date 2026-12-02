package com.layzen.bdotools.uikit.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MenuDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.runtime.LaunchedEffect
import com.layzen.bdotools.uikit.theme.AppTheme

/**
 * Всплывающий список вариантов под элементом, к которому он привязан (ставится в тот же `Box`).
 * Выбранный вариант подсвечен золотом. [icon] — необязательная иконка слева от названия, [trailing] — справа
 * (например, кнопка удаления варианта: её нажатие не выбирает вариант). Его центр стоит на оси стрелки [DropdownSelect],
 * если список шириной с поле.
 * Список не выше `optionsMenuMaxHeight`; длинный прокручивается, справа видна полоса прокрутки.
 * С [searchPlaceholder] сверху строка поиска: печатать можно сразу ([TypeToSearch]), видны только варианты,
 * в названии которых есть набранное (без учёта регистра).
 * С [query] набор тоже ловится сразу, но строку поиска показывает и варианты фильтрует сам вызывающий (поле поиска над
 * списком): набранное уходит в [onQueryChange].
 * С [onMove] пункты можно переставлять мышью за значок [DragHandle] слева (пока строка поиска пуста).
 * С [groupOf] варианты (уже упорядоченные по группам) разбиты на группы: перед первым вариантом группы стоит
 * [groupHeader] (первый вариант группы, раскрыта ли она) — содержимое строки-заголовка, например [ListGroupHeader] с классом
 * персонажа. Группы свёрнуты, пока их не раскроют кликом по заголовку; во время поиска раскрыты все. С [onMoveGroup]
 * группы целиком переставляются за ⠿ у заголовка (номера групп — в порядке списка). [hoverCard] — карточка варианта (`null` — нет)
 * справа от списка, вровень с его верхом: наведение на другой пункт меняет её содержимое, а не место.
 */
@Composable
fun <T> OptionsMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    icon: (@Composable (T) -> Unit)? = null,
    trailing: (@Composable (T) -> Unit)? = null,
    searchPlaceholder: String? = null,
    query: String? = null,
    onQueryChange: (String) -> Unit = {},
    onMove: ((from: Int, to: Int) -> Unit)? = null,
    groupOf: ((T) -> Any?)? = null,
    groupHeader: @Composable (first: T, open: Boolean) -> Unit = { _, _ -> },
    onMoveGroup: ((from: Int, to: Int) -> Unit)? = null,
    hoverCard: ((T) -> (@Composable () -> Unit)?)? = null,
) {
    val scroll = rememberScrollState()
    var ownQuery by remember(expanded) { mutableStateOf("") }
    val text = ownQuery.trim()
    val shown = if (text.isEmpty()) options else options.filter { label(it).contains(text, ignoreCase = true) }
    when {
        query != null -> TypeToSearch(expanded, query, onQueryChange, onEscape = onDismissRequest)
        searchPlaceholder != null -> TypeToSearch(expanded, ownQuery, { ownQuery = it }, onEscape = onDismissRequest)
    }
    // группы свёрнуты, пока их не раскрыли кликом по заголовку; при поиске видны все совпадения
    var openGroups by remember(expanded) { mutableStateOf(emptySet<Any?>()) }
    val searching = text.isNotEmpty() || !query.isNullOrBlank()
    // группы целиком тоже переставляются за ⠿ у заголовка (номера групп — по порядку в списке)
    val groups = if (groupOf == null) emptyList() else options.map(groupOf).distinct()
    val groupReorder = rememberReorderState { from, to -> onMoveGroup?.invoke(from, to) }
    val groupsMovable = onMoveGroup != null && !searching
    // пока тянут группу, все свёрнуты: в столбце остаются одни заголовки, и группа едет между ними
    val draggingGroup = groupReorder.dragged != null
    val isOpen = { group: Any? -> !draggingGroup && (searching || group in openGroups) }
    val visible = if (groupOf == null) shown else shown.filter { isOpen(groupOf(it)) }
    // номера перестановки — среди видимых пунктов, наружу — в общем списке [options]
    val reorder = rememberReorderState { from, to -> onMove?.invoke(options.indexOf(visible[from]), options.indexOf(visible[to])) }
    val movable = onMove != null && text.isEmpty()
    val dimens = AppTheme.dimens
    // номер в [options] пункта, над которым курсор был последним: карточка стоит на месте и меняет содержимое
    var hoveredIndex by remember(expanded) { mutableStateOf(-1) }
    // Конец пункта — так, чтобы середина элемента справа совпала с серединой стрелки поля
    val trailingPadding = PaddingValues(
        start = MenuDefaults.DropdownMenuItemContentPadding.calculateStartPadding(LayoutDirection.Ltr),
        end = dimens.spaceM + dimens.dropdownArrowWidth / 2 - dimens.menuTrailingWidth / 2,
    )
    MenuPopup(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier.heightIn(max = AppTheme.dimens.optionsMenuMaxHeight).verticalScrollbar(scroll),
        scrollState = scroll,
    ) {
        options.getOrNull(hoveredIndex)?.let { hoverCard?.invoke(it) }?.let { card -> MenuHoverCard(card, scroll.value) }
        if (query == null && searchPlaceholder != null) {
            MenuSearchLine(ownQuery, searchPlaceholder, Modifier.fillMaxWidth(), onClear = { ownQuery = "" })
        }
        shown.forEachIndexed { shownIndex, option ->
            val group = groupOf?.invoke(option)
            if (groupOf != null && (shownIndex == 0 || groupOf(shown[shownIndex - 1]) != group)) {
                val groupIndex = groups.indexOf(group)
                // заголовок группы — такой же пункт списка: вся строка нажимается и подсвечивается
                MenuOption(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimens.spaceS)) {
                            if (groupsMovable) DragHandle(groupReorder, groupIndex)
                            groupHeader(option, isOpen(group))
                        }
                    },
                    modifier = if (groupsMovable) Modifier.reorderItem(groupReorder, groupIndex) else Modifier,
                    onClick = { openGroups = if (group in openGroups) openGroups - group else openGroups + group },
                )
            }
            val index = visible.indexOf(option)
            if (index < 0) return@forEachIndexed
            // без иконки ⠿ стоит прямо перед названием: в слоте иконки он отстоял бы от него далеко; пункты группы — с отступом
            val handleInText = movable && icon == null
            val interaction = remember { MutableInteractionSource() }
            if (hoverCard != null) {
                val rowHovered by interaction.collectIsHoveredAsState()
                LaunchedEffect(rowHovered) { if (rowHovered) hoveredIndex = options.indexOf(option) }
            }
            MenuOption(
                text = {
                    Row(
                        if (groupOf != null) Modifier.padding(start = dimens.spaceL) else Modifier,
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimens.spaceS),
                    ) {
                        if (handleInText) DragHandle(reorder, index)
                        MenuOptionText(label(option), highlighted = option == selected)
                    }
                },
                modifier = if (movable) Modifier.reorderItem(reorder, index) else Modifier,
                leadingIcon = when {
                    handleInText -> null
                    movable -> { { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(dimens.spaceS)) { DragHandle(reorder, index); icon?.invoke(option) } } }
                    else -> icon?.let { { it(option) } }
                },
                trailingIcon = trailing?.let {
                    { Box(Modifier.width(dimens.menuTrailingWidth), contentAlignment = Alignment.Center) { it(option) } }
                },
                contentPadding = if (trailing == null) MenuDefaults.DropdownMenuItemContentPadding else trailingPadding,
                onClick = {
                    onDismissRequest()
                    onSelect(option)
                },
                interactionSource = interaction,
            )
        }
    }
}
