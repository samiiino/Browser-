package com.samvex.browser.settings.datasaver

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.res.stringResource
import androidx.core.view.WindowCompat
import com.samvex.browser.R
import com.samvex.browser.base.SamvexActivity
import com.samvex.browser.settings.site.AddSiteDialog
import com.samvex.browser.settings.site.SiteEntry
import com.samvex.browser.settings.site.SiteListDeleteConfirmDialog
import com.samvex.browser.settings.site.SiteListScreen
import com.samvex.browser.settings.site.SiteListUiState
import com.samvex.browser.settings.sitepermissions.SitePermissionDatabase
import com.samvex.browser.settings.sitepermissions.SitePermissionManager
import com.samvex.browser.ui.rememberMaxContentWidth
import com.samvex.browser.ui.theme.SamvexComposeTheme
import com.samvex.browser.ui.theme.LocalSamvexColors

class DataSaverExceptionActivity : SamvexActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val type = SitePermissionDatabase.TYPE_DATA_SAVER_EXCEPTION

        val listState = SiteListUiState()
        fun reload() {
            listState.allItems = SitePermissionManager.getAllByType(this, type).map { SiteEntry(it.first, it.second, it.third) }
        }
        reload()

        setContent {
            SamvexComposeTheme {
                val colors = LocalSamvexColors.current
                val maxContentWidth = rememberMaxContentWidth(this)

                Box {
                    SiteListScreen(
                        state = listState,
                        maxContentWidth = maxContentWidth,
                        title = stringResource(R.string.data_saver_title),
                        searchHint = stringResource(R.string.data_saver_exception_search_hint),
                        emptyText = stringResource(R.string.data_saver_exception_no_saved_sites),
                        stateLabel = { _ -> stringResource(R.string.data_saver_exception_state_label) to colors.primary },
                        onExit = { finish() },
                        onAddClick = { listState.addDialogOpen = true },
                        onDeleteClick = { listState.deleteConfirmOpen = true }
                    )

                    if (listState.addDialogOpen) {
                        AddSiteDialog(
                            title = stringResource(R.string.data_saver_exception_add_site),
                            showStateChoice = false,
                            onConfirm = { origin, _ ->
                                DataSaverSiteException.add(this@DataSaverExceptionActivity, origin)
                                reload()
                                listState.addDialogOpen = false
                            },
                            onDismiss = { listState.addDialogOpen = false }
                        )
                    }
                    if (listState.deleteConfirmOpen) {
                        SiteListDeleteConfirmDialog(
                            title = stringResource(R.string.data_saver_exception_delete_title),
                            message = stringResource(R.string.data_saver_exception_delete_message, listState.selectedKeys.size),
                            onConfirm = {
                                listState.selectedKeys.forEach { origin -> DataSaverSiteException.remove(this@DataSaverExceptionActivity, origin) }
                                listState.removeSelectedItems()
                                listState.deleteConfirmOpen = false
                                Toast.makeText(this@DataSaverExceptionActivity, getString(R.string.data_saver_exception_items_deleted), Toast.LENGTH_SHORT).show()
                            },
                            onDismiss = { listState.deleteConfirmOpen = false }
                        )
                    }
                }
            }
        }
    }
}
