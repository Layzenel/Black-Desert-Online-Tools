package com.layzen.bdotools.feature.uieditor.presentation.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import com.layzen.bdotools.feature.uieditor.domain.layout.SlotGroup
import com.layzen.bdotools.feature.uieditor.domain.layout.SlotId
import com.layzen.bdotools.feature.uieditor.domain.layout.SlotPosition
import com.layzen.bdotools.feature.uieditor.domain.screen.ScreenSpace
import com.layzen.bdotools.feature.uieditor.domain.screen.position
import com.layzen.bdotools.feature.uieditor.presentation.event.SlotsEvent
import com.layzen.bdotools.feature.uieditor.presentation.ui.SlotsDimens
import com.layzen.bdotools.feature.uieditor.presentation.ui.slotTitle
import com.layzen.bdotools.uikit.components.HoverTooltip
import com.layzen.bdotools.uikit.theme.AppTheme
import kotlin.math.roundToInt

/**
 * Рамка элемента на холсте в настоящем размере, как в режиме правки интерфейса игры: глазик сверху, номер в центре.
 * Клик выбирает элемент, Ctrl+клик добавляет к выбору, перетаскивание двигает все выбранные.
 * Скрытый в игре элемент нарисован приглушённым. [anchor] — опора выравнивания, пока открыто меню: золотая рамка.
 * [skillIcon] — иконка навыка в слоте перезарядки: во всю рамку, номер слота — поверх неё ([SkillSlotContent]).
 * [skillDraggable] — Shift+ЛКМ тащит навык в другой слот, а не сам слот; [pickSkillOnDoubleClick] — двойной клик
 * открывает выбор навыка. [skillTooltip] — подсказка навыка при наведении на слот. [skillFrameAlpha] — непрозрачность
 * рамки и фона невыбранного слота с навыком: 0 — видны только иконка и номер.
 */
@Composable
internal fun SlotFrame(
    id: SlotId,
    position: SlotPosition,
    screen: ScreenSpace,
    scale: Float,
    selected: Boolean,
    anchor: Boolean,
    visible: Boolean,
    onEvent: (SlotsEvent) -> Unit,
    onPress: () -> Unit,
    skillIcon: ImageBitmap? = null,
    skillDraggable: Boolean = false,
    pickSkillOnDoubleClick: Boolean = false,
    skillTooltip: (@Composable () -> Unit)? = null,
    skillFrameAlpha: Float = 1f,
) {
    // Рамку слота с навыком можно приглушить, чтобы видеть иконки как в игре; выбранный слот виден всегда
    val frameAlpha = if (skillIcon != null && !selected && !anchor) skillFrameAlpha else 1f
    val border = when {
        anchor -> AppTheme.colors.accentGold
        selected -> AppTheme.colors.textPrimary
        else -> id.group.frameColor().let { it.copy(alpha = it.alpha * frameAlpha) }
    }
    // За краем экрана — красная заливка; рамка остаётся цветом группы, чтобы было видно, что это за элемент
    val fits = screen.fits(id, position)
    val fill = if (fits) AppTheme.colors.backgroundDeep else AppTheme.colors.danger
    val fillAlpha = SlotsDimens.SLOT_FILL_ALPHA * if (fits) frameAlpha else 1f
    val density = LocalDensity.current
    val iconWidth = with(density) { (id.width * scale).toDp() }
    // У больших окон глазик в игре такой же, как у слота, а не во всю ширину
    val eyeSize = with(density) { (minOf(id.width, id.height, SlotGroup.Cooldown.width) * scale).toDp() } * SlotsDimens.EYE_SHARE
    // у слота хотбара рамка начинается над ним — с полосы всплывающей настройки; номер, иконка и глаз — в самом слоте
    val popup = with(density) { (id.popupHeight * scale).toDp() }
    Box(
        Modifier
            .offset {
                IntOffset(
                    (screen.iconLeft(id, position) * scale).roundToInt(),
                    ((screen.iconTop(id, position) - id.popupHeight) * scale).roundToInt(),
                )
            }
            .size(iconWidth, with(density) { ((id.height + id.popupHeight) * scale).toDp() }),
    ) {
        // Подсказка есть у каждой рамки и только выключается: иначе при её появлении рамка пересоздаётся и рвёт жест
        HoverTooltip(
            tooltip = { skillTooltip?.invoke() },
            modifier = Modifier.fillMaxSize(),
            enabled = skillTooltip != null,
            framed = true,
            padded = false,
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .alpha(if (visible) 1f else SlotsDimens.HIDDEN_ALPHA)
                    .background(fill.copy(alpha = fillAlpha))
                    // плашка всплывающей настройки слота хотбара — залитая полоса сверху внутри рамки, как вкладки у чата
                    .drawBehind {
                        val stripHeight = popup.toPx()
                        if (stripHeight > 0f) {
                            drawRect(border.copy(alpha = border.alpha * SlotsDimens.SLOT_FILL_ALPHA), size = Size(size.width, stripHeight))
                            drawLine(border, Offset(0f, stripHeight), Offset(size.width, stripHeight), SlotsDimens.slotBorder.toPx())
                        }
                    }
                    .border(if (selected) SlotsDimens.selectedSlotBorder else SlotsDimens.slotBorder, border)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .elementGestures(
                        key = id,
                        scale = scale,
                        onEvent = onEvent,
                        onPress = onPress,
                        select = { SlotsEvent.Select(id, it) },
                        dragStart = { SlotsEvent.DragStart(id, it) },
                        skillDragStart = if (skillDraggable) ({ SlotsEvent.SkillDragStart(id) }) else null,
                        doubleClick = if (pickSkillOnDoubleClick) ({ SlotsEvent.OpenSkillPicker(id) }) else null,
                    )
                    .padding(top = popup),
                contentAlignment = Alignment.Center,
            ) {
                val label = when (id.group) {
                    SlotGroup.ClassResource -> null
                    SlotGroup.Interface -> slotTitle(id)
                    else -> id.number.toString()
                }
                val labelFits = label != null && iconWidth >= SlotsDimens.labelMinIconWidth
                if (skillIcon != null) {
                    SkillSlotContent(skillIcon, label.takeIf { labelFits }, AppTheme.typography.caption)
                } else if (label != null && labelFits) {
                    Text(
                        label,
                        style = AppTheme.typography.caption,
                        color = AppTheme.colors.textPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Clip,
                    )
                }
            }
        }
        // Глаз внутри рамки сверху по центру, как в режиме правки интерфейса игры; видимость выносливости меняет сама игра
        if (id.hasVisibilityToggle) {
            EyeToggle(
                visible = visible,
                eyeSize = eyeSize,
                onToggle = { onEvent(SlotsEvent.ToggleVisibility(id)) },
                modifier = Modifier.align(Alignment.TopCenter).padding(top = popup + eyeSize * SlotsDimens.EYE_TOP_SHARE),
            )
        }
    }
}
