package com.sameerasw.medrop.island

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.core.graphics.scale
import com.google.gson.Gson
import com.sameerasw.medrop.R
import com.sameerasw.medrop.data.repository.MeDropRepository
import com.sameerasw.medrop.domain.model.MeDropProfileType
import com.sameerasw.medrop.domain.model.MeDropSettings
import com.sameerasw.medrop.utils.DynamicShortcutManager

private const val PHOTO_PX = 192

data class MeDropIslandState(
    val name: String,
    val profile: String,
    val photo: Bitmap?,
    val showIcon: Boolean,
) {
    companion object {
        fun read(context: Context): MeDropIslandState? {
            val repository = MeDropRepository(context)
            val json = repository.getMeDropSettingsJson() ?: return null
            val settings = runCatching { Gson().fromJson(json, MeDropSettings::class.java) }.getOrNull() ?: return null
            if (settings.contact == null) return null
            val type = settings.activeProfileType
            val profile = context.getString(
                when (type) {
                    MeDropProfileType.CONTACT -> R.string.feat_medrop_profile_contact
                    MeDropProfileType.PROFESSIONAL -> R.string.feat_medrop_profile_professional
                    MeDropProfileType.CUSTOM -> R.string.feat_medrop_profile_custom
                },
            )
            return MeDropIslandState(
                name = settings.getEffectiveDisplayName(type).ifBlank { profile },
                profile = profile,
                photo = loadPhoto(context, settings.getEffectivePhotoUri(type)),
                showIcon = repository.isIslandIconShown(),
            )
        }

        private fun loadPhoto(context: Context, source: String?): Bitmap? = runCatching {
            val bitmap = when {
                source.isNullOrBlank() -> null
                source.startsWith("content://") || source.startsWith("file://") ->
                    context.contentResolver.openInputStream(Uri.parse(source))?.use(BitmapFactory::decodeStream)
                source.length > 100 -> Base64.decode(source, Base64.DEFAULT).let { BitmapFactory.decodeByteArray(it, 0, it.size) }
                else -> null
            }
            bitmap?.let { DynamicShortcutManager.getCircularBitmap(it).scale(PHOTO_PX, PHOTO_PX) }
        }.getOrNull()
    }
}
