package com.fpt.healthtracker.feature.settings.presentation

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.settings.domain.model.AppLanguage
import com.fpt.healthtracker.feature.settings.domain.model.ColorPalette
import com.fpt.healthtracker.feature.settings.domain.model.ThemeMode

@Composable
fun SettingsScreenRoute(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context.findActivity()
    var recreateAfterPermission by remember {
        mutableStateOf(false)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        if (recreateAfterPermission) {
            activity?.recreate()
        }
        recreateAfterPermission = false
    }

    LaunchedEffect(viewModel, activity) {
        viewModel.effects.collect { effect ->
            val needsPermission =
                effect.requestNotificationPermission &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED

            if (needsPermission) {
                recreateAfterPermission = effect.languageChanged
                permissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            } else if (effect.languageChanged) {
                activity?.recreate()
            }
        }
    }

    SettingsScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack
    )
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit,
    onBack: () -> Unit
) {
    if (state.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector =
                            Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back)
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(
                            R.string.settings_new_subtitle
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            SettingsCard(
                title = stringResource(R.string.settings_language),
                icon = Icons.Default.Language
            ) {
                ChoiceRow(
                    title = stringResource(
                        R.string.language_vietnamese
                    ),
                    selected =
                        state.language == AppLanguage.VIETNAMESE,
                    onClick = {
                        onEvent(
                            SettingsUiEvent.LanguageChanged(
                                AppLanguage.VIETNAMESE
                            )
                        )
                    }
                )
                ChoiceRow(
                    title = stringResource(R.string.language_english),
                    selected = state.language == AppLanguage.ENGLISH,
                    onClick = {
                        onEvent(
                            SettingsUiEvent.LanguageChanged(
                                AppLanguage.ENGLISH
                            )
                        )
                    }
                )
            }
        }

        item {
            SettingsCard(
                title = stringResource(R.string.appearance_settings),
                icon = Icons.Default.Palette
            ) {
                Text(
                    text = stringResource(R.string.brightness),
                    fontWeight = FontWeight.Medium
                )
                ThemeMode.entries.forEach { mode ->
                    ChoiceRow(
                        title = stringResource(themeModeLabel(mode)),
                        selected = state.themeMode == mode,
                        onClick = {
                            onEvent(
                                SettingsUiEvent.ThemeModeChanged(mode)
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.color_palette),
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))

                ColorPalette.entries.forEach { palette ->
                    ColorChoiceRow(
                        palette = palette,
                        selected = state.colorPalette == palette,
                        onClick = {
                            onEvent(
                                SettingsUiEvent.ColorPaletteChanged(
                                    palette
                                )
                            )
                        }
                    )
                }
            }
        }

        item {
            SettingsCard(
                title = stringResource(R.string.diary_reminders),
                icon = Icons.Default.Notifications
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(
                                R.string.enable_reminders
                            ),
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = stringResource(
                                R.string.reminder_times
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state.remindersEnabled,
                        onCheckedChange = {
                            onEvent(
                                SettingsUiEvent.RemindersChanged(it)
                            )
                        }
                    )
                }
            }
        }

        item {
            state.errorMessageRes?.let {
                MessageBox(
                    text = stringResource(it),
                    color = MaterialTheme.colorScheme.error,
                    background = MaterialTheme.colorScheme.errorContainer
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (state.wasSaved) {
                MessageBox(
                    text = stringResource(
                        R.string.settings_saved
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    background =
                        MaterialTheme.colorScheme.primaryContainer
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Button(
                onClick = {
                    onEvent(SettingsUiEvent.SaveClicked)
                },
                enabled = !state.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.settings_save_changes))
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ChoiceRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(title)
    }
}

@Composable
private fun ColorChoiceRow(
    palette: ColorPalette,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(
                    color = palettePreviewColor(palette),
                    shape = CircleShape
                )
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(stringResource(colorPaletteLabel(palette)))
    }
}

@Composable
private fun MessageBox(
    text: String,
    color: Color,
    background: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = background
    ) {
        Text(
            text = text,
            color = color,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(12.dp)
        )
    }
}

private fun themeModeLabel(mode: ThemeMode): Int {
    return when (mode) {
        ThemeMode.SYSTEM -> R.string.theme_system
        ThemeMode.LIGHT -> R.string.theme_light
        ThemeMode.DARK -> R.string.theme_dark
    }
}

private fun colorPaletteLabel(palette: ColorPalette): Int {
    return when (palette) {
        ColorPalette.GREEN -> R.string.color_green
        ColorPalette.BLUE -> R.string.color_blue
        ColorPalette.PURPLE -> R.string.color_purple
        ColorPalette.ORANGE -> R.string.color_orange
    }
}

private fun palettePreviewColor(palette: ColorPalette): Color {
    return when (palette) {
        ColorPalette.GREEN -> Color(0xFF008577)
        ColorPalette.BLUE -> Color(0xFF1976D2)
        ColorPalette.PURPLE -> Color(0xFF7E57C2)
        ColorPalette.ORANGE -> Color(0xFFEF6C00)
    }
}

private tailrec fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
