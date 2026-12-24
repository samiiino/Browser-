package com.samvex.browser.settings.autofill

import com.samvex.browser.ui.icons.SamvexIcons

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.preference.PreferenceManager
import com.samvex.browser.R
import com.samvex.browser.base.SamvexActivity
import com.samvex.browser.browser.webview.SamvexAutofill
import com.samvex.browser.ui.SamvexRadioButton
import com.samvex.browser.ui.rememberMaxContentWidth
import com.samvex.browser.ui.theme.SamvexComposeTheme
import com.samvex.browser.ui.theme.LocalSamvexColors

class AutofillServicesActivity : SamvexActivity() {

    // 0 = disabled, 1 = Samvex, 2 = another service
    private var selection by mutableIntStateOf(0)

    private fun refresh() {
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        val enabled = prefs.getBoolean(SamvexAutofill.PREF_AUTOFILL_ENABLED, SamvexAutofill.DEFAULT_AUTOFILL_ENABLED)
        selection = when {
            !enabled -> 0
            SamvexAutofill.isSamvexService(this) -> 1
            else -> 2
        }
    }

    private fun openAndroidSettings() {
        if (!SamvexAutofill.openServicePicker(this)) {
            Toast.makeText(this, R.string.autofill_service_open_failed, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        refresh()
        setContent {
            SamvexComposeTheme {
                val maxWidth = rememberMaxContentWidth(this)
                AutofillServicesScreen(
                    selection = selection,
                    maxWidth = maxWidth,
                    onBack = { finish() },
                    onDisable = {
                        prefs.edit().putBoolean(SamvexAutofill.PREF_AUTOFILL_ENABLED, false).apply()
                        refresh()
                    },
                    onSamvex = {
                        prefs.edit().putBoolean(SamvexAutofill.PREF_AUTOFILL_ENABLED, true).apply()
                        if (!SamvexAutofill.isSamvexService(this)) SamvexAutofill.requestSamvexService(this)
                        refresh()
                    },
                    onOther = {
                        prefs.edit().putBoolean(SamvexAutofill.PREF_AUTOFILL_ENABLED, true).apply()
                        refresh()
                        if (selection == 2 && !SamvexAutofill.hasService(this)) openAndroidSettings()
                    },
                    onOpenAndroidSettings = { openAndroidSettings() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }
}

@Composable
private fun AutofillServicesScreen(
    selection: Int,
    maxWidth: androidx.compose.ui.unit.Dp?,
    onBack: () -> Unit,
    onDisable: () -> Unit,
    onSamvex: () -> Unit,
    onOther: () -> Unit,
    onOpenAndroidSettings: () -> Unit
) {
    val colors = LocalSamvexColors.current
    Surface(color = colors.background, modifier = Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier
                    .then(if (maxWidth != null) Modifier.widthIn(max = maxWidth) else Modifier.fillMaxWidth())
                    .fillMaxSize()
            ) {
                Box(Modifier.fillMaxWidth().statusBarsPadding().height(64.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart).padding(start = 4.dp)) {
                        Icon(SamvexIcons.ArrowBack, contentDescription = stringResource(R.string.back), tint = colors.onSurface)
                    }
                    Text(
                        stringResource(R.string.autofill_services_title),
                        color = colors.onSurface,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                Column(
                    Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(colors.cardBackground)
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    ServiceOption(selection == 0, stringResource(R.string.autofill_opt_disable), stringResource(R.string.autofill_opt_disable_desc), onDisable)
                    ServiceOption(selection == 1, stringResource(R.string.autofill_opt_samvex), stringResource(R.string.autofill_opt_samvex_desc), onSamvex)
                    ServiceOption(
                        selected = selection == 2,
                        title = stringResource(R.string.autofill_opt_other),
                        description = stringResource(R.string.autofill_opt_other_desc),
                        onClick = onOther,
                        linkText = stringResource(R.string.autofill_opt_other_link),
                        onLink = onOpenAndroidSettings
                    )
                }
            }
        }
    }
}

@Composable
private fun ServiceOption(
    selected: Boolean,
    title: String,
    description: String,
    onClick: () -> Unit,
    linkText: String? = null,
    onLink: () -> Unit = {}
) {
    val colors = LocalSamvexColors.current
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        SamvexRadioButton(selected = selected, modifier = Modifier.padding(top = 2.dp))
        Column(Modifier.padding(start = 16.dp)) {
            Text(title, color = colors.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(description, color = colors.secondaryText, fontSize = 14.sp, lineHeight = 22.sp, modifier = Modifier.padding(top = 4.dp))
            if (linkText != null) {
                Text(
                    linkText,
                    color = colors.primary,
                    fontSize = 14.sp,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.padding(top = 2.dp).clickable(onClick = onLink)
                )
            }
        }
    }
}
