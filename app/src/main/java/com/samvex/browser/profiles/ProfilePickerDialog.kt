package com.samvex.browser.profiles

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.R
import com.samvex.browser.ui.SamvexDialog
import com.samvex.browser.ui.SamvexDialogActionFooter
import com.samvex.browser.ui.theme.LocalSamvexColors

@Composable
fun ProfilePickerDialog(
    profiles: List<BrowserProfile>,
    onPick: (String) -> Unit,
    onManage: () -> Unit,
    onDismiss: () -> Unit,
    title: String = stringResource(R.string.profiles_picker_title),
    selectedId: String? = null
) {
    SamvexDialog(
        title = title,
        onDismiss = onDismiss,
        footer = {
            SamvexDialogActionFooter(
                onCancel = onDismiss,
                positiveLabel = stringResource(R.string.profiles_picker_manage),
                onPositive = onManage
            )
        }
    ) {
        PickerRow(stringResource(R.string.profiles_default_name), ProfileRepository.defaultColor, selectedId == WebProfiles.DEFAULT_ID) { onPick(WebProfiles.DEFAULT_ID) }
        profiles.forEach { profile ->
            PickerRow(profile.name, profile.color, selectedId == profile.id) { onPick(profile.id) }
        }
    }
}

@Composable
private fun PickerRow(name: String, color: Int, selected: Boolean, onClick: () -> Unit) {
    val colors = LocalSamvexColors.current
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileAvatar(name, color, 36)
        Text(
            name,
            color = colors.onSurface,
            fontSize = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 14.dp).weight(1f)
        )
        if (selected) {
            Icon(
                SamvexIcons.Check,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.padding(start = 8.dp).size(20.dp)
            )
        }
    }
}
