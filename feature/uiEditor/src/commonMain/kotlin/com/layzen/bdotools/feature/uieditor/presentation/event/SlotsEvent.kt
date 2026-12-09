package com.layzen.bdotools.feature.uieditor.presentation.event

import com.layzen.bdotools.composable.portrait.PortraitDecorator
import com.layzen.bdotools.feature.uieditor.domain.arrangement.AlignEdge
import com.layzen.bdotools.feature.uieditor.domain.game.GamePreset
import com.layzen.bdotools.feature.uieditor.domain.layout.SlotId
import com.layzen.bdotools.feature.uieditor.domain.layout.SlotPosition
import com.layzen.bdotools.feature.uieditor.domain.preset.BuiltInLayout
import com.layzen.bdotools.feature.uieditor.domain.screen.ScreenArea
import com.layzen.bdotools.feature.uieditor.domain.screen.ScreenSpace
import com.layzen.bdotools.feature.uieditor.domain.screen.position
import com.layzen.bdotools.core.skill.domain.SkillStance
import com.layzen.bdotools.feature.uieditor.presentation.state.GridStep

/** Действия пользователя на странице слотов. Сдвиги — в UI-px игры, а не в пикселях страницы. */
sealed interface SlotsEvent {
    // Папка и файл игры
    data object SelectFolder : SlotsEvent
    data object RequestPermission : SlotsEvent
    data object Reload : SlotsEvent

    /** Страницу снова открыли: перечитать портреты и подписи персонажей. */
    data object Shown : SlotsEvent

    /** Композиция создала отрисовщик украшений портретов (или он загрузил значки): им рисуются портреты персонажей. */
    data class DecoratorChanged(val decorator: PortraitDecorator) : SlotsEvent
    data class SelectGamePreset(val preset: GamePreset) : SlotsEvent

    // Редактор
    data class Select(val id: SlotId, val additive: Boolean) : SlotsEvent
    data object ClearSelection : SlotsEvent

    /** Обводка рамкой: выбрать всё, что она задела; [additive] — добавить к уже выбранному. */
    data class SelectArea(val area: ScreenArea, val additive: Boolean) : SlotsEvent
    data class DragStart(val id: SlotId, val additive: Boolean) : SlotsEvent

    /** Клик по окну чата [window]: выбрать его; [additive] (Ctrl) — добавить к выбору или убрать из него. */
    data class SelectChat(val window: Int, val additive: Boolean) : SlotsEvent

    /** Окно чата [window] схватили: дальше [DragBy] двигает его вместе со всем выбранным, конец — [DragEnd]. */
    data class DragChatStart(val window: Int, val additive: Boolean) : SlotsEvent
    data class DragBy(val dx: Float, val dy: Float) : SlotsEvent
    data object DragEnd : SlotsEvent
    data class Nudge(val dx: Int, val dy: Int, val byGrid: Boolean) : SlotsEvent
    data class SetPosition(val id: SlotId, val position: SlotPosition) : SlotsEvent
    data object Undo : SlotsEvent
    data object Redo : SlotsEvent
    /** Сбросить все несохранённые правки к раскладке из файла игры; шаг попадает в «Отменить». */
    data object DiscardChanges : SlotsEvent
    data class SetGrid(val step: GridStep) : SlotsEvent
    data class SetSnapToGrid(val enabled: Boolean) : SlotsEvent
    data class SetSnapStep(val step: Int) : SlotsEvent
    data class SetSnapToSlots(val enabled: Boolean) : SlotsEvent
    data class SetSnapDistance(val distance: Int) : SlotsEvent
    /** [anchor] — опорный элемент (по нему открыли меню), остальные встают по нему; `null` — по рамке всех выбранных. */
    data class Align(val edge: AlignEdge, val anchor: SlotId? = null) : SlotsEvent
    data class Distribute(val horizontal: Boolean) : SlotsEvent

    /** Шаг растягивания окна чата [window] за правый верхний угол: сдвиг угла от начала жеста. */
    data class ResizeChat(val window: Int, val dx: Int, val dy: Int) : SlotsEvent
    data class SetChatSize(val window: Int, val width: Int, val height: Int) : SlotsEvent

