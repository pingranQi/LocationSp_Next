package com.vincenthzr.locationspoofer.ui.screen.tabs

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vincenthzr.locationspoofer.data.model.AppState
import com.vincenthzr.locationspoofer.data.model.ImportExportCounts
import com.vincenthzr.locationspoofer.data.model.ImportExportSelection
import com.vincenthzr.locationspoofer.ui.BuildConfig
import com.vincenthzr.locationspoofer.ui.R
import com.vincenthzr.locationspoofer.ui.components.ImportExportSelectionDialog
import com.vincenthzr.locationspoofer.ui.theme.AccentGreen
import com.vincenthzr.locationspoofer.ui.theme.AccentOrange
import com.vincenthzr.locationspoofer.ui.theme.AppColors
import com.vincenthzr.locationspoofer.ui.theme.HybridGroupCard
import com.vincenthzr.locationspoofer.ui.theme.HybridInsetDivider
import com.vincenthzr.locationspoofer.ui.theme.HybridLargeHeader
import com.vincenthzr.locationspoofer.ui.theme.HybridListRow
import com.vincenthzr.locationspoofer.ui.theme.HybridSectionHeader
import com.vincenthzr.locationspoofer.utils.AppThemeMode
import com.vincenthzr.locationspoofer.viewmodel.MainViewModel
import com.vincenthzr.locationspoofer.viewmodel.applyImportPackage
import com.vincenthzr.locationspoofer.viewmodel.collectExportCounts
import com.vincenthzr.locationspoofer.viewmodel.exportEnvironmentData
import com.vincenthzr.locationspoofer.viewmodel.parseImportPackage

