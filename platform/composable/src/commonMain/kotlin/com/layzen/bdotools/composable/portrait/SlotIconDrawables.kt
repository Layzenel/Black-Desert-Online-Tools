package com.layzen.bdotools.composable.portrait

import com.layzen.bdotools.composable.resources.Res
import com.layzen.bdotools.composable.resources.badge_world_boss
import com.layzen.bdotools.core.portrait.BadgeGroup
import com.layzen.bdotools.core.portrait.SlotIcon
import com.layzen.bdotools.uikit.icons.icon
import org.jetbrains.compose.resources.DrawableResource

/** Все иконки, которые можно поставить значком: их загружает отрисовщик. */
val allSlotIcons: List<SlotIcon> = BadgeGroup.entries.flatMap { it.icons }

/** SVG значка. */
val SlotIcon.drawable: DrawableResource
    get() = when (this) {
        SlotIcon.WorldBoss -> Res.drawable.badge_world_boss
        is SlotIcon.Skill -> skill.icon
        is SlotIcon.Class -> characterClass.icon
    }
