package com.northfield.beadcheck.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.beadcheck.BuildConfig
import com.northfield.beadcheck.R
import com.northfield.beadcheck.domain.model.ThemeMode
import com.northfield.beadcheck.domain.model.UnitSystem
import com.northfield.beadcheck.ui.BeadCheckUiState

private val SUPPORTED_LANGUAGES = listOf(
    "" to "System",
    "en" to "English",
    "es" to "Español",
    "pt-BR" to "Português",
    "fr" to "Français",
    "de" to "Deutsch",
    "it" to "Italiano",
    "ja" to "日本語",
    "ko" to "한국어",
    "zh-CN" to "简体中文",
    "hi" to "हिन्दी",
    "id" to "Bahasa",
    "tr" to "Türkçe",
    "ar" to "العربية",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: BeadCheckUiState,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onToggleGloveMode: () -> Unit,
    onToggleUnits: () -> Unit,
    onSetLanguageTag: (String) -> Unit,
    onSetQaPreviewPro: (Boolean) -> Unit,
    onOpenPaywall: () -> Unit,
    onRestorePurchases: () -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val minHeight = if (uiState.prefs.shopGloveMode) 56.dp else 48.dp

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_settings"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge,
            )
        }

        // Pro Subscription & QA Preview Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(14.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_billing_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = if (uiState.isPro) {
                            stringResource(R.string.settings_pro_active)
                        } else {
                            stringResource(R.string.settings_free_active)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (uiState.isPro) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onOpenPaywall,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = minHeight)
                                .testTag("btn_open_paywall"),
                        ) {
                            Text(text = stringResource(R.string.upgrade_cta))
                        }
                        OutlinedButton(
                            onClick = onRestorePurchases,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = minHeight)
                                .testTag("btn_restore_purchases"),
                        ) {
                            Text(text = stringResource(R.string.settings_restore_purchases))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_preview_pro_toggle),
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Text(
                                text = stringResource(R.string.settings_preview_pro_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = uiState.prefs.qaPreviewPro,
                            onCheckedChange = onSetQaPreviewPro,
                            modifier = Modifier.testTag("switch_qa_pro_preview"),
                        )
                    }
                }
            }
        }

        // Appearance & Shop Display
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(14.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_appearance),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            val label = when (mode) {
                                ThemeMode.SYSTEM -> stringResource(R.string.settings_theme_system)
                                ThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
                                ThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
                            }
                            FilterChip(
                                selected = uiState.prefs.themeMode == mode,
                                onClick = { onSetThemeMode(mode) },
                                label = { Text(label) },
                                modifier = Modifier.heightIn(min = minHeight),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.settings_dynamic_color),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = uiState.prefs.dynamicColor,
                            onCheckedChange = onSetDynamicColor,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.glove_mode_label),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = uiState.prefs.shopGloveMode,
                            onCheckedChange = { onToggleGloveMode() },
                            modifier = Modifier.testTag("switch_glove_mode"),
                        )
                    }

                    Text(
                        text = stringResource(R.string.settings_units),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = uiState.prefs.unitSystem == UnitSystem.IMPERIAL,
                            onClick = { if (uiState.prefs.unitSystem != UnitSystem.IMPERIAL) onToggleUnits() },
                            label = { Text(stringResource(R.string.unit_imperial_short)) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = minHeight),
                        )
                        FilterChip(
                            selected = uiState.prefs.unitSystem == UnitSystem.METRIC,
                            onClick = { if (uiState.prefs.unitSystem != UnitSystem.METRIC) onToggleUnits() },
                            label = { Text(stringResource(R.string.unit_metric_short)) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = minHeight),
                        )
                    }
                }
            }
        }

        // Language Picker
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(14.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_language),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SUPPORTED_LANGUAGES.forEach { (tag, name) ->
                            val label = if (tag.isEmpty()) stringResource(R.string.settings_language_system) else name
                            FilterChip(
                                selected = uiState.prefs.languageTag == tag,
                                onClick = { onSetLanguageTag(tag) },
                                label = { Text(label) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                }
            }
        }

        // Multi-Device Cloud Sync (Optional)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(14.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_sync_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.settings_sync_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (!uiState.syncState.isFirebaseConfigured) {
                        Text(
                            text = stringResource(R.string.settings_sync_offline_note),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    } else if (uiState.syncState.signedInEmail != null) {
                        Text(
                            text = stringResource(R.string.settings_signed_in_as, uiState.syncState.signedInEmail),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = onSyncNow,
                                enabled = !uiState.syncState.isSyncing,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = minHeight),
                            ) {
                                Text(text = stringResource(R.string.settings_sync_now))
                            }
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = minHeight),
                            ) {
                                Text(text = stringResource(R.string.settings_sign_out))
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = { if (activity != null) onSignInGoogle(activity) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = minHeight),
                        ) {
                            Text(text = stringResource(R.string.settings_sign_in_google))
                        }
                    }
                    uiState.syncState.lastSyncStatus?.let { status ->
                        Text(
                            text = status,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Privacy Policy & Version
        item {
            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL))
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight),
            ) {
                Text(text = stringResource(R.string.settings_privacy_policy))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.settings_about, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
