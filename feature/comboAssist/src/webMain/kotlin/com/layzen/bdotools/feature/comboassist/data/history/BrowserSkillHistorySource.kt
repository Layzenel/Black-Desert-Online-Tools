package com.layzen.bdotools.feature.comboassist.data.history

import com.layzen.bdotools.feature.comboassist.domain.history.ScreenSlot
import com.layzen.bdotools.feature.comboassist.domain.history.SkillHistorySource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.MutableStateFlow
import com.layzen.bdotools.feature.comboassist.domain.history.HistoryTrackingState

/** Браузер не видит окно игры: следить за историей умений умеет только настольная версия. */
internal class BrowserSkillHistorySource : SkillHistorySource {
    override val supported: Boolean = false
    override val screenTrackingState = MutableStateFlow(HistoryTrackingState.Inactive)
    override fun hiddenSlots(): Flow<Set<Int>> = flowOf(emptySet())
    override fun rageActive(): Flow<Boolean> = flowOf(false)
    override fun watch(classKey: Flow<String?>): Flow<Int> =
        emptyFlow()
    override suspend fun playedSlots(icon: suspend (Int) -> ByteArray?): List<ScreenSlot>? = null
}

internal actual fun createSkillHistorySource(): SkillHistorySource = BrowserSkillHistorySource()
