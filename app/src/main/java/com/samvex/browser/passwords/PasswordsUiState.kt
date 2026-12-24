package com.samvex.browser.passwords

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class PasswordsUiState {
    var unlocked by mutableStateOf(false)
    var noScreenLock by mutableStateOf(false)
    var isLoading by mutableStateOf(true)
    var entries by mutableStateOf<List<PasswordEntry>>(emptyList())

    var searchActive by mutableStateOf(false)
    var query by mutableStateOf("")

    var detail by mutableStateOf<PasswordEntry?>(null)
    var editor by mutableStateOf<PasswordEntry?>(null)
    var deleteTarget by mutableStateOf<PasswordEntry?>(null)
    var confirmDeleteAll by mutableStateOf(false)
    var showSettings by mutableStateOf(false)
    var requireAuth by mutableStateOf(true)
    var confirmDisableAuth by mutableStateOf(false)

    var exportChooser by mutableStateOf(false)
    var exportPasswordPrompt by mutableStateOf(false)
    var csvWarning by mutableStateOf(false)
    var importBytes by mutableStateOf<ByteArray?>(null)
    var importPasswordWrong by mutableStateOf(false)
    var importProgress by mutableStateOf<ImportProgress?>(null)

    fun openEditor(entry: PasswordEntry?) {
        editor = entry ?: PasswordEntry()
    }

    fun lock() {
        unlocked = false
        entries = emptyList()
        detail = null
        editor = null
        deleteTarget = null
        confirmDeleteAll = false
        confirmDisableAuth = false
        showSettings = false
        exportChooser = false
        exportPasswordPrompt = false
        csvWarning = false
        importBytes = null
        importPasswordWrong = false
        importProgress = null
        searchActive = false
        query = ""
        isLoading = true
    }
}

class ImportProgress(val stageRes: Int, val done: Int = 0, val total: Int = 0)

class PasswordsActions(
    val onBack: () -> Unit,
    val onUnlock: () -> Unit,
    val onSave: (PasswordEntry) -> Unit,
    val onDelete: (PasswordEntry) -> Unit,
    val onDeleteAll: () -> Unit,
    val onSetRequireAuth: (Boolean) -> Unit,
    val onCopyPassword: (PasswordEntry) -> Unit,
    val onCopyUsername: (PasswordEntry) -> Unit,
    val onOpenSite: (PasswordEntry) -> Unit,
    val onExportEncrypted: (CharArray) -> Unit,
    val onExportCsv: () -> Unit,
    val onPickImportFile: () -> Unit,
    val onImportEncrypted: (ByteArray, CharArray) -> Unit
)
