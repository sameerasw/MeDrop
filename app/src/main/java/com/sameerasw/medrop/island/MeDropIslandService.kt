package com.sameerasw.medrop.island

import android.content.SharedPreferences
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.sameerasw.island.sdk.HostInfo
import com.sameerasw.island.sdk.IslandCardShape
import com.sameerasw.island.sdk.IslandHostHandle
import com.sameerasw.island.sdk.IslandSurfaceKey
import com.sameerasw.island.sdk.compose.ComposeIslandProviderService
import com.sameerasw.medrop.data.repository.MeDropRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MeDropIslandService : ComposeIslandProviderService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val changes = MutableStateFlow(0)
    private val state = MutableStateFlow<MeDropIslandState?>(null)
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> changes.update { it + 1 } }
    private val repository by lazy { MeDropRepository(applicationContext) }
    private var publisher: Job? = null

    override fun onCreate() {
        super.onCreate()
        repository.registerChangeListener(listener)
    }

    override fun onDestroy() {
        repository.unregisterChangeListener(listener)
        scope.cancel()
        super.onDestroy()
    }

    override fun onAttached(host: IslandHostHandle, info: HostInfo) {
        publisher?.cancel()
        publisher = scope.launch {
            changes.collectLatest {
                val next = withContext(Dispatchers.IO) { MeDropIslandState.read(applicationContext) }
                state.value = next
                val content = MeDropIslandPayload.build(applicationContext, next, info.supportsCardShapes)
                host.publish(content.payload, content.assets)
            }
        }
    }

    override fun onHostDetached() {
        publisher?.cancel()
        publisher = null
        super.onHostDetached()
    }

    override fun onOptionChanged(key: String, checked: Boolean) {
        if (key == MeDropIslandPayload.OPTION_ICON) repository.setIslandIconShown(checked)
    }

    override fun hasExpandedContent(itemKey: String): Boolean = IslandSurfaceKey.isCard(itemKey)

    @Composable
    override fun ExpandedContent(itemKey: String) {
        val current by state.collectAsState()
        current?.let {
            MeDropIslandCard(
                state = it,
                host = hostInfoState.value,
                square = IslandSurfaceKey.cardShape(itemKey) == IslandCardShape.SQUARE,
                dynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
                onSnapshot = { bitmap -> host?.snapshot(itemKey, bitmap) },
            )
        }
    }
}