    /** Центр окна чата [window] от центра экрана, введённый руками. */
    data class SetChatPosition(val window: Int, val center: SlotPosition) : SlotsEvent


    /** Перетаскивание или растягивание окна чата закончилось: прежняя раскладка уходит в «Отменить». */
    data object ChatEditEnd : SlotsEvent
    data class ToggleChatVisibility(val window: Int) : SlotsEvent

    /** Вкладку главного окна [window] — в отдельное окно над главным. */
    data class DetachChat(val window: Int) : SlotsEvent

    /** Отдельное окно чата [window] — во вкладку главного окна. */
    data class CombineChat(val window: Int) : SlotsEvent
    data class SetDistributeGap(val gap: Int, val horizontal: Boolean) : SlotsEvent

    /** Отпустили слайдер промежутка «Распределить»: расстановка ложится в «Отменить» одним шагом. */
    data object DistributeGapFinished : SlotsEvent
    data class ToggleVisibility(val id: SlotId) : SlotsEvent

    /** «Скрыть группу» / «Показать группу»: всем выбранным элементам с глазиком — видимость [visible]. */
    data class SetSelectionVisibility(val visible: Boolean) : SlotsEvent

    /** Заглушка надписи под слотом шириной [chars] символов; `null` — убрать. */
    data class SetLabel(val id: SlotId, val chars: Int?) : SlotsEvent

    /** «Настройка быстрых слотов»: включена — 20 слотов хотбара, выключена — одна панель «Быстрый слот». */
    data class SetCustomQuickSlots(val enabled: Boolean) : SlotsEvent

    /** «Разделение HP»: включено — здоровье, PVP и гнев отдельно, выключено — одна панель слева вверху. */
    data class SetSplitHp(val enabled: Boolean) : SlotsEvent

    /** Чьи навыки показать в слотах перезарядки: `CharacterNo` или `null` — «Не выбран». */
    data class SelectCharacter(val characterNo: String?) : SlotsEvent

    // Навыки и надписи слотов перезарядки
    /** Открыть окно надписи навыка в слоте [id]: добавить или изменить. */
    data class OpenMemo(val id: SlotId) : SlotsEvent

    /** Записать сочетание клавиш в заметку слота [id]. */
    data class RecordMemo(val id: SlotId) : SlotsEvent
    data class MemoChanged(val text: String) : SlotsEvent
    data object ConfirmMemo : SlotsEvent

    /** Убрать надпись навыка в слоте [id]. */
    data class DeleteMemo(val id: SlotId) : SlotsEvent

    /** Ставит надпись навыка в слоте [id] сразу, без окна: например, действие из описания навыка. */
    data class SetMemo(val id: SlotId, val text: String) : SlotsEvent

    /** Открыть выбор навыка для слота перезарядки [id]. */
    data class OpenSkillPicker(val id: SlotId) : SlotsEvent
    data class SkillQueryChanged(val query: String) : SlotsEvent

    /** Навыки какой стойки показать в выборе. */
    data class SkillStanceChanged(val stance: SkillStance) : SlotsEvent

    /** «Скрыть умения «Абсолют»» у наследия: прятать «Абсолют», у которого есть вариант «Мощь». */
    data class SkillHideAbsoluteChanged(val hide: Boolean) : SlotsEvent

    /** «Скрыть PvE контроли» в окне выбора навыка. */
    data class SkillHidePveControlsChanged(val hide: Boolean) : SlotsEvent

    data class PickSkill(val skillNo: Int) : SlotsEvent

    /** Shift+ЛКМ по слоту перезарядки [id] с навыком и перетаскивание: навык едет за курсором. */
    data class SkillDragStart(val id: SlotId) : SlotsEvent

    /** Курсор с навыком сдвинулся на [dx], [dy] UI-px. */
    data class SkillDragBy(val dx: Float, val dy: Float) : SlotsEvent

    /** Навык отпустили: встаёт в слот под курсором, навык оттуда — на его место. */
    data object SkillDragEnd : SlotsEvent

    /** Тултипу нужны подробности навыка [skillNo]. */
    data class RequestSkillDetails(val skillNo: Int) : SlotsEvent

