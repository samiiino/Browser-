package com.jhaiian.clint.settings.about

import com.jhaiian.clint.ui.icons.ClintIcons

import androidx.compose.material.icons.Icons
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object AboutSettings {
    val VERSION = SettingSpec(R.string.about_section_version, ClintIcons.Info)
    val LICENSE = SettingSpec(R.string.about_section_license, ClintIcons.Info)
    val REPOSITORY = SettingSpec(R.string.about_section_repository, ClintIcons.Info)
    val PRIVACY_POLICY = SettingSpec(R.string.document_viewer_privacy_policy_title, ClintIcons.Info)
    val TERMS = SettingSpec(R.string.document_viewer_terms_title, ClintIcons.Info)
    val COMMUNITY = SettingSpec(
        R.string.about_section_community, ClintIcons.Info,
        keywords = listOf(R.string.about_community_discord_label, R.string.about_community_reddit_label)
    )
    val CONTACT = SettingSpec(R.string.about_section_contact, ClintIcons.Info, keywords = listOf(R.string.about_contact_email_label))

    val PROJECT = SettingsGroupSpec(null, VERSION, LICENSE, REPOSITORY)
    val LEGAL = SettingsGroupSpec(R.string.about_section_legal, PRIVACY_POLICY, TERMS)
    val CONNECT = SettingsGroupSpec(null, COMMUNITY, CONTACT)

    val groups = listOf(PROJECT, LEGAL, CONNECT)
}
