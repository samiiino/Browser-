package com.samvex.browser.settings.site

import com.samvex.browser.ui.SamvexDialogButton
import com.samvex.browser.ui.SamvexDialogFooter
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import com.samvex.browser.ui.SamvexOutlinedTextField
import com.samvex.browser.ui.SamvexRadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.R
import com.samvex.browser.ui.SamvexDialog
import com.samvex.browser.ui.theme.LocalSamvexColors

@Composable
fun AddSiteDialog(
    title: String,
    showStateChoice: Boolean,
    onConfirm: (origin: String, allowed: Boolean) -> Unit,
    onDismiss: () -> Unit,
    allowedLabelRes: Int = R.string.site_permission_state_allowed,
    deniedLabelRes: Int = R.string.site_permission_state_denied
) {
    val colors = LocalSamvexColors.current
    var origin by remember { mutableStateOf("") }
    var allowed by remember { mutableStateOf(true) }

    SamvexDialog(
        title = title,
        onDismiss = onDismiss,
        footer = {
            SamvexDialogFooter {
                SamvexDialogButton(stringResource(R.string.action_cancel), onClick = onDismiss)
                SamvexDialogButton(stringResource(R.string.site_permission_add)) { if (origin.isNotBlank()) onConfirm(origin.trim(), allowed) }
            }
        }
    ) {
        SamvexOutlinedTextField(
            value = origin,
            onValueChange = { origin = it },
            label = { Text(stringResource(R.string.site_permission_website_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
        )
        if (showStateChoice) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                Row(
                    Modifier.fillMaxWidth().clickable { allowed = true }.padding(vertical = 10.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SamvexRadioButton(selected = allowed)
                    Text(
                        stringResource(allowedLabelRes),
                        color = colors.onSurface, fontSize = 14.sp, modifier = Modifier.padding(start = 8.dp)
                    )
                }
                Row(
                    Modifier.fillMaxWidth().clickable { allowed = false }.padding(vertical = 10.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SamvexRadioButton(selected = !allowed)
                    Text(
                        stringResource(deniedLabelRes),
                        color = colors.onSurface, fontSize = 14.sp, modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddSiteModeDialog(
    title: String,
    options: List<Pair<String, Int>>,
    onConfirm: (origin: String, state: String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSamvexColors.current
    var origin by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(options.first().first) }

    SamvexDialog(
        title = title,
        onDismiss = onDismiss,
        footer = {
            SamvexDialogFooter {
                SamvexDialogButton(stringResource(R.string.action_cancel), onClick = onDismiss)
                SamvexDialogButton(stringResource(R.string.site_permission_add)) { if (origin.isNotBlank()) onConfirm(origin.trim(), selected) }
            }
        }
    ) {
        SamvexOutlinedTextField(
            value = origin,
            onValueChange = { origin = it },
            label = { Text(stringResource(R.string.site_permission_website_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
        )
        Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            options.forEach { (value, labelRes) ->
                Row(
                    Modifier.fillMaxWidth().clickable { selected = value }.padding(vertical = 10.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SamvexRadioButton(selected = selected == value)
                    Text(
                        stringResource(labelRes),
                        color = colors.onSurface, fontSize = 14.sp, modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SiteListDeleteConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSamvexColors.current
    SamvexDialog(
        title = title,
        onDismiss = onDismiss,
        footer = {
            SamvexDialogFooter {
                SamvexDialogButton(stringResource(R.string.action_cancel), onClick = onDismiss)
                SamvexDialogButton(stringResource(R.string.history_delete_selected)) { onDismiss(); onConfirm() }
            }
        }
    ) {
        Text(message, color = colors.onSurface, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
    }
}