@Composable
fun FeaturesTab(
    viewModel: MainViewModel,
    uiState: AppState,
    tabBarHeight: Dp = 90.dp,
    onNavigateToCoordinate: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToManageData: () -> Unit,
    onNavigateToSystemHookApps: () -> Unit,
    onNavigateToTrajectory: () -> Unit
) {
    val isDark = AppThemeMode.resolveIsDark(uiState.themeMode, isSystemInDarkTheme())
    val primaryAccent = AppColors.primary(isDark)
    val context = LocalContext.current

    // 导出：先让用户选内容，再拉起系统选择器（SAF 必须在拉起前就知道要写什么）
    var exportCounts by remember { mutableStateOf<ImportExportCounts?>(null) }
    var exportSelection by remember { mutableStateOf(ImportExportSelection()) }
    // 导入：先解析出文件里有什么，再让用户勾选要应用的部分
    var pendingImportPackage by remember {
        mutableStateOf<com.vincenthzr.locationspoofer.data.db.LocationSpooferDataPackage?>(null)
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let {
            viewModel.exportEnvironmentData(it, exportSelection) { success ->
                Toast.makeText(
                    context,
                    context.getString(if (success) R.string.export_success else R.string.export_failed),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            viewModel.parseImportPackage(it) { pkg ->
                if (pkg == null) {
                    Toast.makeText(
                        context,
                        context.getString(R.string.import_parse_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    pendingImportPackage = pkg
                }
            }
        }
    }

    exportCounts?.let { counts ->
        ImportExportSelectionDialog(
            isExport = true,
            counts = counts,
            onConfirm = { selection ->
                exportSelection = selection
                exportCounts = null
                val stamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.US)
                    .format(java.util.Date())
                exportLauncher.launch("environment_data_$stamp.json")
            },
            onDismiss = { exportCounts = null }
        )
    }

    pendingImportPackage?.let { pkg ->
        ImportExportSelectionDialog(
            isExport = false,
            counts = ImportExportCounts(
                locations = pkg.locations.size + pkg.collectionRoutes.size,
                savedLocations = pkg.savedLocations.size,
                savedRoutes = pkg.savedRoutes.size,
                appCoordinateSystems = pkg.appCoordinateSystems.size,
                settings = if (pkg.settings != null) 1 else 0,
                gaitTemplate = if (pkg.gait?.gaitTemplate?.isNotEmpty() == true) 1 else 0,
                apiKeys = if (pkg.apiKeys != null) 1 else 0
            ),
            onConfirm = { selection ->
                pendingImportPackage = null
                viewModel.applyImportPackage(pkg, selection) {
                    Toast.makeText(
                        context,
                        context.getString(R.string.import_merge_success),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onDismiss = { pendingImportPackage = null }
        )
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
            item {
                HybridLargeHeader(
                    title = stringResource(R.string.features_tab_title),
                    subtitle = stringResource(R.string.features_tab_desc),
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(top = 6.dp, bottom = 2.dp)
                )
            }

            // 分组一：环境数据
            item {
                Column {
                    HybridSectionHeader(title = stringResource(R.string.features_group_env))
                    HybridGroupCard(isDark = isDark) {
                        val scanStatus = if (uiState.isContinuousScanning) {
                            stringResource(
                                R.string.scanning_reference_points,
                                uiState.environmentRecordCount
                            )
                        } else {
                            stringResource(R.string.view_heatmap_start_scan)
                        }
                        HybridListRow(
                            title = stringResource(R.string.env_map_scan),
                            subtitle = scanStatus,
                            icon = Icons.Rounded.Map,
                            iconTint = if (uiState.isContinuousScanning) AccentGreen else primaryAccent,
                            useSoftIconBadge = true,
                            statusDotColor = if (uiState.isContinuousScanning) AccentGreen else null,
                            isDark = isDark,
                            onClick = onNavigateToScanner
                        )
                        HybridInsetDivider(isDark = isDark, startIndent = 60.dp)
                        HybridListRow(
                            title = stringResource(R.string.title_manage_data),
                            subtitle = stringResource(R.string.manage_collected_data_desc),
                            icon = Icons.Rounded.FolderShared,
                            iconTint = AccentOrange,
                            useSoftIconBadge = true,
                            isDark = isDark,
                            onClick = onNavigateToManageData
                        )
                    }
                }
            }

            // 分组二：定位与轨迹
            item {
                Column {
                    HybridSectionHeader(title = stringResource(R.string.features_group_simulation))
                    HybridGroupCard(isDark = isDark) {
                        HybridListRow(
                            title = stringResource(R.string.config_app_coordinate),
                            subtitle = stringResource(R.string.config_app_coordinate_desc),
                            icon = Icons.Rounded.Extension,
                            iconTint = primaryAccent,
                            useSoftIconBadge = true,
                            isDark = isDark,
                            onClick = onNavigateToCoordinate
                        )
                        if (BuildConfig.GLOBAL_SCHEME) {
                            HybridInsetDivider(isDark = isDark, startIndent = 60.dp)
                            val hookDesc = when {
                                uiState.isSystemHookGlobalMode ->
                                    stringResource(R.string.system_hook_global_mode_title)
                                uiState.systemHookPackages.isNotEmpty() ->
                                    stringResource(R.string.selected_count_format, uiState.systemHookPackages.size)
                                else ->
                                    stringResource(R.string.system_hook_apps_card_desc)
                            }
                            HybridListRow(
                                title = stringResource(R.string.system_hook_apps_title),
                                subtitle = hookDesc,
                                subtitleColor = if (uiState.isSystemHookGlobalMode) primaryAccent else null,
                                icon = Icons.Rounded.Shield,
                                iconTint = if (uiState.isSystemHookGlobalMode) primaryAccent else AccentOrange,
                                useSoftIconBadge = true,
                                statusDotColor = if (uiState.isSystemHookGlobalMode) primaryAccent else null,
                                isDark = isDark,
                                onClick = onNavigateToSystemHookApps
                            )
                        }
                        HybridInsetDivider(isDark = isDark, startIndent = 60.dp)
                        HybridListRow(
                            title = stringResource(R.string.trajectory_feature_title),
                            subtitle = if (uiState.isTrajectoryRecording) {
                                stringResource(R.string.trajectory_feature_recording)
                            } else {
                                stringResource(R.string.trajectory_feature_desc)
                            },
                            subtitleColor = if (uiState.isTrajectoryRecording) AccentGreen else null,
                            icon = Icons.Rounded.Route,
                            iconTint = if (uiState.isTrajectoryRecording) AccentGreen else primaryAccent,
                            useSoftIconBadge = true,
                            statusDotColor = if (uiState.isTrajectoryRecording) AccentGreen else null,
                            isDark = isDark,
                            onClick = onNavigateToTrajectory
                        )
                    }
                }
            }

            // 分组三：备份与迁移
            item {
                Column {
                    HybridSectionHeader(title = stringResource(R.string.features_group_backup))
                    HybridGroupCard(isDark = isDark) {
                        HybridListRow(
                            title = stringResource(R.string.import_data),
                            subtitle = stringResource(R.string.env_data_sharing_desc),
                            icon = Icons.Rounded.Download,
                            iconTint = primaryAccent,
                            useSoftIconBadge = true,
                            isDark = isDark,
                            onClick = {
                                importLauncher.launch(arrayOf("application/json", "*/*"))
                            }
                        )
                        HybridInsetDivider(isDark = isDark, startIndent = 60.dp)
                        HybridListRow(
                            title = stringResource(R.string.export_data),
                            icon = Icons.Rounded.Upload,
                            iconTint = primaryAccent,
                            useSoftIconBadge = true,
                            isDark = isDark,
                            onClick = {
                                viewModel.collectExportCounts { counts -> exportCounts = counts }
                            }
                        )
                    }
                }
            }
        }
    }
}
