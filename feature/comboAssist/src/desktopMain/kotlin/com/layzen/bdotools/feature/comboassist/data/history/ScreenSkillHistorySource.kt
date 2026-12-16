package com.layzen.bdotools.feature.comboassist.data.history

import com.layzen.bdotools.core.folder.GameFolderSettings
import com.layzen.bdotools.core.game.readGameOptionsResolution
import com.layzen.bdotools.feature.comboassist.data.history.packet.packetSkills
import com.layzen.bdotools.feature.comboassist.data.slots.CharacterJournal
import com.layzen.bdotools.feature.comboassist.data.history.packet.CharacterSession
import com.layzen.bdotools.feature.comboassist.data.rage.BuffListPlace
import com.layzen.bdotools.feature.comboassist.data.rage.rageBuffs
import com.layzen.bdotools.feature.comboassist.data.slots.PlayedLayout
import com.layzen.bdotools.feature.comboassist.data.slots.SlotLayout
import com.layzen.bdotools.feature.comboassist.data.slots.SlotLayoutFiles
import com.layzen.bdotools.feature.comboassist.data.slots.slotVisibility
import com.layzen.bdotools.feature.comboassist.domain.history.ScreenSlot
import com.layzen.bdotools.feature.comboassist.domain.history.SkillHistorySource
import com.layzen.bdotools.composable.overlay.isGameForeground
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.awt.Robot

/** Умения получает PktMon. Экран используется для подсказок слотов и режима гнева. */
internal class ScreenSkillHistorySource : SkillHistorySource {
    override val supported: Boolean = true

    /** Слоты персонажа, последнего узнанного в [playedSlots]: по ним проверяется, видны ли слоты. */
    @Volatile private var played: SlotLayout? = null

    private val character = CharacterSession()

    /** Иконки умений из слотов для другого потока: [slotVisibility] сравнивает их своим [IconMatcher]. */
    @Volatile private var slotIconsShared: Map<Int, ByteArray> = emptyMap()

    override fun hiddenSlots(): Flow<Set<Int>> {
        val log = GameFolderSettings().folder?.resolve("BDO Tools")?.resolve("comboAssist")?.resolve("slots.log")
        return slotVisibility({ played }, { slotIconsShared }, log)
    }

    override fun rageActive(): Flow<Boolean> {
        val settings = GameFolderSettings()
        val folder = settings.folder
        // файл аккаунта читается один раз и уже в потоке слежения: он большой
        val place by lazy {
            val height = folder?.let(::readGameOptionsResolution)?.second
            folder?.let { SlotLayoutFiles.accountDir(it, settings.account) }?.let(SlotLayoutFiles::accountText)
                ?.let { BuffListPlace.parse(it, height) }
        }
        return rageBuffs({ place }, folder?.resolve("BDO Tools")?.resolve("comboAssist")?.resolve("rage.log"))
    }

    /** Иконки умений из слотов всех персонажей для [playedSlots]. */
    private val slotIcons = mutableMapOf<Int, ByteArray>()
    private val triedIcons = mutableSetOf<Int>()

    /** Сравнение со слотами; создаётся заново, только когда добавились иконки, — так уменьшенные иконки не пересчитываются. */
    private var slotMatcher = IconMatcher(emptyMap(), emptySet())

    override fun watch(): Flow<Int> = flow {
        val folder = GameFolderSettings().folder
        val log = WatchLog(folder?.resolve("BDO Tools")?.resolve("comboAssist")?.resolve("watch.log"))
        emitAll(packetSkills(log, character.generation))
    }.flowOn(Dispatchers.IO)

    override suspend fun playedSlots(icon: suspend (Int) -> ByteArray?): List<ScreenSlot>? = withContext(Dispatchers.IO) {
        // игра не на переднем плане — программа за ней не следит: ни снимков экрана, ни чтения файлов, ни загрузки иконок
        if (!isGameForeground()) return@withContext null
        val journal = CharacterJournal.current()
        journal?.let(character::observe)
        val settings = GameFolderSettings()
        val folder = settings.folder ?: return@withContext null
        val accountDir = SlotLayoutFiles.accountDir(folder, settings.account) ?: return@withContext null
        val layouts = SlotLayoutFiles.readAll(folder, accountDir)
        val skills = layouts.values.flatMap { layout -> layout.slots.map { it.skillNo } }.toSet()
        // иконки скачиваются один раз и лежат в памяти: проверка повторяется, пока программа следит за игрой
        val missing = skills - triedIcons
        triedIcons += missing
        // параллельно: иконок у всех персонажей сотня, по одной первая проверка шла бы десятки секунд
        val limit = Semaphore(ICON_DOWNLOADS)
        coroutineScope { missing.map { no -> async { no to limit.withPermit { icon(no) } } }.awaitAll() }
            .forEach { (no, bytes) -> bytes?.let { slotIcons[no] = it } }
        if (missing.isNotEmpty()) {
            slotIconsShared = slotIcons.toMap()
            slotMatcher = IconMatcher(slotIconsShared, emptySet())
        }
        // иконки могли качаться долго: пока качались, игру могли свернуть
        if (!isGameForeground()) return@withContext null
        val layout = PlayedLayout.find(Robot(), layouts, slotMatcher) ?: return@withContext null
        if (journal == null) layouts.entries.singleOrNull { it.value == layout }?.key?.let(character::observe)
        played = layout
        val size = SLOT_UNITS * layout.uiScale / layout.resolutionHeight
        layout.slots.map { ScreenSlot(it.skillNo, it.centerX, it.centerY, size) }
    }

    private companion object {
        /** Сколько иконок слотов качать одновременно. */
        const val ICON_DOWNLOADS = 16

        /** Сторона слота перезарядки в единицах интерфейса игры. */
        const val SLOT_UNITS = 50.0
    }
}

internal actual fun createSkillHistorySource(): SkillHistorySource = ScreenSkillHistorySource()
