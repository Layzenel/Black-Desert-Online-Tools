package com.layzen.bdotools.uikit.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.layzen.bdotools.uikit.components.ActionButton
import com.layzen.bdotools.uikit.components.ActionButtonState
import com.layzen.bdotools.uikit.components.GameWindow
import com.layzen.bdotools.uikit.components.LinkText
import com.layzen.bdotools.uikit.components.OverlaySurface
import com.layzen.bdotools.uikit.components.DescriptionText
import com.layzen.bdotools.uikit.components.Skeleton
import com.layzen.bdotools.uikit.components.Tile
import com.layzen.bdotools.uikit.components.Toast
import com.layzen.bdotools.uikit.resources.Res
import com.layzen.bdotools.uikit.resources.showcase_feedback_error
import com.layzen.bdotools.uikit.resources.showcase_feedback_link
import com.layzen.bdotools.uikit.resources.showcase_feedback_message
import com.layzen.bdotools.uikit.resources.showcase_feedback_show
import com.layzen.bdotools.uikit.resources.showcase_feedback_show_error
import com.layzen.bdotools.uikit.resources.showcase_feedback_show_error_tooltip
import com.layzen.bdotools.uikit.resources.showcase_feedback_show_tooltip
import com.layzen.bdotools.uikit.resources.showcase_feedback_title
import com.layzen.bdotools.uikit.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

private const val SKELETON_TILES = 4
private const val SAMPLE_LINK_URL = "https://github.com/Layzenel/Black-Desert-Online-Tools"

/** Пример ожидания и обратной связи: плитки-скелетоны, ссылка и всплывающее сообщение. */
@Composable
internal fun FeedbackSample(modifier: Modifier) {
    var toast by remember { mutableStateOf<Boolean?>(null) }
    GameWindow(
        title = stringResource(Res.string.showcase_feedback_title),
        modifier = modifier,
        footer = {
            ActionButton(ActionButtonState.Neutral(stringResource(Res.string.showcase_feedback_show_error), onClick = { toast = true }, tooltip = stringResource(Res.string.showcase_feedback_show_error_tooltip)))
            ActionButton(ActionButtonState.Neutral(stringResource(Res.string.showcase_feedback_show), onClick = { toast = false }, tooltip = stringResource(Res.string.showcase_feedback_show_tooltip)))
        },
    ) {
        Column(
            Modifier.padding(AppTheme.dimens.spaceM),
            verticalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceM),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.dimens.spaceXs)) {
                repeat(SKELETON_TILES) {
                    Tile(Modifier.size(ShowcaseDimens.tileSize)) { Skeleton(Modifier.matchParentSize()) }
                }
            }
            LinkText(stringResource(Res.string.showcase_feedback_link), SAMPLE_LINK_URL)
            OverlaySurface {
                DescriptionText(
                    stringResource(Res.string.showcase_feedback_message),
                    Modifier.padding(AppTheme.dimens.spaceS),
                )
            }
        }
    }
    val isError = toast == true
    Toast(
        text = toast?.let { stringResource(if (isError) Res.string.showcase_feedback_error else Res.string.showcase_feedback_message) },
        onDismiss = { toast = null },
        isError = isError,
    )
}
