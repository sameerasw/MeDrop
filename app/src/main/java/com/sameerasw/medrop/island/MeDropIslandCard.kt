package com.sameerasw.medrop.island

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sameerasw.island.sdk.HostInfo
import com.sameerasw.island.sdk.compose.islandSnapshot
import com.sameerasw.medrop.R
import com.sameerasw.medrop.ui.theme.GoogleSansFlexRounded

private val large = TextStyle(color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, fontFamily = GoogleSansFlexRounded)
private val small = TextStyle(color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp, fontFamily = GoogleSansFlexRounded)

@Composable
fun MeDropIslandCard(
    state: MeDropIslandState,
    host: HostInfo?,
    square: Boolean,
    dynamicColor: Boolean,
    onSnapshot: (Bitmap) -> Unit,
) {
    val context = LocalContext.current
    val colors = if (dynamicColor) dynamicDarkColorScheme(context) else darkColorScheme()
    val accent = host?.accent?.let(::Color) ?: colors.primary

    MaterialTheme(colorScheme = colors) {
        val photo: @Composable (Modifier) -> Unit = { modifier ->
            val bitmap = state.photo
            if (bitmap != null) {
                Image(bitmap.asImageBitmap(), null, modifier.clip(CircleShape))
            } else {
                Box(modifier.clip(CircleShape).background(accent.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.medrop_logo), null, Modifier.fillMaxSize(0.7f), tint = accent)
                }
            }
        }
        val share: @Composable (Modifier) -> Unit = { modifier ->
            Box(modifier.clip(CircleShape).background(accent), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.rounded_share_24), null, Modifier.fillMaxSize(0.55f), tint = Color.Black)
            }
        }

        if (square) {
            Box(Modifier.fillMaxSize().islandSnapshot(onSnapshot = onSnapshot).padding(12.dp)) {
                photo(Modifier.align(Alignment.TopStart).fillMaxHeight(0.62f).aspectRatio(1f))
                share(Modifier.align(Alignment.TopEnd).size(34.dp))
                Column(Modifier.align(Alignment.BottomStart)) {
                    Text(state.name, style = large, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(state.profile, style = small, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        } else {
            Row(
                Modifier.fillMaxSize().islandSnapshot(onSnapshot = onSnapshot).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                photo(Modifier.size(44.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(state.name, style = large, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(state.profile, style = small, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                share(Modifier.size(40.dp))
            }
        }
    }
}
