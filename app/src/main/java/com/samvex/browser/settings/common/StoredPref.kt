package com.samvex.browser.settings.common

import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateOf
import com.samvex.browser.util.BoolPref
import com.samvex.browser.util.IntPref
import com.samvex.browser.util.StringPref
import com.samvex.browser.util.get
import com.samvex.browser.util.set
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

class StoredPref<T>(
    initial: T,
    private val write: (T) -> Unit,
    private val onChange: (T) -> Unit = {}
) : ReadWriteProperty<Any?, T> {
    private val state = mutableStateOf(initial)

    override fun getValue(thisRef: Any?, property: KProperty<*>): T = state.value

    override fun setValue(thisRef: Any?, property: KProperty<*>, value: T) {
        if (value == state.value) return
        write(value)
        state.value = value
        onChange(value)
    }
}

fun SharedPreferences.stored(pref: BoolPref, onChange: (Boolean) -> Unit = {}) =
    StoredPref(this[pref], { this[pref] = it }, onChange)

fun SharedPreferences.stored(pref: IntPref, onChange: (Int) -> Unit = {}) =
    StoredPref(this[pref], { this[pref] = it }, onChange)

fun SharedPreferences.stored(pref: StringPref, onChange: (String) -> Unit = {}) =
    StoredPref(this[pref], { this[pref] = it }, onChange)