    /** Очистить слот перезарядки [id]. */
    data class RemoveSkill(val id: SlotId) : SlotsEvent

    /** Отметить или снять персонажа [characterNo] в импорте навыков. */
    data class ToggleImportCharacter(val characterNo: String) : SlotsEvent

    /** Импорт с навыками отмеченным персонажам: их навыки заменяются импортом. */
    data object ConfirmImportCharacters : SlotsEvent

    /** Импорт без навыков и надписей. */
    data object ImportWithoutSkills : SlotsEvent

    // Пресеты
    data object UseGameLayout : SlotsEvent
    data class UseBuiltIn(val layout: BuiltInLayout) : SlotsEvent
    data class UseUserPreset(val name: String) : SlotsEvent
    /** Пресет пользователя перетащили с места [from] на место [to] в списке. */
    data class MoveUserPreset(val from: Int, val to: Int) : SlotsEvent
    data object OpenSaveAs : SlotsEvent
    data class SaveAsNameChanged(val name: String) : SlotsEvent
    data object ConfirmSaveAs : SlotsEvent
    data class RequestDelete(val name: String) : SlotsEvent
    data object ConfirmDelete : SlotsEvent
    data object OpenImport : SlotsEvent
    data class ImportTextChanged(val text: String) : SlotsEvent
    data object ImportFromFile : SlotsEvent
    data object ConfirmImport : SlotsEvent
    data object Export : SlotsEvent

    // Превью импорта и экспорта
    /** Отметить или снять в превью элементы [ids] и окна чата [chats] (по `WindowIndex`) — одним шагом «Отменить». */
    data class PreviewInclude(val ids: Set<SlotId>, val include: Boolean, val chats: Set<Int> = emptySet()) : SlotsEvent
    /** Обводка рамкой в превью: отметить задетые элементы, а если все они уже отмечены — снять. */
    data class PreviewArea(val area: ScreenArea) : SlotsEvent
    data class PreviewScreen(val screen: ScreenSpace) : SlotsEvent

    /** «Настройка быстрых слотов» раскладки в превью: она и уйдёт в редактор или файл. */
    data class PreviewCustomQuickSlots(val enabled: Boolean) : SlotsEvent

    /** «Разделение HP» раскладки в превью: оно и уйдёт в редактор или файл. */
    data class PreviewSplitHp(val enabled: Boolean) : SlotsEvent

    /** «Умения в слотах» в превью: переносить навыки слотов перезарядки. */
    data class PreviewSkills(val enabled: Boolean) : SlotsEvent

    /** «Заметки под слотами» в превью: переносить надписи навыков. */
    data class PreviewMemos(val enabled: Boolean) : SlotsEvent
    data object PreviewUndo : SlotsEvent
    data object PreviewRedo : SlotsEvent
    data object ConfirmPreview : SlotsEvent

    // Запись в игру и подложка
    data object OpenApply : SlotsEvent
    data class ToggleApplyTarget(val preset: GamePreset) : SlotsEvent

    /** Отметка персонажа [characterNo] в диалоге применения: записывать ли ему навыки и надписи. */
    data class ToggleApplyCharacter(val characterNo: String) : SlotsEvent
    data object ConfirmApply : SlotsEvent

    /** «Откатить применение»: спросить, вернуть ли файлы игры к состоянию до последнего «Применить в игру». */
    data object OpenUndoApply : SlotsEvent
    data object ConfirmUndoApply : SlotsEvent

    /** В превью экспорта: положить раскладку текстом в буфер обмена, а не сохранять файлом. */
    data object CopyPreview : SlotsEvent

    /** Страница положила [SlotsState.copiedLayout] в буфер обмена. */
    data object LayoutCopied : SlotsEvent
    data object PickBackground : SlotsEvent
    data object ToggleBackground : SlotsEvent

    /** Затенение подложки в процентах: 0 — картинка как есть. */
    data class SetBackgroundDim(val percent: Int) : SlotsEvent

    /** Прозрачность слотов перезарядки с навыком в процентах: 100 — видна только иконка. */
    data class SetSkillFrameTransparency(val percent: Int) : SlotsEvent

    data object CloseDialog : SlotsEvent
    data object DismissNotice : SlotsEvent
}
