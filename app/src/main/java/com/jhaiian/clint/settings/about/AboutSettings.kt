package com.jhaiian.clint.settings.about

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingSpec
import com.jhaiian.clint.settings.common.SettingsGroupSpec

object AboutSettings {
    val VERSION = SettingSpec(R.string.about_section_version, Icons.Rounded.Info)
    val LICENSE = SettingSpec(R.string.about_section_license, Icons.Rounded.Info)
    val REPOSITORY = SettingSpec(R.string.about_section_repository, Icons.Rounded.Info)
    val PRIVACY_POLICY = SettingSpec(R.string.document_viewer_privacy_policy_title, Icons.Rounded.Info)
    val TERMS = SettingSpec(R.string.document_viewer_terms_title, Icons.Rounded.Info)
    val COMMUNITY = SettingSpec(
        R.string.about_section_community, Icons.Rounded.Info,
        keywords = listOf(R.string.about_community_discord_label, R.string.about_community_reddit_label)
    )
    val CONTACT = SettingSpec(R.string.about_section_contact, Icons.Rounded.Info, keywords = listOf(R.string.about_contact_email_label))

    val PROJECT = SettingsGroupSpec(null, VERSION, LICENSE, REPOSITORY)
    val LEGAL = SettingsGroupSpec(R.string.about_section_legal, PRIVACY_POLICY, TERMS)
    val CONNECT = SettingsGroupSpec(null, COMMUNITY, CONTACT)

    val groups = listOf(PROJECT, LEGAL, CONNECT)
}
