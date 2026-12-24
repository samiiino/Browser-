package com.samvex.browser.ui

import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.samvex.browser.ui.theme.LocalSamvexColors

@Composable
fun SamvexRadioButton(selected: Boolean, modifier: Modifier = Modifier) {
    val colors = LocalSamvexColors.current
    RadioButton(
        selected = selected,
        onClick = null,
        modifier = modifier,
        colors = RadioButtonDefaults.colors(
            selectedColor = colors.primary,
            unselectedColor = colors.secondaryText,
            disabledSelectedColor = colors.primary.copy(alpha = 0.38f),
            disabledUnselectedColor = colors.secondaryText.copy(alpha = 0.38f)
        )
    )
}
