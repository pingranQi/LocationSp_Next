package com.vincenthzr.locationspoofer.ui.screen.settings

import androidx.activity.compose.BackHandler
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.vincenthzr.locationspoofer.data.model.AppState
import com.vincenthzr.locationspoofer.ui.R
import com.vincenthzr.locationspoofer.ui.screen.LANGUAGES
import com.vincenthzr.locationspoofer.ui.theme.AppColors
import com.vincenthzr.locationspoofer.ui.theme.HybridGroupCard
import com.vincenthzr.locationspoofer.ui.theme.HybridInsetDivider
import com.vincenthzr.locationspoofer.ui.theme.HybridSelectRow
import com.vincenthzr.locationspoofer.ui.theme.HybridTopBar
import com.vincenthzr.locationspoofer.viewmodel.MainViewModel
import com.vincenthzr.locationspoofer.viewmodel.getSavedLanguage
import com.vincenthzr.locationspoofer.viewmodel.selectLanguage

@Composable
fun LanguageSettingsScreen(
    viewModel: MainViewModel,
    uiState: AppState,
    isDark: Boolean = isSystemInDarkTheme(),
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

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
                title = stringResource(R.string.select_language),
                subtitle = stringResource(R.string.switch_language_desc),
                isDark = isDark,
                backContentDescription = stringResource(R.string.back),
                onBack = onClose
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                HybridGroupCard(isDark = isDark) {
                    val savedCode = viewModel.getSavedLanguage()
                    LANGUAGES.forEachIndexed { index, lang ->
                        val isSelected = savedCode == lang.code
                        HybridSelectRow(
                            title = lang.nativeName,
                            selected = isSelected,
                            isDark = isDark,
                            onClick = {
                                viewModel.selectLanguage(lang.code)
                                AppCompatDelegate.setApplicationLocales(
                                    LocaleListCompat.forLanguageTags(lang.code)
                                )
                            }
                        )
                        if (index < LANGUAGES.lastIndex) {
                            HybridInsetDivider(isDark = isDark, startIndent = 16.dp)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
