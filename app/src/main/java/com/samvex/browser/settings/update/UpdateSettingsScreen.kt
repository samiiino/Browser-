package com.samvex.browser.settings.update
import com.samvex.browser.ui.SamvexDialogButton
import com.samvex.browser.ui.SamvexDialogFooter
import com.samvex.browser.settings.common.SettingsGroup

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import com.samvex.browser.ui.SamvexSwitch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.R
import com.samvex.browser.settings.common.RowDivider
import com.samvex.browser.ui.SamvexDialog
import com.samvex.browser.settings.common.SettingsRow
import com.samvex.browser.settings.common.SettingsScreenScaffold
import com.samvex.browser.ui.theme.LocalSamvexColors

@Composable
private fun BetaEnrolConfirmDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val colors = LocalSamvexColors.current
    SamvexDialog(
        title = stringResource(R.string.beta_enrol_title),
        onDismiss = onDismiss,
        footer = {
            SamvexDialogFooter {
                SamvexDialogButton(stringResource(R.string.action_cancel), color = colors.secondaryText, onClick = onDismiss)
                Spacer(Modifier.width(8.dp))
                SamvexDialogButton(stringResource(R.string.beta_enrol_confirm), onClick = onConfirm)
            }
        }
    ) {
        Text(
            stringResource(R.string.beta_enrol_message),
            color = colors.onSurface,
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun UpdateSettingsScreen(
    state: UpdateSettingsUiState,
    onCheckOnLaunchClick: () -> Unit,
    onSkipOnMeteredClick: () -> Unit,
    onCheckForUpdatesClick: () -> Unit,
    onViewChangelogClick: () -> Unit,
    onBetaChannelClick: () -> Unit,
    onBetaConfirm: () -> Unit
) {
    val colors = LocalSamvexColors.current

    SettingsScreenScaffold(
        overlay = {
            if (state.betaConfirmDialogOpen) {
                BetaEnrolConfirmDialog(
                    onConfirm = onBetaConfirm,
                    onDismiss = { state.betaConfirmDialogOpen = false }
                )
            }
        }
    ) {
        SettingsGroup(UpdateSettings.UPDATES) {
            SettingsRow(
                UpdateSettings.CHECK_ON_LAUNCH,
                onClick = onCheckOnLaunchClick,
                trailing = { SamvexSwitch(checked = state.checkOnLaunch) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                UpdateSettings.SKIP_ON_METERED,
                onClick = onSkipOnMeteredClick,
                enabled = state.checkOnLaunch,
                trailing = { SamvexSwitch(checked = state.skipOnMetered) }
            )
            RowDivider(colors.divider)
            SettingsRow(UpdateSettings.CHECK_FOR_UPDATES, onClick = onCheckForUpdatesClick)
            RowDivider(colors.divider)
            SettingsRow(UpdateSettings.VIEW_CHANGELOG, onClick = onViewChangelogClick)
        }

        SettingsGroup(UpdateSettings.CHANNEL) {
            SettingsRow(
                UpdateSettings.BETA_CHANNEL,
                onClick = onBetaChannelClick,
                trailing = { SamvexSwitch(checked = state.betaChannel) }
            )
        }
    }
}
