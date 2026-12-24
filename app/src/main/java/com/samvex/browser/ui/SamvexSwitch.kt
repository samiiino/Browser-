package com.samvex.browser.ui

import com.samvex.browser.ui.icons.SamvexIcons

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.samvex.browser.R
import com.samvex.browser.ui.theme.LocalSamvexColors
import androidx.compose.material.icons.Icons

@Composable
fun SamvexSwitch(checked: Boolean, modifier: Modifier = Modifier) {
    val colors = LocalSamvexColors.current
    Switch(
        checked = checked,
        onCheckedChange = null,
        modifier = modifier,
        thumbContent = if (checked) {
            {
                Icon(
                    imageVector = SamvexIcons.Check,
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize)
                )
            }
        } else null,
        colors = SwitchDefaults.colors(
            checkedThumbColor = colors.onPrimary,
            checkedTrackColor = colors.primary,
            checkedBorderColor = Color.Transparent,
            checkedIconColor = colors.primary,
            uncheckedThumbColor = colors.secondaryText,
            uncheckedTrackColor = colors.surfaceVariant,
            uncheckedBorderColor = colors.divider,
            uncheckedIconColor = colors.surfaceVariant,
            disabledCheckedThumbColor = colors.onPrimary.copy(alpha = 0.6f),
            disabledCheckedTrackColor = colors.primary.copy(alpha = 0.38f),
            disabledCheckedBorderColor = Color.Transparent,
            disabledCheckedIconColor = colors.primary.copy(alpha = 0.38f),
            disabledUncheckedThumbColor = colors.secondaryText.copy(alpha = 0.38f),
            disabledUncheckedTrackColor = colors.surfaceVariant.copy(alpha = 0.38f),
            disabledUncheckedBorderColor = colors.divider.copy(alpha = 0.38f),
            disabledUncheckedIconColor = colors.surfaceVariant.copy(alpha = 0.38f)
        )
    )
}
