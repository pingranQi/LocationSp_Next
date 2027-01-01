package com.vincenthzr.locationspoofer.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vincenthzr.locationspoofer.data.model.AppState
import com.vincenthzr.locationspoofer.ui.R
import com.vincenthzr.locationspoofer.ui.theme.AppColors
import com.vincenthzr.locationspoofer.ui.theme.HybridGroupCard
import com.vincenthzr.locationspoofer.ui.theme.HybridListRow
import com.vincenthzr.locationspoofer.viewmodel.MainViewModel
import com.vincenthzr.locationspoofer.viewmodel.stopSpoofing

@Composable
fun ActionButtons(
    viewModel: MainViewModel,
    uiState: AppState,
    onOpenMap: () -> Unit,
    onStartFixedSpoofing: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (uiState.isSpoofingActive) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(260),
        label = "action_btn_color"
    )

    if (uiState.isSpoofingActive) {
        Button(
            onClick = { viewModel.stopSpoofing() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = MaterialTheme.colorScheme.onError
            )
        ) {
            Icon(Icons.Rounded.Stop, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(R.string.stop_simulation),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    } else {
        Button(
            onClick = onStartFixedSpoofing,
            enabled = !uiState.isSavingConfig,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            if (uiState.isSavingConfig) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(R.string.starting_ellipsis),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            } else {
                Icon(Icons.Rounded.MyLocation, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(7.dp))
                Text(
                    stringResource(R.string.fixed_simulation),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun UpdateCheckCard(
    isDark: Boolean,
    hasNewVersion: Boolean = false,
    newVersionName: String? = null,
    onCheckClick: () -> Unit
) {
    val cleanNewVersion = remember(newVersionName) {
        newVersionName?.trim()?.removePrefix("v")?.removePrefix("V")
    }
    val highlightColor = MaterialTheme.colorScheme.error
    val primaryColor = AppColors.primary(isDark)

    HybridGroupCard(isDark = isDark) {
        HybridListRow(
            title = stringResource(R.string.check_updates),
            subtitle = if (hasNewVersion && cleanNewVersion != null) {
                stringResource(R.string.new_version_available_badge, cleanNewVersion)
            } else {
                stringResource(R.string.check_updates_desc)
            },
            subtitleColor = if (hasNewVersion) highlightColor else null,
            icon = Icons.Rounded.SystemUpdateAlt,
            iconTint = if (hasNewVersion) highlightColor else primaryColor,
            useSoftIconBadge = hasNewVersion,
            trailingText = if (hasNewVersion && cleanNewVersion != null) {
                "v$cleanNewVersion"
            } else {
                stringResource(R.string.update_status_latest)
            },
            trailingTextColor = if (hasNewVersion) highlightColor else null,
            statusDotColor = if (hasNewVersion) highlightColor else null,
            isDark = isDark,
            onClick = onCheckClick
        )
    }
}
