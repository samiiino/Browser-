package com.samvex.browser.settings.translations

import com.samvex.browser.ui.icons.SamvexIcons

import com.samvex.browser.ui.SamvexDialogButton
import com.samvex.browser.ui.SamvexDialogFooter
import com.samvex.browser.settings.common.SettingsGroup
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.preference.PreferenceManager
import com.samvex.browser.R
import com.samvex.browser.settings.SettingsActivity
import com.samvex.browser.settings.common.RowDivider
import com.samvex.browser.settings.common.SettingsIconTile
import com.samvex.browser.settings.common.SettingsPickerOptionBottomSpacing
import com.samvex.browser.settings.common.SettingsPickerOptionContentPadding
import com.samvex.browser.settings.common.SettingsRow
import com.samvex.browser.settings.common.SettingsScreenScaffold
import com.samvex.browser.settings.common.SettingsSection
import com.samvex.browser.ui.SelectableCard
import com.samvex.browser.translation.SamvexTranslations
import com.samvex.browser.translation.PREF_TRANSLATION_OFFER
import com.samvex.browser.translation.PREF_TRANSLATION_SHOW_BUTTON
import com.samvex.browser.translation.TranslationLanguage
import com.samvex.browser.translation.TranslationLanguageSetting
import com.samvex.browser.translation.TranslationModel
import com.samvex.browser.ui.SamvexDialog
import com.samvex.browser.ui.SamvexDialogActionFooter
import com.samvex.browser.ui.SamvexRadioButton
import com.samvex.browser.ui.SamvexSwitch
import com.samvex.browser.ui.scrollToSelection
import com.samvex.browser.ui.theme.LocalSamvexColors
import com.samvex.browser.util.formatFileSize
import kotlinx.coroutines.launch

private sealed interface TranslationsSettingsDialog {
    data object LanguagePreferences : TranslationsSettingsDialog
    data class LanguageSetting(val language: TranslationLanguage) : TranslationsSettingsDialog
    data object NeverSites : TranslationsSettingsDialog
    data object DeleteAll : TranslationsSettingsDialog
}

