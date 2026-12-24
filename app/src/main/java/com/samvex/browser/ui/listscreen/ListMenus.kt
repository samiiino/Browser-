package com.samvex.browser.ui.listscreen

import com.samvex.browser.ui.icons.SamvexIcons
import com.samvex.browser.ui.SamvexDropdownMenu

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.R
import com.samvex.browser.ui.theme.LocalSamvexColors
import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.vector.ImageVector

val PopupCornerRadius = 20.dp
val PopupShape = RoundedCornerShape(PopupCornerRadius)

@Composable
fun SortMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    sortKey: ListSortKey,
    sortOrder: ListSortOrder,
    onSortByTitle: () -> Unit,
    onSortByDateAdded: () -> Unit,
    onSortAscending: () -> Unit,
    onSortDescending: () -> Unit,
    secondarySortLabel: String = stringResource(R.string.bookmarks_sort_by_date_added)
) {
    val colors = LocalSamvexColors.current
    SamvexDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(SamvexIcons.Abc, stringResource(R.string.history_sort_by_title), sortKey == ListSortKey.TITLE) {
            onDismiss(); onSortByTitle()
        }
        ListMenuItem(SamvexIcons.DateRange, secondarySortLabel, sortKey == ListSortKey.DATE_ADDED) {
            onDismiss(); onSortByDateAdded()
        }
        HorizontalDivider(color = colors.divider)
        ListMenuItem(SamvexIcons.ArrowUpward, stringResource(R.string.history_sort_ascending), sortOrder == ListSortOrder.ASCENDING) {
            onDismiss(); onSortAscending()
        }
        ListMenuItem(SamvexIcons.ArrowDownward, stringResource(R.string.history_sort_descending), sortOrder == ListSortOrder.DESCENDING) {
            onDismiss(); onSortDescending()
        }
    }
}

@Composable
fun SelectionOptionsMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSelectAll: () -> Unit,
    onInvertSelection: () -> Unit,
    onDeselectAll: () -> Unit
) {
    val colors = LocalSamvexColors.current
    SamvexDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        ListMenuItem(SamvexIcons.Check, stringResource(R.string.history_select_all), checked = false) {
            onDismiss(); onSelectAll()
        }
        HorizontalDivider(color = colors.divider)
        ListMenuItem(SamvexIcons.SwapVert, stringResource(R.string.history_invert_selection), checked = false) {
            onDismiss(); onInvertSelection()
        }
        HorizontalDivider(color = colors.divider)
        ListMenuItem(SamvexIcons.Close, stringResource(R.string.history_deselect_all), checked = false) {
            onDismiss(); onDeselectAll()
        }
    }
}

@Composable
fun ListMenuItem(icon: ImageVector, label: String, checked: Boolean, onClick: () -> Unit) {
    val colors = LocalSamvexColors.current
    DropdownMenuItem(
        text = { Text(label, color = colors.popupText, fontSize = 14.sp) },
        leadingIcon = {
            Icon(
                icon, contentDescription = null,
                tint = colors.primary, modifier = Modifier.size(20.dp).alpha(0.85f)
            )
        },
        trailingIcon = if (checked) {
            {
                Icon(
                    SamvexIcons.Check, contentDescription = null,
                    tint = colors.primary, modifier = Modifier.size(18.dp)
                )
            }
        } else null,
        onClick = onClick
    )
}
