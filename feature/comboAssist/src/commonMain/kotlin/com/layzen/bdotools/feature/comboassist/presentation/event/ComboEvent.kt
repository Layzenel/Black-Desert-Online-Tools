package com.layzen.bdotools.feature.comboassist.presentation.event

import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingArea
import com.layzen.bdotools.feature.comboassist.domain.history.TrackingMode
import com.layzen.bdotools.core.game.CharacterClass
import com.layzen.bdotools.feature.comboassist.domain.skill.ComboStance
import com.layzen.bdotools.feature.comboassist.domain.combo.CellAt
import com.layzen.bdotools.feature.comboassist.domain.combo.DropSide
import com.layzen.bdotools.feature.comboassist.domain.combo.OverlayStyle
import com.layzen.bdotools.feature.comboassist.presentation.state.ComboMode

/** Действия игрока на экране комбо. */
sealed interface ComboEvent {
    data class SetTrackingMode(val mode: TrackingMode) : ComboEvent
    data object SelectHistoryArea : ComboEvent
    data class ConfirmHistoryArea(val area: HistoryTrackingArea) : ComboEvent
    data object CancelHistoryArea : ComboEvent
    data object ResetHistoryArea : ComboEvent
    data object ToggleKeyTracked : ComboEvent

    data class SelectCombo(val id: String) : ComboEvent
    data object NewCombo : ComboEvent
    data class Rename(val name: String) : ComboEvent
    data class SelectClass(val characterClass: CharacterClass) : ComboEvent
    data class SelectStance(val stance: ComboStance?) : ComboEvent
    data class Query(val text: String) : ComboEvent
    data object Save : ComboEvent

    /** Сохранить нельзя без названия: открыть окно, где его вводят. */
    data object AskName : ComboEvent

    /** Закрыть окно названия, не сохраняя. */
    data object CancelName : ComboEvent

    /** Из окна названия: назвать открытое комбо [name] и сохранить. */
    data class SaveAs(val name: String) : ComboEvent

    /** Спросить, удалять ли открытое комбо: само удаление — [Delete] из окна подтверждения. */
    data object AskDelete : ComboEvent

    /** Не удалять: закрыть окно подтверждения. */
    data object CancelDelete : ComboEvent
    data object Delete : ComboEvent

    /** Переставить сохранённое комбо с места [from] на место [to] (перетаскивание в списке). */
    data class MoveCombo(val from: Int, val to: Int) : ComboEvent

    /** Переставить класс со всеми его комбо с места [from] на место [to] (номера классов в сгруппированном списке). */
    data class MoveClassGroup(val from: Int, val to: Int) : ComboEvent

    /** Сбросить все несохранённые правки открытого комбо: вернуть сохранённую версию (новое — пустым). */
    data object Discard : ComboEvent

    /** Ctrl+Z: вернуть комбо, каким оно было до последней правки. */
    data object Undo : ComboEvent
    data object Redo : ComboEvent
    data object ExportCombo : ComboEvent
    data object ImportCombos : ComboEvent
    data class EditRage(val rage: Boolean) : ComboEvent
    data object AddRage : ComboEvent
    data object RemoveRage : ComboEvent

    /** Скопировать обычное комбо в комбо под гневом: шаги, филлеры и опциональные умения — чтобы поменять только отличия. */
    data object CopyToRage : ComboEvent

    data class SelectCell(val at: CellAt) : ComboEvent
    data class Fill(val skillNo: Int) : ComboEvent
    data class InsertColumn(val index: Int) : ComboEvent

    /** Умение [skillNo] из списка бросили на холст у ячейки [at] со стороны [side]: оно встаёт туда новой ячейкой. */
    data class DropSkill(val skillNo: Int, val at: CellAt, val side: DropSide) : ComboEvent
    data class ToFork(val column: Int) : ComboEvent
    data class AddLane(val column: Int) : ComboEvent
    data class GrowLane(val column: Int, val lane: Int) : ComboEvent
    data class InsertCell(val after: Boolean) : ComboEvent
    data object ClearSelection : ComboEvent
    data object ToggleChain : ComboEvent

