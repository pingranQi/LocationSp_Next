package com.vincenthzr.locationspoofer.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.vincenthzr.locationspoofer.data.model.SavedLocation
import com.vincenthzr.locationspoofer.data.repository.LocationRepository
import com.vincenthzr.locationspoofer.data.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * 供 Tasker/MacroDroid 等自动化 App 通过发送广播控制模拟定位：
 * - com.vincenthzr.locationspoofer.START
 *     - 附带 string extra "favorite_name"：按名称匹配收藏点（推荐，增删排序不失效）
 *     - 或附带 int extra "favorite"：按收藏列表索引匹配（从 0 开始，兼容旧版自动化）
 * - com.vincenthzr.locationspoofer.STOP
 * - com.vincenthzr.locationspoofer.TOGGLE（可选附带 favorite_name / favorite，未开启时按指定收藏点启动，已开启时停止）
 * 仅允许从用户已保存的收藏点中选取启动，不接受外部传入的任意坐标。
 */
class SpoofingControlReceiver : BroadcastReceiver(), KoinComponent {
    private val locationRepository: LocationRepository by inject()
    private val settingsRepository: SettingsRepository by inject()

    companion object {
        private const val TAG = "SpoofingControlReceiver"
        private const val COMMAND_TIMEOUT_MS = 8_000L
        const val ACTION_START = "com.vincenthzr.locationspoofer.START"
        const val ACTION_STOP = "com.vincenthzr.locationspoofer.STOP"
        const val ACTION_TOGGLE = "com.vincenthzr.locationspoofer.TOGGLE"
        const val EXTRA_FAVORITE = "favorite"
        const val EXTRA_FAVORITE_NAME = "favorite_name"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val completed = withTimeoutOrNull(COMMAND_TIMEOUT_MS) {
                    when (action) {
                        ACTION_START -> handleStart(context, intent)
                        ACTION_STOP -> handleStop(context)
                        ACTION_TOGGLE -> {
                            if (settingsRepository.isSpoofingActive) {
                                handleStop(context)
                            } else {
                                handleStart(context, intent)
                            }
                        }
                    }
                    true
                }
                if (completed == null) {
                    Log.w(TAG, "Broadcast action=$action timed out after ${COMMAND_TIMEOUT_MS}ms")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to handle broadcast action=$action", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun resolveFavorite(intent: Intent): SavedLocation? {
        val favorites = settingsRepository.getSavedLocations()
        if (favorites.isEmpty()) return null

        val targetName = intent.getStringExtra(EXTRA_FAVORITE_NAME)?.trim()
        if (!targetName.isNullOrEmpty()) {
            favorites.firstOrNull { it.name.trim() == targetName }?.let { return it }
            favorites.firstOrNull { it.name.trim().equals(targetName, ignoreCase = true) }?.let { return it }
            Log.w(TAG, "Saved location not found for name=$targetName")
            return null
        }

        val index = intent.getIntExtra(EXTRA_FAVORITE, -1)
        val matched = favorites.getOrNull(index)
        if (matched == null) {
            Log.w(TAG, "Saved location index out of range: index=$index, size=${favorites.size}")
        }
        return matched
    }

    private suspend fun handleStart(context: Context, intent: Intent) {
        val loc = resolveFavorite(intent) ?: return

        val now = System.currentTimeMillis()
        locationRepository.startSpoofing(
            context, loc.lat, loc.lng,
            "STILL", 0f, now,
            emptyList(), false,
            settingsRepository.getAppCoordinateSystems(),
            loc.wifiJson, loc.cellJson, loc.bluetoothJson,
            settingsRepository.mockWifi, settingsRepository.mockCell, settingsRepository.mockBluetooth,
            settingsRepository.enableJitter
        )
        settingsRepository.isSpoofingActive = true
        settingsRepository.lastSpoofedLat = loc.lat.toString()
        settingsRepository.lastSpoofedLng = loc.lng.toString()
    }

    private suspend fun handleStop(context: Context) {
        settingsRepository.isSpoofingActive = false
        locationRepository.stopSpoofing(context)
    }
}
