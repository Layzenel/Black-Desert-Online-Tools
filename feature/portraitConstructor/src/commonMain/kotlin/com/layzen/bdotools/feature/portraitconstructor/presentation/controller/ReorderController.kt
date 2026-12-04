package com.layzen.bdotools.feature.portraitconstructor.presentation.controller

import androidx.compose.ui.graphics.ImageBitmap
import com.layzen.bdotools.feature.portraitconstructor.domain.portrait.PortraitWrite
import com.layzen.bdotools.feature.portraitconstructor.domain.portrait.StoredPortrait
import com.layzen.bdotools.feature.portraitconstructor.presentation.PortraitsContext
import com.layzen.bdotools.feature.portraitconstructor.presentation.state.Notice
import com.layzen.bdotools.feature.portraitconstructor.presentation.state.NoticeKind
import com.layzen.bdotools.feature.portraitconstructor.presentation.state.PortraitItem
import com.layzen.bdotools.feature.portraitconstructor.presentation.state.ReorderMode
import com.layzen.bdotools.feature.portraitconstructor.presentation.state.ReorderState
import com.layzen.bdotools.feature.portraitconstructor.presentation.state.SwapAnimation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

/**
 * Изменение порядка прямо на сетке: портреты затемняются, пользователь выбирает два — и они сразу меняются местами.
 * Режим не выключается после обмена: можно переставлять дальше, пока не нажмут «Отменить» или Esc.
 * - [ReorderMode.Background] — портреты обмениваются картинками, а заметка и значок остаются на своих местах. Нужно,
 *   когда в окне выбора персонажа игры персонажей переставили и общая картинка на портретах разъехалась.
 * - [ReorderMode.Characters] — персонажи меняются местами в окне выбора персонажа (порядок в файлах игры, только при
 *   закрытой игре), а фон остаётся на месте: заметки и значки едут вместе с персонажами.
 * В обоих случаях каждый из двух персонажей получает чистую основу другого и своё украшение — разница лишь в том,
 * меняется ли порядок. Старые портреты уходят в резервную копию. Запись идёт без окна ожидания: файлов всего два.
 */
internal class ReorderController(private val context: PortraitsContext) {

    /** Идёт обмен: анимация или запись файлов. */
    private var swapping = false

    /** Включает режим перестановки [mode] и показывает подсказку. */
    fun start(mode: ReorderMode) {
        if (mode == ReorderMode.Characters && !context.current.canReorderCharacters) return
        context.update { it.copy(reorder = ReorderState(mode), notice = Notice(NoticeKind.ReorderHint)) }
    }

    /** Выключает режим перестановки. */
    fun cancel() = context.update { it.copy(reorder = null) }

    /** Сбрасывает выбор пары, если игра уже может перезаписать порядок персонажей. */
    fun onGameRunningChanged() {
        val state = context.current
        if (state.reorder?.mode != ReorderMode.Characters || state.canReorderCharacters) return
        context.update { it.copy(reorder = state.reorder.copy(first = null)) }
    }

    /** Выбирает портрет [characterId]: первым в паре или вторым — тогда запускает обмен. */
    fun pick(characterId: String) {
        val mode = context.current.reorder ?: return
        // пока идёт обмен, второй не начинается: он прочитал бы ещё не записанные портреты
        if (swapping || mode.mode == ReorderMode.Characters && !context.current.canReorderCharacters) return
        val pair = mode.pairWith(characterId)
        if (pair == null) context.update { it.copy(reorder = mode.toggled(characterId)) } else swap(mode.mode, pair.first, pair.second)
    }

    private fun swap(mode: ReorderMode, first: String, second: String) {
        // режим остаётся включённым: можно сразу выбирать следующую пару
        context.update { state -> state.copy(reorder = state.reorder?.let { ReorderState(it.mode) }) }
        val previous = context.current.portraits
        swapping = true
        val job = context.launch {
            // порядок пишется до анимации: игра запущена или файла нет — на сетке ничего не меняется
            if (mode == ReorderMode.Characters) {
                val account = context.current.accountId ?: return@launch
                context.characters.swapOrder(account, first, second)
            }
            val (faces, writes) = swappedPortraits(first, second)
            try {
                setPhase(SwapAnimation(first, second, SwapAnimation.Phase.Out))
                delay(SwapAnimation.OUT_MS.toLong())
                context.update { state ->
                    val swapped = state.withPortraitImages(faces)
                    if (mode == ReorderMode.Characters) swapped.copy(portraits = swapped.portraits.swapped(first, second)) else swapped
                }
                setPhase(SwapAnimation(first, second, SwapAnimation.Phase.In))
                delay(SwapAnimation.IN_MS.toLong())
                setPhase(null)
                // файлы пишутся только после анимации: на сайте всё идёт в одном потоке, и чтение с записью
                // портретов по полтора мегабайта отнимали бы у неё кадры
                context.showNotice(Notice(NoticeKind.Swapped, context.saveQuietly(writes)))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // портреты не записаны — сетка возвращается как была
                context.update { it.copy(portraits = previous) }
                throw e
            } finally {
                setPhase(null)
            }
        }
        job.invokeOnCompletion { swapping = false }
    }

    /** Персонажи обмениваются чистыми основами, а надпись и значок каждого остаются на его портрете. */
    private suspend fun swappedPortraits(first: String, second: String): Pair<Map<String, ImageBitmap>, List<PortraitWrite>> {
        val a = context.portraits.currentPortrait(first)
        val b = context.portraits.currentPortrait(second)
        val (faceA, writeA) = context.compose(first, StoredPortrait(b.clean, a.decoration))
        val (faceB, writeB) = context.compose(second, StoredPortrait(a.clean, b.decoration))
        return mapOf(first to faceA, second to faceB) to listOf(writeA, writeB)
    }

    private fun setPhase(animation: SwapAnimation?) = context.update { it.copy(swapAnimation = animation) }
}

/** Список, где портреты [first] и [second] поменялись местами. */
private fun List<PortraitItem>.swapped(first: String, second: String): List<PortraitItem> {
    val a = indexOfFirst { it.characterId == first }
    val b = indexOfFirst { it.characterId == second }
    if (a < 0 || b < 0) return this
    return toMutableList().also { it[a] = this[b]; it[b] = this[a] }
}
