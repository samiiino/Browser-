package com.samvex.browser.settings.about

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.material.icons.Icons
import com.samvex.browser.R
import com.samvex.browser.settings.common.SettingSpec
import com.samvex.browser.settings.common.SettingsGroupSpec

object AboutSettings {
    val VERSION = SettingSpec(R.string.about_section_version, SamvexIcons.Info)
    val LICENSE = SettingSpec(R.string.about_section_license, SamvexIcons.Info)
    val REPOSITORY = SettingSpec(R.string.about_section_repository, SamvexIcons.Info)
    val PRIVACY_POLICY = SettingSpec(R.string.document_viewer_privacy_policy_title, SamvexIcons.Info)
    val TERMS = SettingSpec(R.string.document_viewer_terms_title, SamvexIcons.Info)
    val COMMUNITY = SettingSpec(
        R.string.about_section_community, SamvexIcons.Info,
        keywords = listOf(R.string.about_community_discord_label, R.string.about_community_reddit_label)
    )
    val CONTACT = SettingSpec(R.string.about_section_contact, SamvexIcons.Info, keywords = listOf(R.string.about_contact_email_label))

    val PROJECT = SettingsGroupSpec(null, VERSION, LICENSE, REPOSITORY)
    val LEGAL = SettingsGroupSpec(R.string.about_section_legal, PRIVACY_POLICY, TERMS)
    val CONNECT = SettingsGroupSpec(null, COMMUNITY, CONTACT)

    val groups = listOf(PROJECT, LEGAL, CONNECT)
}
