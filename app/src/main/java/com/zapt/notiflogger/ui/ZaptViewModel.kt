package com.zapt.notiflogger.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zapt.notiflogger.ZaptApp
import com.zapt.notiflogger.data.AppFilterItem
import com.zapt.notiflogger.data.NotificationEntity
import com.zapt.notiflogger.data.ZaptSettings
import com.zapt.notiflogger.util.ExportHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ZaptViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as ZaptApp
    private val dao = app.database.notificationDao()
    private val prefs = app.preferences

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedPackage = MutableStateFlow<String?>(null)
    val selectedPackage: StateFlow<String?> = _selectedPackage.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val settings: StateFlow<ZaptSettings> = prefs.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ZaptSettings()
    )

    val appFilters: StateFlow<List<AppFilterItem>> = dao.observeAppFilters().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val notifications: StateFlow<List<NotificationEntity>> = combine(
        _searchQuery,
        _selectedPackage
    ) { query, pkg ->
        query.trim() to pkg
    }.flatMapLatest { (query, pkg) ->
        val ftsQuery = buildFtsQuery(query)
        when {
            ftsQuery != null && pkg != null -> dao.searchFtsByPackage(ftsQuery, pkg)
            ftsQuery != null -> dao.searchFts(ftsQuery)
            pkg != null -> dao.observeByPackage(pkg)
            else -> dao.observeRecent()
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private fun buildFtsQuery(raw: String): String? {
        if (raw.isBlank()) return null
        val tokens = raw.split(Regex("\\s+"))
            .map { it.replace(Regex("[^\\p{L}\\p{N}_]"), "") }
            .filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return null
        return tokens.joinToString(" ") { "$it*" }
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
    }

    fun selectPackage(pkg: String?) {
        _selectedPackage.value = if (_selectedPackage.value == pkg) null else pkg
    }

    fun deleteNotification(id: Long) {
        viewModelScope.launch { dao.deleteById(id) }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            dao.clearAll()
            _selectedPackage.value = null
            _statusMessage.value = "Notification log cleared"
        }
    }

    fun setLoggingEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setLoggingEnabled(enabled) }
    }

    fun setIgnoreOngoing(ignore: Boolean) {
        viewModelScope.launch { prefs.setIgnoreOngoing(ignore) }
    }

    fun setRetentionDays(days: Int) {
        viewModelScope.launch { prefs.setRetentionDays(days) }
    }

    fun setBiometricLock(enabled: Boolean) {
        viewModelScope.launch { prefs.setBiometricLock(enabled) }
    }

    fun toggleIgnoredPackage(pkg: String) {
        viewModelScope.launch { prefs.toggleIgnoredPackage(pkg) }
    }

    fun exportToJson(uri: Uri) {
        viewModelScope.launch {
            val all = dao.getAllForExport()
            val result = ExportHelper.writeJsonToUri(app, uri, all)
            _statusMessage.value = result.fold(
                onSuccess = { count -> "Exported $count notifications to JSON" },
                onFailure = { err -> "Export failed: ${err.message}" }
            )
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
