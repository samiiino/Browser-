package com.samvex.browser.settings.misc
import com.samvex.browser.ui.SamvexDialogButton
import com.samvex.browser.ui.SamvexDialogFooter
import com.samvex.browser.settings.common.SettingsGroup

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.R
import com.samvex.browser.settings.common.SettingsRow
import com.samvex.browser.settings.common.SettingsScreenScaffold
import com.samvex.browser.ui.SamvexDialog
import com.samvex.browser.ui.SamvexSwitch
import com.samvex.browser.ui.theme.LocalSamvexColors

@Composable
private fun RerunSetupConfirmDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val colors = LocalSamvexColors.current
    SamvexDialog(
        title = stringResource(R.string.rerun_setup_confirm_title),
        onDismiss = onDismiss,
        footer = {
            SamvexDialogFooter {
                SamvexDialogButton(stringResource(R.string.action_cancel), color = colors.secondaryText, onClick = onDismiss)
                Spacer(Modifier.width(8.dp))
                SamvexDialogButton(stringResource(R.string.action_rerun), onClick = onConfirm)
            }
        }
    ) {
        Text(
            stringResource(R.string.rerun_setup_confirm_message),
            color = colors.onSurface,
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun RestartEngineConfirmDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val colors = LocalSamvexColors.current
    SamvexDialog(
        title = stringResource(R.string.network_restart_confirm_title),
        onDismiss = onDismiss,
        footer = {
            SamvexDialogFooter {
                SamvexDialogButton(stringResource(R.string.action_cancel), color = colors.secondaryText, onClick = onDismiss)
                Spacer(Modifier.width(8.dp))
                SamvexDialogButton(stringResource(R.string.restart_required_confirm), onClick = onConfirm)
            }
        }
    ) {
        Text(
            stringResource(R.string.network_restart_confirm_message),
            color = colors.onSurface,
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun MiscScreen(
    state: MiscUiState,
    onDefaultBrowserClick: () -> Unit,
    onNetworkAutoRecoveryClick: () -> Unit,
    onRestartEngineClick: () -> Unit,
    onRestartEngineConfirm: () -> Unit,
    onRerunSetupClick: () -> Unit,
    onRerunSetupConfirm: () -> Unit
) {
    SettingsScreenScaffold(
        overlay = {
            if (state.rerunSetupConfirmDialogOpen) {
                RerunSetupConfirmDialog(
                    onConfirm = onRerunSetupConfirm,
                    onDismiss = { state.rerunSetupConfirmDialogOpen = false }
                )
            }
            if (state.restartEngineConfirmDialogOpen) {
                RestartEngineConfirmDialog(
                    onConfirm = onRestartEngineConfirm,
                    onDismiss = { state.restartEngineConfirmDialogOpen = false }
                )
            }
        }
    ) {
        SettingsGroup(MiscSettings.APP) {
            SettingsRow(
                MiscSettings.DEFAULT_BROWSER,
                onClick = onDefaultBrowserClick,
                summary = state.defaultBrowserSummary
            )
        }

        SettingsGroup(MiscSettings.NETWORK) {
            SettingsRow(
                MiscSettings.AUTO_RECOVERY,
                onClick = onNetworkAutoRecoveryClick,
                trailing = { SamvexSwitch(checked = state.networkAutoRecovery) }
            )
            SettingsRow(MiscSettings.RESTART_ENGINE, onClick = onRestartEngineClick)
        }

        SettingsGroup(MiscSettings.SETUP) {
            SettingsRow(MiscSettings.RERUN_SETUP, onClick = onRerunSetupClick)
        }
    }
}
