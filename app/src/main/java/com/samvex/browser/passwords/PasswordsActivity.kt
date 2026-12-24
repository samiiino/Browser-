package com.samvex.browser.passwords

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.samvex.browser.R
import com.samvex.browser.backup.AuthGateResult
import com.samvex.browser.backup.BackupAuthGate
import com.samvex.browser.backup.InvalidBackupFileException
import com.samvex.browser.backup.WrongBackupPasswordException
import com.samvex.browser.base.SamvexActivity
import com.samvex.browser.ui.rememberMaxContentWidth
import com.samvex.browser.ui.theme.SamvexComposeTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PasswordsActivity : SamvexActivity() {

    private val uiState = PasswordsUiState()
    private var authJob: Job? = null
    private var externalPickerOpen = false

    private enum class ExportKind { ENCRYPTED, CSV }

    private var pendingExportKind: ExportKind? = null
    private var pendingExportPassword: CharArray? = null

    private val importLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        externalPickerOpen = false
        if (uri != null && uiState.unlocked) importFrom(uri)
    }

    private val exportEncryptedLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        externalPickerOpen = false
        val password = pendingExportPassword
        pendingExportPassword = null
        pendingExportKind = null
        if (uri != null && password != null && uiState.unlocked) exportEncrypted(uri, password) else password?.fill('\u0000')
    }

    private val exportCsvLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        externalPickerOpen = false
        pendingExportKind = null
        if (uri != null && uiState.unlocked) exportCsv(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)

        onBackPressedDispatcher.addCallback(this) {
            if (uiState.showSettings && uiState.unlocked) {
                uiState.showSettings = false
            } else if (uiState.searchActive && uiState.unlocked) {
                uiState.searchActive = false
                uiState.query = ""
            } else {
                isEnabled = false
                onBackPressedDispatcher.onBackPressed()
            }
        }

        uiState.requireAuth = PasswordsAuthSetting.isRequired(this)

        val actions = PasswordsActions(
            onBack = { finish() },
            onUnlock = { authenticate() },
            onSave = { saveEntry(it) },
            onDelete = { deleteEntry(it) },
            onDeleteAll = { deleteAll() },
            onSetRequireAuth = { required ->
                PasswordsAuthSetting.setRequired(this, required)
                uiState.requireAuth = required
            },
            onCopyPassword = { entry ->
                SensitiveClipboard.copy(this, getString(R.string.passwords_field_password), entry.password, getString(R.string.passwords_copied_password))
            },
            onCopyUsername = { entry ->
                SensitiveClipboard.copy(this, getString(R.string.passwords_field_username), entry.username, getString(R.string.passwords_copied_username))
            },
            onOpenSite = { entry -> openSite(entry) },
            onExportEncrypted = { password ->
                pendingExportKind = ExportKind.ENCRYPTED
                pendingExportPassword = password
                externalPickerOpen = true
                exportEncryptedLauncher.launch("samvex-passwords.samvexpw")
            },
            onExportCsv = {
                pendingExportKind = ExportKind.CSV
                externalPickerOpen = true
                exportCsvLauncher.launch("samvex-passwords.csv")
            },
            onPickImportFile = {
                externalPickerOpen = true
                importLauncher.launch(arrayOf("*/*"))
            },
            onImportEncrypted = { bytes, password -> importEncrypted(bytes, password) }
        )

        setContent {
            SamvexComposeTheme {
                val maxContentWidth = rememberMaxContentWidth(this)
                PasswordsScreen(state = uiState, maxContentWidth = maxContentWidth, actions = actions)
            }
        }

    }

    override fun onStart() {
        super.onStart()
        if (!uiState.unlocked) authenticate()
    }

    override fun onStop() {
        super.onStop()
        // Relock whenever the app leaves the foreground, except while a system file picker is open.
        // An in-flight sign-in is left alone: some devices show the credential screen in its own activity.
        if (uiState.unlocked && !externalPickerOpen && !isChangingConfigurations) {
            authJob?.cancel()
            uiState.lock()
        }
    }

    private fun authenticate() {
        if (authJob?.isActive == true || uiState.unlocked) return
        if (!PasswordsAuthSetting.isRequired(this)) {
            unlock(noScreenLock = false)
            return
        }
        authJob = lifecycleScope.launch {
            val result = BackupAuthGate.authenticate(
                this@PasswordsActivity,
                getString(R.string.passwords_auth_title),
                getString(R.string.passwords_auth_subtitle)
            )
            when (result) {
                AuthGateResult.Success -> unlock(noScreenLock = false)
                AuthGateResult.NotAvailable -> unlock(noScreenLock = true)
                AuthGateResult.Failed -> Unit
                is AuthGateResult.Error -> Toast.makeText(
                    this@PasswordsActivity,
                    result.message ?: getString(R.string.passwords_auth_failed),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun unlock(noScreenLock: Boolean) {
        uiState.noScreenLock = noScreenLock
        uiState.unlocked = true
        loadEntries()
    }

    private fun loadEntries() {
        lifecycleScope.launch {
            val list = withContext(Dispatchers.IO) { PasswordManager.getAll(applicationContext) }
            uiState.entries = list
            uiState.isLoading = false
        }
    }

    private fun saveEntry(entry: PasswordEntry) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                if (entry.id == 0L) PasswordManager.add(applicationContext, entry) else PasswordManager.update(applicationContext, entry)
            }
            loadEntries()
        }
    }

    private fun deleteEntry(entry: PasswordEntry) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) { PasswordManager.delete(applicationContext, entry.id) }
            loadEntries()
        }
    }

    private fun deleteAll() {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) { PasswordManager.deleteAll(applicationContext) }
            loadEntries()
        }
    }

    private fun openSite(entry: PasswordEntry) {
        if (entry.url.isBlank()) return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(PasswordHosts.launchableUrl(entry.url)))
        intent.setPackage(packageName)
        startActivity(intent)
        finish()
    }

    private fun exportEncrypted(uri: Uri, password: CharArray) {
        val snapshot = uiState.entries
        lifecycleScope.launch {
            val ok = withContext(Dispatchers.IO) {
                try {
                    val out = contentResolver.openOutputStream(uri, "wt") ?: return@withContext false
                    out.use { PasswordsTransfer.writeEncrypted(snapshot, password, it) }
                    true
                } catch (_: Exception) {
                    false
                } finally {
                    password.fill('\u0000')
                }
            }
            toast(if (ok) R.string.passwords_exported else R.string.passwords_export_failed)
        }
    }

    private fun exportCsv(uri: Uri) {
        val snapshot = uiState.entries
        lifecycleScope.launch {
            val ok = withContext(Dispatchers.IO) {
                try {
                    val out = contentResolver.openOutputStream(uri, "wt") ?: return@withContext false
                    out.use { it.write(PasswordsTransfer.toCsv(snapshot).toByteArray(Charsets.UTF_8)) }
                    true
                } catch (_: Exception) {
                    false
                }
            }
            toast(if (ok) R.string.passwords_exported else R.string.passwords_export_failed)
        }
    }

    private fun importFrom(uri: Uri) {
        uiState.importProgress = ImportProgress(R.string.passwords_import_reading)
        lifecycleScope.launch {
            val bytes = withContext(Dispatchers.IO) {
                try {
                    contentResolver.openInputStream(uri)?.use { PasswordsTransfer.readLimited(it) }
                } catch (_: Exception) {
                    null
                }
            }
            if (bytes == null) {
                toast(R.string.passwords_import_failed)
                return@launch
            }
            if (PasswordsTransfer.isEncryptedContainer(bytes)) {
                uiState.importPasswordWrong = false
                uiState.importBytes = bytes
                return@launch
            }
            val parsed = withContext(Dispatchers.IO) {
                try {
                    Result.success(PasswordsTransfer.parseCsv(String(bytes, Charsets.UTF_8)))
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
            parsed.onSuccess { finishImport(it) }.onFailure {
                toast(if (it is UnsupportedPasswordFileException) R.string.passwords_import_unsupported else R.string.passwords_import_failed)
            }
        }.invokeOnCompletion { uiState.importProgress = null }
    }

    private fun importEncrypted(bytes: ByteArray, password: CharArray) {
        uiState.importProgress = ImportProgress(R.string.passwords_import_decrypting)
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    Result.success(PasswordsTransfer.readEncrypted(bytes, password))
                } catch (e: Exception) {
                    Result.failure(e)
                } finally {
                    password.fill('\u0000')
                }
            }
            result.onSuccess {
                uiState.importBytes = null
                finishImport(it)
            }.onFailure {
                when (it) {
                    is WrongBackupPasswordException -> uiState.importPasswordWrong = true
                    is InvalidBackupFileException -> {
                        uiState.importBytes = null
                        toast(R.string.passwords_import_failed)
                    }
                    else -> {
                        uiState.importBytes = null
                        toast(R.string.passwords_import_failed)
                    }
                }
            }
        }.invokeOnCompletion { uiState.importProgress = null }
    }

    private suspend fun finishImport(entries: List<PasswordEntry>) {
        if (entries.isEmpty()) {
            toast(R.string.passwords_import_empty)
            return
        }
        uiState.importProgress = ImportProgress(R.string.passwords_import_saving, 0, entries.size)
        val summary = withContext(Dispatchers.IO) {
            PasswordManager.importEntries(applicationContext, entries) { done, total ->
                uiState.importProgress = ImportProgress(R.string.passwords_import_saving, done, total)
            }
        }
        loadEntries()
        Toast.makeText(
            this,
            getString(R.string.passwords_import_done, summary.imported, summary.duplicates),
            Toast.LENGTH_LONG
        ).show()
    }

    private fun toast(resId: Int) = Toast.makeText(this, resId, Toast.LENGTH_SHORT).show()
}
