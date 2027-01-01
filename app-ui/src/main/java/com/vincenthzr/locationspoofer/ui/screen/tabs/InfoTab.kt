package com.vincenthzr.locationspoofer.ui.screen.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.vincenthzr.locationspoofer.data.model.AppState
import com.vincenthzr.locationspoofer.data.model.MapEngine
import com.vincenthzr.locationspoofer.progress.AdaptationProgress
import com.vincenthzr.locationspoofer.progress.AdaptationProgressSource
import com.vincenthzr.locationspoofer.ui.BuildConfig
import com.vincenthzr.locationspoofer.ui.R
import com.vincenthzr.locationspoofer.ui.screen.FooterLinks
import com.vincenthzr.locationspoofer.ui.screen.LANGUAGES
import com.vincenthzr.locationspoofer.ui.screen.UpdateCheckCard
import com.vincenthzr.locationspoofer.ui.screen.isNewerVersion
import com.vincenthzr.locationspoofer.ui.theme.AccentGreen
import com.vincenthzr.locationspoofer.ui.theme.AccentOrange
import com.vincenthzr.locationspoofer.ui.theme.AppColors
import com.vincenthzr.locationspoofer.ui.theme.HybridGroupCard
import com.vincenthzr.locationspoofer.ui.theme.HybridInsetDivider
import com.vincenthzr.locationspoofer.ui.theme.HybridListRow
import com.vincenthzr.locationspoofer.ui.theme.HybridSectionHeader
import com.vincenthzr.locationspoofer.utils.AppThemeMode
import com.vincenthzr.locationspoofer.vendor.VendorProfile
import com.vincenthzr.locationspoofer.viewmodel.MainViewModel
import com.vincenthzr.locationspoofer.viewmodel.UpdateUiState
import com.vincenthzr.locationspoofer.viewmodel.getSavedLanguage

