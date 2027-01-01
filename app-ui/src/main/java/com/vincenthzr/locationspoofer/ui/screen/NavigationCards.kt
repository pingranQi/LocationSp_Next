package com.vincenthzr.locationspoofer.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vincenthzr.locationspoofer.data.model.AppState
import com.vincenthzr.locationspoofer.ui.R
import com.vincenthzr.locationspoofer.ui.theme.AccentGreen
import com.vincenthzr.locationspoofer.ui.theme.AccentOrange
import com.vincenthzr.locationspoofer.ui.theme.AppColors
import com.vincenthzr.locationspoofer.ui.theme.HybridGroupCard
import com.vincenthzr.locationspoofer.ui.theme.HybridInsetDivider
import com.vincenthzr.locationspoofer.ui.theme.HybridListRow
import com.vincenthzr.locationspoofer.ui.theme.hybridClickable

@Composable
fun SectionHeader(icon: ImageVector, title: String, isDark: Boolean) {
    val textSecondary = AppColors.textSecondary(isDark)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Icon(icon, null, tint = textSecondary.copy(alpha = 0.85f), modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = textSecondary
        )
    }
}

@Composable
fun AppCoordinateConfigCard(isDark: Boolean, onClick: () -> Unit) {
    HybridGroupCard(isDark = isDark) {
        HybridListRow(
            title = stringResource(R.string.config_app_coordinate),
            subtitle = stringResource(R.string.config_app_coordinate_desc),
            icon = Icons.Rounded.Extension,
            iconTint = AppColors.primary(isDark),
            useSoftIconBadge = true,
            isDark = isDark,
            onClick = onClick
        )
    }
}

@Composable
fun SystemHookAppsConfigCard(uiState: AppState, isDark: Boolean, onClick: () -> Unit) {
    val primary = AppColors.primary(isDark)
    val statusDesc = when {
        uiState.isSystemHookGlobalMode -> stringResource(R.string.system_hook_global_mode_title)
        uiState.systemHookPackages.isNotEmpty() ->
            stringResource(R.string.selected_count_format, uiState.systemHookPackages.size)
        else -> stringResource(R.string.system_hook_apps_card_desc)
    }
    HybridGroupCard(isDark = isDark) {
        HybridListRow(
            title = stringResource(R.string.system_hook_apps_title),
            subtitle = statusDesc,
            subtitleColor = if (uiState.isSystemHookGlobalMode) primary else null,
            icon = Icons.Rounded.Shield,
            iconTint = if (uiState.isSystemHookGlobalMode) primary else AccentOrange,
            useSoftIconBadge = true,
            statusDotColor = if (uiState.isSystemHookGlobalMode) primary else null,
            isDark = isDark,
            onClick = onClick
        )
    }
}

@Composable
fun ScannerMapCard(
    isDark: Boolean,
    uiState: AppState,
    onClick: () -> Unit
) {
    val statusText = if (uiState.isContinuousScanning) {
        stringResource(R.string.scanning_reference_points, uiState.environmentRecordCount)
    } else {
        stringResource(R.string.view_heatmap_start_scan)
    }
    HybridGroupCard(isDark = isDark) {
        HybridListRow(
            title = stringResource(R.string.env_map_scan),
            subtitle = statusText,
            icon = Icons.Rounded.Map,
            iconTint = if (uiState.isContinuousScanning) AccentGreen else AppColors.primary(isDark),
            useSoftIconBadge = true,
            statusDotColor = if (uiState.isContinuousScanning) AccentGreen else null,
            isDark = isDark,
            onClick = onClick
        )
    }
}

@Composable
fun ManageDataCard(isDark: Boolean, onClick: () -> Unit) {
    HybridGroupCard(isDark = isDark) {
        HybridListRow(
            title = stringResource(R.string.title_manage_data),
            subtitle = stringResource(R.string.manage_collected_data_desc),
            icon = Icons.Rounded.FolderShared,
            iconTint = AccentOrange,
            useSoftIconBadge = true,
            isDark = isDark,
            onClick = onClick
        )
    }
}

@Composable
fun ImportExportDataCard(isDark: Boolean, onImportClick: () -> Unit, onExportClick: () -> Unit) {
    val primary = AppColors.primary(isDark)
    HybridGroupCard(isDark = isDark) {
        HybridListRow(
            title = stringResource(R.string.import_data),
            subtitle = stringResource(R.string.env_data_sharing_desc),
            icon = Icons.Rounded.Download,
            iconTint = primary,
            useSoftIconBadge = true,
            isDark = isDark,
            onClick = onImportClick
        )
        HybridInsetDivider(isDark = isDark, startIndent = 60.dp)
        HybridListRow(
            title = stringResource(R.string.export_data),
            icon = Icons.Rounded.Upload,
            iconTint = primary,
            useSoftIconBadge = true,
            isDark = isDark,
            onClick = onExportClick
        )
    }
}

@Composable
fun FooterLinks(isDark: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val uriHandler = LocalUriHandler.current
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(AppColors.cardBackground(isDark))
                .border(0.5.dp, AppColors.cardBorder(isDark), CircleShape)
                .hybridClickable(isDark = isDark) {
                    uriHandler.openUri("https://github.com/ZenQing-Tao/LocationSp_Next")
                }
                .padding(horizontal = 16.dp, vertical = 9.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_github),
                    contentDescription = stringResource(R.string.brand_github),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.brand_github),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun TrajectoryRecordCard(
    isDark: Boolean,
    isRecording: Boolean,
    onClick: () -> Unit
) {
    HybridGroupCard(isDark = isDark) {
        HybridListRow(
            title = stringResource(R.string.trajectory_feature_title),
            subtitle = if (isRecording) stringResource(R.string.trajectory_feature_recording)
            else stringResource(R.string.trajectory_feature_desc),
            subtitleColor = if (isRecording) AccentGreen else null,
            icon = Icons.Rounded.Route,
            iconTint = if (isRecording) AccentGreen else AppColors.primary(isDark),
            useSoftIconBadge = true,
            statusDotColor = if (isRecording) AccentGreen else null,
            isDark = isDark,
            onClick = onClick
        )
    }
}
