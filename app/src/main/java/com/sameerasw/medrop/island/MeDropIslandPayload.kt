package com.sameerasw.medrop.island

import android.content.Context
import android.graphics.Bitmap
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.sameerasw.island.sdk.BriefCardPayload
import com.sameerasw.island.sdk.IslandAction
import com.sameerasw.island.sdk.IslandActionType
import com.sameerasw.island.sdk.IslandCellPayload
import com.sameerasw.island.sdk.IslandInteractionsPayload
import com.sameerasw.island.sdk.IslandItemPayload
import com.sameerasw.island.sdk.IslandLinePayload
import com.sameerasw.island.sdk.IslandOptionPayload
import com.sameerasw.island.sdk.IslandPayload
import com.sameerasw.island.sdk.IslandPlacement
import com.sameerasw.island.sdk.IslandTone
import com.sameerasw.medrop.R

class MeDropIslandContent(val payload: IslandPayload, val assets: Map<String, Bitmap>)

object MeDropIslandPayload {
    const val ITEM_KEY = "profile"
    const val OPTION_ICON = "icon"
    private const val ICON_ID = "profile"
    private const val ICON_SIZE_PX = 96
    private const val PRIORITY = 100
    private const val SHARE_ACTION = "com.sameerasw.medrop.action.SHARE"

    fun build(context: Context, state: MeDropIslandState?, withCard: Boolean): MeDropIslandContent {
        if (state == null) return MeDropIslandContent(IslandPayload(), emptyMap())
        val logo = ContextCompat.getDrawable(context, R.drawable.medrop_logo)?.toBitmap(ICON_SIZE_PX, ICON_SIZE_PX)
        val icon = state.photo ?: logo
        val assets = icon?.let { mapOf(ICON_ID to it) }.orEmpty()
        val iconId = ICON_ID.takeIf { it in assets }
        // A photo keeps its colours, the logo takes the island accent
        val tone = if (state.photo != null) IslandTone.NONE else IslandTone.ACCENT
        val share = IslandAction(IslandActionType.OPEN_APP, SHARE_ACTION)

        val item = IslandItemPayload(
            key = ITEM_KEY,
            priority = PRIORITY,
            placement = IslandPlacement.DYNAMIC,
            compact = listOf(IslandCellPayload(key = "$ITEM_KEY.icon", iconId = iconId, tone = tone)),
            compactVisible = state.showIcon,
            line = IslandLinePayload(start = state.name, end = context.getString(R.string.island_tap_to_share), iconId = iconId, tone = tone),
            interactions = IslandInteractionsPayload(onTap = share, onExpandedTap = share, onOpen = share),
        )
        val card = BriefCardPayload(
            key = ITEM_KEY,
            title = state.name,
            subtitle = state.profile,
            iconId = iconId,
            tone = tone,
            drawsContent = true,
            onTap = share,
        )
        val options = listOf(IslandOptionPayload(OPTION_ICON, context.getString(R.string.island_show_icon), state.showIcon))
        return MeDropIslandContent(
            IslandPayload(items = listOf(item), briefCards = listOfNotNull(card.takeIf { withCard }), options = options),
            assets,
        )
    }
}
