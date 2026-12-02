package com.layzen.bdotools.feature.portraitconstructor.presentation

import com.layzen.bdotools.core.portrait.SlotIcon
import com.layzen.bdotools.feature.portraitconstructor.resources.Res
import com.layzen.bdotools.feature.portraitconstructor.resources.portraits_badge_world_boss
import com.layzen.bdotools.uikit.icons.title
import org.jetbrains.compose.resources.StringResource

/** Название значка для списка выбора. */
internal val SlotIcon.label: StringResource
    get() = when (this) {
        SlotIcon.WorldBoss -> Res.string.portraits_badge_world_boss
        is SlotIcon.Skill -> skill.title
        is SlotIcon.Class -> characterClass.title
    }
