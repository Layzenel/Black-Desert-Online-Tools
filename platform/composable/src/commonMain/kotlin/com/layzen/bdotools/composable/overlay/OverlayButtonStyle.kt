package com.layzen.bdotools.composable.overlay

import com.layzen.bdotools.composable.resources.Res
import com.layzen.bdotools.composable.resources.overlay_app_icon
import com.layzen.bdotools.composable.resources.overlay_app_icon_admin
import com.layzen.bdotools.composable.resources.overlay_app_icon_glyph
import com.layzen.bdotools.composable.resources.overlay_app_icon_glyph_admin
import com.layzen.bdotools.composable.resources.overlay_app_icon_square
import com.layzen.bdotools.composable.resources.overlay_app_icon_square_admin
import com.layzen.bdotools.composable.resources.overlay_button_style_classic
import com.layzen.bdotools.composable.resources.overlay_button_style_glyph
import com.layzen.bdotools.composable.resources.overlay_button_style_square
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

/**
 * Вид кнопки меню оверлея: [icon] — обычный значок, [adminIcon] — когда игра запущена от имени администратора
 * (щиток вместо ромба). Порядок не меняй: в настройках хранится номер.
 */
enum class OverlayButtonStyle(val title: StringResource, val icon: DrawableResource, val adminIcon: DrawableResource) {
    /** Бронзовый круг с белым значком. */
    Classic(Res.string.overlay_button_style_classic, Res.drawable.overlay_app_icon, Res.drawable.overlay_app_icon_admin),

    /** Графитовый квадрат в золотой рамке с золотым значком, как кнопки окон игры. */
    Square(Res.string.overlay_button_style_square, Res.drawable.overlay_app_icon_square, Res.drawable.overlay_app_icon_square_admin),

    /** Только белый значок с тёмной обводкой, без подложки. */
    Glyph(Res.string.overlay_button_style_glyph, Res.drawable.overlay_app_icon_glyph, Res.drawable.overlay_app_icon_glyph_admin),
}