@Composable
fun InfoTab(
    viewModel: MainViewModel,
    uiState: AppState,
    updateUiState: UpdateUiState? = null,
    tabBarHeight: Dp = 90.dp,
    onNavigateToUpdate: () -> Unit = {},
    onNavigateToLanguage: () -> Unit = {},
    onNavigateToTheme: () -> Unit = {},
    onNavigateToMapEngine: () -> Unit = {},
    onNavigateToSignatureAuth: () -> Unit = {},
    onNavigateToRootDiagnostics: () -> Unit = {},
    onNavigateToVendorScheme: () -> Unit = {},
    onNavigateToMotionRealism: () -> Unit = {},
    onNavigateToBackgroundKeepAlive: () -> Unit = {},
    onNavigateToEnvTokens: () -> Unit = {}
) {
    val isDark = AppThemeMode.resolveIsDark(uiState.themeMode, isSystemInDarkTheme())
    val primaryAccent = AppColors.primary(isDark)

    val currentVersion = BuildConfig.VERSION_NAME
    val targetReleases = remember(updateUiState?.releases, uiState.checkBetaUpdates) {
        val list = updateUiState?.releases ?: emptyList()
        if (uiState.checkBetaUpdates) list else list.filter { !it.isPrerelease }
    }
    val latestRelease = targetReleases.firstOrNull()
    val hasNewVersion = remember(targetReleases) {
        latestRelease != null && isNewerVersion(latestRelease.versionName, currentVersion)
    }

    val defaultLangText = stringResource(R.string.default_language)
    val savedLangCode = viewModel.getSavedLanguage()
    val currentLangName = remember(savedLangCode, defaultLangText) {
        LANGUAGES.firstOrNull { it.code == savedLangCode }?.nativeName ?: defaultLangText
    }

    val currentThemeName = when (uiState.themeMode) {
        AppThemeMode.LIGHT -> stringResource(R.string.theme_mode_light)
        AppThemeMode.DARK -> stringResource(R.string.theme_mode_dark)
        else -> stringResource(R.string.theme_mode_system)
    }

    // 本机在适配进度表里的状态（只读本地缓存 / 内置文档，不联网）
    val progressContext = LocalContext.current
    val statusVerified = stringResource(R.string.progress_status_verified)
    val statusPartial = stringResource(R.string.progress_status_partial)
    val statusBroken = stringResource(R.string.progress_status_broken)
    val statusUnverified = stringResource(R.string.progress_status_unverified)
    val adaptationStatus = remember {
        if (!BuildConfig.GLOBAL_SCHEME) return@remember null
        val markdown = AdaptationProgressSource(progressContext).local().markdown
        val family = VendorProfile.current.family
        when (AdaptationProgress.findGlobalSystem(markdown, family.progressKeywords)?.status) {
            AdaptationProgress.Status.VERIFIED -> statusVerified to AccentGreen
            AdaptationProgress.Status.PARTIAL -> statusPartial to AccentOrange
            AdaptationProgress.Status.BROKEN -> statusBroken to com.vincenthzr.locationspoofer.ui.theme.ErrorRed
            else -> statusUnverified to null
        }
    }

    val realismLevelNames = listOf(
        stringResource(R.string.realism_level_off),
        stringResource(R.string.realism_level_low),
        stringResource(R.string.realism_level_medium),
        stringResource(R.string.realism_level_high)
    )
    val currentRealismLevelName = realismLevelNames.getOrNull(uiState.realismLevel) ?: realismLevelNames[2]

    val autoText = stringResource(R.string.map_engine_auto)
    val osmText = stringResource(R.string.engine_osm_short)
    val amapText = stringResource(R.string.map_engine_amap)
    val baiduText = stringResource(R.string.map_engine_baidu)
    val googleText = stringResource(R.string.map_engine_google)
    val currentEngineName = remember(uiState.mapEngine, autoText, osmText, amapText, baiduText, googleText) {
        when (uiState.mapEngine) {
            MapEngine.AUTO -> autoText
            MapEngine.OSM -> osmText
            MapEngine.AMAP -> amapText
            MapEngine.BAIDU -> baiduText
            MapEngine.GOOGLE -> googleText
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background(isDark))
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = tabBarHeight + 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 顶部品牌识别区：干净留白 + 克制版本号胶囊
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 20.dp, bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(
                                width = 0.5.dp,
                                color = AppColors.cardBorder(isDark),
                                shape = RoundedCornerShape(18.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                android.widget.ImageView(ctx).apply {
                                    scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                                    try {
                                        val icon = ctx.packageManager.getApplicationIcon(ctx.packageName)
                                        setImageDrawable(icon)
                                    } catch (_: Exception) {
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.app_slogan),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(AppColors.cardBackground(isDark))
                            .border(
                                width = 0.5.dp,
                                color = AppColors.cardBorder(isDark),
                                shape = RoundedCornerShape(999.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "v$currentVersion",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                UpdateCheckCard(
                    isDark = isDark,
                    hasNewVersion = hasNewVersion,
                    newVersionName = if (hasNewVersion) latestRelease?.versionName else null,
                    onCheckClick = onNavigateToUpdate
                )
            }

            // 分组一：显示与地图
            item {
                Column {
                    HybridSectionHeader(title = stringResource(R.string.settings_group_appearance))
                    HybridGroupCard(isDark = isDark) {
                        HybridListRow(
                            title = stringResource(R.string.select_language),
                            icon = Icons.Rounded.Language,
                            iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                            trailingText = currentLangName,
                            isDark = isDark,
                            onClick = onNavigateToLanguage
                        )
                        HybridInsetDivider(isDark = isDark, startIndent = 56.dp)
                        HybridListRow(
                            title = stringResource(R.string.theme_mode_title),
                            icon = Icons.Rounded.DarkMode,
                            iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                            trailingText = currentThemeName,
                            isDark = isDark,
                            onClick = onNavigateToTheme
                        )
                        HybridInsetDivider(isDark = isDark, startIndent = 56.dp)
                        HybridListRow(
                            title = stringResource(R.string.map_config),
                            icon = Icons.Rounded.Map,
                            iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                            trailingText = currentEngineName,
                            isDark = isDark,
                            onClick = onNavigateToMapEngine
                        )
                    }
                }
            }

            // 分组二：模拟与环境
            item {
                Column {
                    HybridSectionHeader(title = stringResource(R.string.settings_group_simulation))
                    HybridGroupCard(isDark = isDark) {
                        HybridListRow(
                            title = stringResource(R.string.motion_realism_title),
                            icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                            trailingText = currentRealismLevelName,
                            isDark = isDark,
                            onClick = onNavigateToMotionRealism
                        )
                        HybridInsetDivider(isDark = isDark, startIndent = 56.dp)
                        HybridListRow(
                            title = stringResource(R.string.env_and_signature),
                            icon = Icons.Rounded.Security,
                            iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                            isDark = isDark,
                            onClick = onNavigateToSignatureAuth
                        )
                        HybridInsetDivider(isDark = isDark, startIndent = 56.dp)
                        HybridListRow(
                            title = stringResource(R.string.env_datasource_tokens_title),
                            icon = Icons.Rounded.VpnKey,
                            iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                            isDark = isDark,
                            onClick = onNavigateToEnvTokens
                        )
                    }
                }
            }

            // 分组三：系统与诊断
            item {
                Column {
                    HybridSectionHeader(title = stringResource(R.string.settings_group_system))
                    HybridGroupCard(isDark = isDark) {
                        HybridListRow(
                            title = stringResource(R.string.root_solution_title),
                            icon = Icons.Rounded.Shield,
                            iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                            isDark = isDark,
                            onClick = onNavigateToRootDiagnostics
                        )
                        HybridInsetDivider(isDark = isDark, startIndent = 56.dp)
                        HybridListRow(
                            title = stringResource(R.string.system_adaptation_title),
                            icon = Icons.Rounded.Devices,
                            iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                            trailingText = adaptationStatus?.first,
                            statusDotColor = adaptationStatus?.second,
                            isDark = isDark,
                            onClick = onNavigateToVendorScheme
                        )
                        HybridInsetDivider(isDark = isDark, startIndent = 56.dp)
                        HybridListRow(
                            title = stringResource(R.string.background_keep_alive_title),
                            icon = Icons.Rounded.BatteryChargingFull,
                            iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                            isDark = isDark,
                            onClick = onNavigateToBackgroundKeepAlive
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                FooterLinks(isDark = isDark)
            }
        }
    }
}
