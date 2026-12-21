package com.jhaiian.clint.settings.autofill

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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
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
import com.jhaiian.clint.R
import com.jhaiian.clint.base.ClintActivity
import com.jhaiian.clint.browser.webview.ClintAutofill
import com.jhaiian.clint.ui.ClintRadioButton
import com.jhaiian.clint.ui.rememberMaxContentWidth
import com.jhaiian.clint.ui.theme.ClintComposeTheme
import com.jhaiian.clint.ui.theme.LocalClintColors

class AutofillServicesActivity : ClintActivity() {

    // 0 = disabled, 1 = Clint, 2 = another service
    private var selection by mutableIntStateOf(0)

    private fun refresh() {
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        val enabled = prefs.getBoolean(ClintAutofill.PREF_AUTOFILL_ENABLED, ClintAutofill.DEFAULT_AUTOFILL_ENABLED)
        selection = when {
            !enabled -> 0
            ClintAutofill.isClintService(this) -> 1
            else -> 2
        }
    }

    private fun openAndroidSettings() {
        if (!ClintAutofill.openServicePicker(this)) {
            Toast.makeText(this, R.string.autofill_service_open_failed, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        refresh()
        setContent {
            ClintComposeTheme {
                val maxWidth = rememberMaxContentWidth(this)
                AutofillServicesScreen(
                    selection = selection,
                    maxWidth = maxWidth,
                    onBack = { finish() },
                    onDisable = {
                        prefs.edit().putBoolean(ClintAutofill.PREF_AUTOFILL_ENABLED, false).apply()
                        refresh()
                    },
                    onClint = {
                        prefs.edit().putBoolean(ClintAutofill.PREF_AUTOFILL_ENABLED, true).apply()
                        if (!ClintAutofill.isClintService(this)) ClintAutofill.requestClintService(this)
                        refresh()
                    },
                    onOther = {
                        prefs.edit().putBoolean(ClintAutofill.PREF_AUTOFILL_ENABLED, true).apply()
                        refresh()
                        if (selection == 2 && !ClintAutofill.hasService(this)) openAndroidSettings()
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
    onClint: () -> Unit,
    onOther: () -> Unit,
    onOpenAndroidSettings: () -> Unit
) {
    val colors = LocalClintColors.current
    Surface(color = colors.background, modifier = Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier
                    .then(if (maxWidth != null) Modifier.widthIn(max = maxWidth) else Modifier.fillMaxWidth())
                    .fillMaxSize()
            ) {
                Box(Modifier.fillMaxWidth().statusBarsPadding().height(64.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart).padding(start = 4.dp)) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.back), tint = colors.onSurface)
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
                    ServiceOption(selection == 1, stringResource(R.string.autofill_opt_clint), stringResource(R.string.autofill_opt_clint_desc), onClint)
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
    val colors = LocalClintColors.current
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        ClintRadioButton(selected = selected, modifier = Modifier.padding(top = 2.dp))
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