    /** Команда активации умения в выбранной ячейке — действия игры, зажатые вместе; `null` — любой вариант команды. */
    data class SetKeyVariant(val actions: Set<String>?) : ComboEvent
    data class SetNote(val text: String) : ComboEvent
    data object RemoveCell : ComboEvent
    data class RemoveAt(val at: CellAt) : ComboEvent
    data class MoveCell(val from: CellAt, val to: CellAt, val side: DropSide) : ComboEvent
    data class AddFiller(val skillNo: Int) : ComboEvent
    data class AddPool(val skillNo: Int) : ComboEvent
    data class RemovePool(val skillNo: Int) : ComboEvent

    /** Сдвинуть опциональное умение [skillNo] на [by] мест: меньше нуля — левее, больше — правее; за краем — крайним. */
    data class MovePool(val skillNo: Int, val by: Int) : ComboEvent
    data class RemoveFiller(val skillNo: Int) : ComboEvent

    data class SetMode(val mode: ComboMode) : ComboEvent
    data class Press(val skillNo: Int) : ComboEvent
    data object ToggleSchema : ComboEvent

    /** Задать ориентацию схемы выбранного комбо. */
    data class SetSchemaVertical(val vertical: Boolean) : ComboEvent

    /** Показывать отдельное окно перезарядок опциональных умений. */
    data class SetPoolShown(val shown: Boolean) : ComboEvent

    /** Задать ориентацию окна перезарядок опциональных умений. */
    data class SetPoolVertical(val vertical: Boolean) : ComboEvent

    /** Показывать команды под опциональными умениями. */
    data class SetPoolKeys(val shown: Boolean) : ComboEvent

    /** Показывать щиты защиты на опциональных умениях. */
    data class SetPoolShields(val shown: Boolean) : ComboEvent

    /** Показывать значки контролей на опциональных умениях. */
    data class SetPoolControls(val shown: Boolean) : ComboEvent

    /** Переместить откаты опциональных умений внутрь трекера или вернуть в отдельное окно. */
    data class SetPoolInTracker(val embedded: Boolean) : ComboEvent

    /** Показать название текущего умения в трекере. */
    data class SetTrackerSkillName(val shown: Boolean) : ComboEvent

    /** Из меню оверлея: показывать под умениями схемы клавиши их применения. */
    data object ToggleSchemaKeys : ComboEvent

    /** Показывать щиты защиты на умениях схемы. */
    data object ToggleSchemaShields : ComboEvent
    /** Показывать контроли на умениях схемы. */
    data object ToggleSchemaControls : ComboEvent

    /** Показать окно «Как работает трекер». */
    data object ShowTrackerNotice : ComboEvent

    /** Закрыть окно «Как работает трекер»: при следующем открытии вкладки оно само больше не появится. */
    data object CloseTrackerNotice : ComboEvent
    data class SetOverlayStyle(val style: OverlayStyle) : ComboEvent

    /** Из меню оверлея: открыть комбо [id] в оверлее и сразу следить за игрой. */
    data class ShowCombo(val id: String) : ComboEvent

    /** Из меню оверлея: включить или выключить тултипы над слотами перезарядки. */
    data object ToggleSlotTooltips : ComboEvent
    data object ToggleSlotShields : ComboEvent
    data object ToggleSlotControls : ComboEvent

    /** Из меню оверлея: размер оверлея комбо в процентах; [save] — закончили двигать ползунок, сохранить. */
    data class SetComboScale(val percent: Int, val save: Boolean) : ComboEvent

    /** Из меню оверлея: непрозрачность оверлея комбо в процентах; [save] — закончили двигать ползунок, сохранить. */
    data class SetComboOpacity(val percent: Int, val save: Boolean) : ComboEvent

    /** Через сколько секунд без умений комбо трекер начинает его сначала. */
    data class SetResetSeconds(val seconds: Int, val save: Boolean) : ComboEvent

    /** Из меню оверлея: убрать оверлей; слежение за игрой продолжается. */
    data object HideCombo : ComboEvent
}