@Composable
fun TranslationsSettingsPane(activity: SettingsActivity) {
    val colors = LocalSamvexColors.current
    val prefs = remember { PreferenceManager.getDefaultSharedPreferences(activity) }
    val configuration = LocalConfiguration.current
    val locale = remember(configuration) { SamvexTranslations.appLocale(activity) }
    val scope = rememberCoroutineScope()

    var offerEnabled by remember { mutableStateOf(prefs.getBoolean(PREF_TRANSLATION_OFFER, true)) }
    var showButton by remember { mutableStateOf(prefs.getBoolean(PREF_TRANSLATION_SHOW_BUTTON, true)) }
    var loading by remember { mutableStateOf(true) }
    var engineSupported by remember { mutableStateOf(true) }
    var models by remember { mutableStateOf<List<TranslationModel>?>(null) }
    var busyLanguages by remember { mutableStateOf(emptySet<String>()) }
    var deletingAll by remember { mutableStateOf(false) }
    var supportedLanguages by remember { mutableStateOf<List<TranslationLanguage>>(emptyList()) }
    var languageSettings by remember { mutableStateOf<Map<String, TranslationLanguageSetting>>(emptyMap()) }
    var neverSites by remember { mutableStateOf<List<String>>(emptyList()) }
    var dialog by remember { mutableStateOf<TranslationsSettingsDialog?>(null) }

    LaunchedEffect(Unit) {
        engineSupported = SamvexTranslations.isEngineSupported(activity)
        if (engineSupported) {
            models = SamvexTranslations.models(activity, locale)
            supportedLanguages = SamvexTranslations.supportedLanguages(activity, locale)?.fromLanguages.orEmpty()
            languageSettings = SamvexTranslations.languageSettings(activity)
            neverSites = SamvexTranslations.neverTranslateSites(activity)
        }
        loading = false
    }

    val preferenceLanguages = remember(supportedLanguages, languageSettings, locale) {
        val codes = (supportedLanguages.map { it.code } + languageSettings.keys).distinct()
        codes.map { code ->
            supportedLanguages.firstOrNull { it.code == code } ?: TranslationLanguage(code, SamvexTranslations.displayName(code, locale))
        }.sortedBy { it.name.lowercase(locale) }
    }

    fun showFailure() {
        Toast.makeText(activity, R.string.translation_operation_failed, Toast.LENGTH_SHORT).show()
    }

    fun toggleModel(model: TranslationModel) {
        val code = model.language.code
        if (code in busyLanguages || deletingAll) return
        busyLanguages = busyLanguages + code
        scope.launch {
            val success = if (model.isDownloaded) SamvexTranslations.deleteLanguage(activity, code) else SamvexTranslations.downloadLanguage(activity, code)
            if (!success) showFailure()
            SamvexTranslations.models(activity, locale)?.let { models = it }
            busyLanguages = busyLanguages - code
        }
    }

    fun deleteAll() {
        if (deletingAll) return
        deletingAll = true
        scope.launch {
            if (!SamvexTranslations.deleteAllLanguages(activity)) showFailure()
            SamvexTranslations.models(activity, locale)?.let { models = it }
            deletingAll = false
        }
    }

    val controlsEnabled = !loading && engineSupported

    SettingsScreenScaffold(
        overlay = {
            when (val current = dialog) {
                TranslationsSettingsDialog.LanguagePreferences -> LanguagePreferencesDialog(
                    languages = preferenceLanguages,
                    settings = languageSettings,
                    onLanguageClick = { dialog = TranslationsSettingsDialog.LanguageSetting(it) },
                    onDismiss = { dialog = null }
                )
                is TranslationsSettingsDialog.LanguageSetting -> LanguageSettingDialog(
                    language = current.language,
                    current = languageSettings[current.language.code] ?: TranslationLanguageSetting.OFFER,
                    onSelect = { setting ->
                        val code = current.language.code
                        dialog = TranslationsSettingsDialog.LanguagePreferences
                        if (SamvexTranslations.setLanguageSetting(activity, code, setting)) {
                            languageSettings = languageSettings + (code to setting)
                        } else {
                            showFailure()
                        }
                    },
                    onDismiss = { dialog = TranslationsSettingsDialog.LanguagePreferences }
                )
                TranslationsSettingsDialog.NeverSites -> NeverTranslateSitesDialog(
                    sites = neverSites,
                    onRemove = { site ->
                        if (SamvexTranslations.removeNeverTranslateSite(activity, site)) {
                            neverSites = neverSites - site
                        } else {
                            showFailure()
                        }
                    },
                    onDismiss = { dialog = null }
                )
                TranslationsSettingsDialog.DeleteAll -> SamvexDialog(
                    title = stringResource(R.string.translation_delete_all_confirm_title),
                    onDismiss = { dialog = null },
                    footer = {
                        SamvexDialogActionFooter(
                            onCancel = { dialog = null },
                            positiveLabel = stringResource(R.string.action_delete),
                            onPositive = {
                                dialog = null
                                deleteAll()
                            }
                        )
                    }
                ) {
                    Text(
                        stringResource(R.string.translation_delete_all_confirm_message),
                        color = colors.onSurface,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                null -> Unit
            }
        }
    ) {
        SettingsSection(colors.cardBackground) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                SettingsIconTile(SamvexIcons.PrivacyTip, colors)
                Text(
                    stringResource(R.string.translation_settings_privacy),
                    color = colors.secondaryText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.weight(1f).padding(start = 16.dp)
                )
            }
        }

        SettingsGroup(TranslationSettings.GENERAL) {
            SettingsRow(
                TranslationSettings.OFFER,
                onClick = {
                    offerEnabled = !offerEnabled
                    prefs.edit().putBoolean(PREF_TRANSLATION_OFFER, offerEnabled).apply()
                },
                trailing = { SamvexSwitch(checked = offerEnabled) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                TranslationSettings.BUTTON,
                onClick = {
                    showButton = !showButton
                    prefs.edit().putBoolean(PREF_TRANSLATION_SHOW_BUTTON, showButton).apply()
                },
                trailing = { SamvexSwitch(checked = showButton) }
            )
        }

        if (!loading && !engineSupported) {
            SettingsSection(colors.cardBackground) {
                Text(
                    stringResource(R.string.translation_engine_unsupported),
                    color = colors.secondaryText,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            TranslationsManagementSections(
                loading = loading,
                controlsEnabled = controlsEnabled,
                hasPreferenceLanguages = preferenceLanguages.isNotEmpty(),
                neverSiteCount = neverSites.size,
                models = models,
                busyLanguages = busyLanguages,
                deletingAll = deletingAll,
                onLanguagePreferencesClick = { dialog = TranslationsSettingsDialog.LanguagePreferences },
                onNeverSitesClick = { dialog = TranslationsSettingsDialog.NeverSites },
                onModelClick = { toggleModel(it) },
                onDeleteAllClick = { dialog = TranslationsSettingsDialog.DeleteAll }
            )
        }
    }
}

@Composable
private fun TranslationsManagementSections(
    loading: Boolean,
    controlsEnabled: Boolean,
    hasPreferenceLanguages: Boolean,
    neverSiteCount: Int,
    models: List<TranslationModel>?,
    busyLanguages: Set<String>,
    deletingAll: Boolean,
    onLanguagePreferencesClick: () -> Unit,
    onNeverSitesClick: () -> Unit,
    onModelClick: (TranslationModel) -> Unit,
    onDeleteAllClick: () -> Unit
) {
    val colors = LocalSamvexColors.current
    Column(Modifier.fillMaxWidth()) {
        SettingsGroup(TranslationSettings.AUTOMATIC) {
            SettingsRow(
                TranslationSettings.LANGUAGE_PREFERENCES,
                onClick = {
                    if (controlsEnabled && hasPreferenceLanguages) onLanguagePreferencesClick()
                },
                enabled = controlsEnabled && hasPreferenceLanguages
            )
            RowDivider(colors.divider)
            SettingsRow(
                TranslationSettings.NEVER_SITES,
                onClick = { if (controlsEnabled) onNeverSitesClick() },
                summary = if (neverSiteCount == 0) {
                    stringResource(R.string.translation_never_sites_summary_none)
                } else {
                    pluralStringResource(R.plurals.translation_never_sites_count, neverSiteCount, neverSiteCount)
                },
                enabled = controlsEnabled
            )
        }

        SettingsGroup(TranslationSettings.LANGUAGES) {
            val currentModels = models
            when {
                loading -> Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.primary, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
                }
                currentModels == null -> Text(
                    stringResource(R.string.translation_languages_unavailable),
                    color = colors.secondaryText,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    modifier = Modifier.padding(16.dp)
                )
                else -> {
                    Text(
                        stringResource(R.string.translation_languages_hint),
                        color = colors.secondaryText,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
                    )
                    currentModels.forEach { model ->
                        RowDivider(colors.divider)
                        TranslationModelRow(
                            model = model,
                            busy = deletingAll || model.language.code in busyLanguages,
                            onClick = { onModelClick(model) }
                        )
                    }
                    if (currentModels.any { it.isDownloaded }) {
                        RowDivider(colors.divider)
                        SettingsRow(
                            TranslationSettings.DELETE_ALL,
                            onClick = { if (!deletingAll) onDeleteAllClick() },
                            enabled = !deletingAll
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TranslationModelRow(model: TranslationModel, busy: Boolean, onClick: () -> Unit) {
    val colors = LocalSamvexColors.current
    val name = model.language.name
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
    ) {
        Column(Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                name,
                color = colors.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                stringResource(
                    if (model.isDownloaded) R.string.translation_model_downloaded else R.string.translation_model_not_downloaded,
                    formatFileSize(model.size)
                ),
                color = colors.secondaryText,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            if (busy) {
                CircularProgressIndicator(color = colors.primary, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
            } else {
                IconButton(onClick = onClick) {
                    Icon(
                        imageVector = if (model.isDownloaded) SamvexIcons.Delete else SamvexIcons.Download,
                        contentDescription = stringResource(
                            if (model.isDownloaded) R.string.translation_model_delete else R.string.translation_model_download,
                            name
                        ),
                        tint = if (model.isDownloaded) colors.iconTint else colors.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun TranslationsCloseFooter(onDismiss: () -> Unit) {
    SamvexDialogFooter {
        SamvexDialogButton(stringResource(R.string.action_close), onClick = onDismiss)
    }
}

@Composable
private fun languageSettingLabel(setting: TranslationLanguageSetting): String = stringResource(
    when (setting) {
        TranslationLanguageSetting.OFFER -> R.string.translation_language_offer
        TranslationLanguageSetting.ALWAYS -> R.string.translation_language_always
        TranslationLanguageSetting.NEVER -> R.string.translation_language_never
    }
)

@Composable
private fun LanguagePreferencesDialog(
    languages: List<TranslationLanguage>,
    settings: Map<String, TranslationLanguageSetting>,
    onLanguageClick: (TranslationLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSamvexColors.current
    SamvexDialog(
        title = stringResource(R.string.translation_language_preferences_title),
        onDismiss = onDismiss,
        footer = { TranslationsCloseFooter(onDismiss) }
    ) {
        languages.forEach { language ->
            val setting = settings[language.code] ?: TranslationLanguageSetting.OFFER
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable { onLanguageClick(language) }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(language.name, color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text(
                    languageSettingLabel(setting),
                    color = if (setting == TranslationLanguageSetting.OFFER) colors.secondaryText else colors.primary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun LanguageSettingDialog(
    language: TranslationLanguage,
    current: TranslationLanguageSetting,
    onSelect: (TranslationLanguageSetting) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSamvexColors.current
    val scrollState = rememberScrollState()
    SamvexDialog(
        title = language.name,
        onDismiss = onDismiss,
        scrollState = scrollState
    ) {
        TranslationLanguageSetting.entries.forEach { setting ->
            val selected = setting == current
            SelectableCard(
                selected = selected,
                onClick = { onSelect(setting) },
                cardBackground = colors.surfaceVariant,
                primary = colors.primary,
                contentPadding = SettingsPickerOptionContentPadding,
                bottomSpacing = SettingsPickerOptionBottomSpacing,
                modifier = Modifier.scrollToSelection(scrollState, selected)
            ) {
                SamvexRadioButton(selected = selected)
                Column(Modifier.weight(1f).padding(start = 12.dp, end = 8.dp)) {
                    Text(languageSettingLabel(setting), color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text(
                        stringResource(
                            when (setting) {
                                TranslationLanguageSetting.OFFER -> R.string.translation_language_offer_desc
                                TranslationLanguageSetting.ALWAYS -> R.string.translation_language_always_desc
                                TranslationLanguageSetting.NEVER -> R.string.translation_language_never_desc
                            }
                        ),
                        color = colors.secondaryText,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun NeverTranslateSitesDialog(
    sites: List<String>,
    onRemove: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSamvexColors.current
    SamvexDialog(
        title = stringResource(R.string.translation_never_sites_title),
        onDismiss = onDismiss,
        footer = { TranslationsCloseFooter(onDismiss) }
    ) {
        if (sites.isEmpty()) {
            Text(
                stringResource(R.string.translation_never_sites_empty),
                color = colors.secondaryText,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        sites.forEach { site ->
            val label = site.substringAfter("://")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(start = 16.dp, end = 4.dp)
            ) {
                Text(
                    label,
                    color = colors.onSurface,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                IconButton(onClick = { onRemove(site) }) {
                    Icon(
                        SamvexIcons.Close,
                        contentDescription = stringResource(R.string.translation_remove_site, label),
                        tint = colors.iconTint
                    )
                }
            }
        }
    }
}
