package com.samvex.browser.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samvex.browser.R
import com.samvex.browser.browser.CustomSearchEngineQueryPlaceholder
import com.samvex.browser.browser.isValidCustomSearchEngineUrl
import com.samvex.browser.ui.theme.LocalSamvexColors

@Composable
fun CustomSearchEngineDialog(
    initialName: String,
    initialUrl: String,
    onConfirm: (name: String, url: String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSamvexColors.current
    var name by remember { mutableStateOf(initialName) }
    var url by remember { mutableStateOf(initialUrl) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var urlError by remember { mutableStateOf<String?>(null) }
    val requiredMessage = stringResource(R.string.custom_search_engine_name_required)
    val invalidUrlMessage = stringResource(R.string.custom_search_engine_url_error, CustomSearchEngineQueryPlaceholder)

    SamvexDialog(
        title = stringResource(R.string.custom_search_engine_dialog_title),
        onDismiss = onDismiss,
        footer = {
            SamvexDialogFooter {
                SamvexDialogButton(stringResource(R.string.action_cancel), onClick = onDismiss)
                SamvexDialogButton(stringResource(R.string.action_save)) {
                    val trimmedUrl = url.trim()
                    val trimmedName = name.trim()
                    nameError = if (trimmedName.isBlank()) requiredMessage else null
                    urlError = if (!isValidCustomSearchEngineUrl(trimmedUrl)) invalidUrlMessage else null
                    if (nameError == null && urlError == null) {
                        onConfirm(trimmedName, trimmedUrl)
                    }
                }
            }
        }
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            SamvexOutlinedTextField(
                value = name,
                onValueChange = { name = it; nameError = null },
                label = { Text(stringResource(R.string.custom_search_engine_name_hint)) },
                singleLine = true,
                isError = nameError != null,
                supportingText = nameError?.let { error ->
                    { Text(error, color = colors.colorError, fontSize = 12.sp) }
                },
                modifier = Modifier.fillMaxWidth()
            )
            SamvexOutlinedTextField(
                value = url,
                onValueChange = { url = it; urlError = null },
                label = { Text(stringResource(R.string.custom_search_engine_url_hint)) },
                singleLine = true,
                isError = urlError != null,
                supportingText = {
                    Column {
                        Text(
                            urlError ?: stringResource(R.string.custom_search_engine_url_helper, CustomSearchEngineQueryPlaceholder),
                            color = if (urlError != null) colors.colorError else colors.secondaryText,
                            fontSize = 12.sp
                        )
                        Text(
                            stringResource(R.string.custom_search_engine_url_example, CustomSearchEngineQueryPlaceholder),
                            color = colors.secondaryText,
                            fontSize = 12.sp
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
            )
        }
    }
}
