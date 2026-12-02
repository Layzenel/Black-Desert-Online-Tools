package com.layzen.bdotools.composable.portrait

import androidx.compose.ui.graphics.ImageBitmap
import com.layzen.bdotools.core.portrait.PortraitDecoration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/**
 * Место для [PortraitDecorator] вне композиции (во ViewModel): отрисовщик создаёт композиция — ему нужны шрифты
 * и SVG, — и подставляет его через [use]; [decorate] до этого ждёт.
 */
class PortraitDecoratorSlot {

    private val decorator = MutableStateFlow<PortraitDecorator?>(null)

    /** Подставляет отрисовщик украшений, когда его создала композиция. */
    fun use(value: PortraitDecorator) {
        decorator.value = value
    }

    /** Рисует украшения поверх чистого портрета. Ждёт, пока появится отрисовщик и загрузятся SVG-значки. */
    suspend fun decorate(clean: ImageBitmap, decoration: PortraitDecoration): ImageBitmap {
        if (decoration.isEmpty) return clean
        return decorator.filterNotNull().first { it.isReady }.decorate(clean, decoration)
    }
}
