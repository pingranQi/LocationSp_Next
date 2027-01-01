package com.vincenthzr.locationspoofer.ui.screen.settings

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vincenthzr.locationspoofer.data.model.AppState
import com.vincenthzr.locationspoofer.ui.R
import com.vincenthzr.locationspoofer.ui.theme.AppColors
import com.vincenthzr.locationspoofer.ui.theme.HybridFootnote
import com.vincenthzr.locationspoofer.ui.theme.HybridGroupCard
import com.vincenthzr.locationspoofer.ui.theme.HybridInsetDivider
import com.vincenthzr.locationspoofer.ui.theme.HybridSectionHeader
import com.vincenthzr.locationspoofer.ui.theme.HybridSelectRow
import com.vincenthzr.locationspoofer.ui.theme.HybridTopBar
import com.vincenthzr.locationspoofer.ui.util.LauncherIconSwitcher
import com.vincenthzr.locationspoofer.utils.AppIconStyle
import com.vincenthzr.locationspoofer.utils.AppThemeMode
import com.vincenthzr.locationspoofer.viewmodel.MainViewModel
import com.vincenthzr.locationspoofer.viewmodel.selectAppIconStyle
import com.vincenthzr.locationspoofer.viewmodel.selectThemeMode

/**
 * 深浅色模式与桌面图标设置页（HyperOS / COUI 分组单选风格）。
 */
@Composable
fun ThemeSettingsScreen(
    viewModel: MainViewModel,
    uiState: AppState,
    isDark: Boolean = isSystemInDarkTheme(),
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background(isDark))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            HybridTopBar(
                title = stringResource(R.string.theme_mode_title),
                subtitle = stringResource(R.string.theme_mode_desc),
                isDark = isDark,
                backContentDescription = stringResource(R.string.back),
                onBack = onClose
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    HybridSectionHeader(title = stringResource(R.string.theme_mode_title))
                    HybridGroupCard(isDark = isDark) {
                        HybridSelectRow(
                            title = stringResource(R.string.theme_mode_system),
                            subtitle = stringResource(R.string.theme_mode_system_desc),
                            icon = Icons.Rounded.BrightnessAuto,
                            selected = uiState.themeMode == AppThemeMode.SYSTEM,
                            isDark = isDark,
                            onClick = { viewModel.selectThemeMode(AppThemeMode.SYSTEM) }
                        )
                        HybridInsetDivider(isDark = isDark, startIndent = 56.dp)
                        HybridSelectRow(
                            title = stringResource(R.string.theme_mode_light),
                            subtitle = stringResource(R.string.theme_mode_light_desc),
                            icon = Icons.Rounded.LightMode,
                            selected = uiState.themeMode == AppThemeMode.LIGHT,
                            isDark = isDark,
                            onClick = { viewModel.selectThemeMode(AppThemeMode.LIGHT) }
                        )
                        HybridInsetDivider(isDark = isDark, startIndent = 56.dp)
                        HybridSelectRow(
                            title = stringResource(R.string.theme_mode_dark),
                            subtitle = stringResource(R.string.theme_mode_dark_desc),
                            icon = Icons.Rounded.DarkMode,
                            selected = uiState.themeMode == AppThemeMode.DARK,
                            isDark = isDark,
                            onClick = { viewModel.selectThemeMode(AppThemeMode.DARK) }
                        )
                    }
                    HybridFootnote(text = stringResource(R.string.theme_mode_note))
                }

                Column {
                    HybridSectionHeader(title = stringResource(R.string.app_icon_title))
                    HybridGroupCard(isDark = isDark) {
                        HybridSelectRow(
                            title = stringResource(R.string.app_icon_light),
                            subtitle = stringResource(R.string.app_icon_light_desc),
                            icon = Icons.Rounded.LightMode,
                            selected = uiState.appIconStyle == AppIconStyle.LIGHT,
                            isDark = isDark,
                            onClick = {
                                viewModel.selectAppIconStyle(AppIconStyle.LIGHT)
                                val ok = LauncherIconSwitcher.apply(context, AppIconStyle.LIGHT)
                                Toast.makeText(
                                    context,
                                    context.getString(if (ok) R.string.app_icon_applied else R.string.app_icon_failed),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                        HybridInsetDivider(isDark = isDark, startIndent = 56.dp)
                        HybridSelectRow(
                            title = stringResource(R.string.app_icon_dark),
                            subtitle = stringResource(R.string.app_icon_dark_desc),
                            icon = Icons.Rounded.DarkMode,
                            selected = uiState.appIconStyle == AppIconStyle.DARK,
                            isDark = isDark,
                            onClick = {
                                viewModel.selectAppIconStyle(AppIconStyle.DARK)
                                val ok = LauncherIconSwitcher.apply(context, AppIconStyle.DARK)
                                Toast.makeText(
                                    context,
                                    context.getString(if (ok) R.string.app_icon_applied else R.string.app_icon_failed),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                    HybridFootnote(text = stringResource(R.string.app_icon_note))
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
