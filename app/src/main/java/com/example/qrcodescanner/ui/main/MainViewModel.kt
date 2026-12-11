package com.example.qrcodescanner.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.qrcodescanner.data.local.db.AppDatabase
import com.example.qrcodescanner.data.local.preferences.UserPreferencesRepository
import com.example.qrcodescanner.data.repository.QrRepository
import com.example.qrcodescanner.domain.model.QrDesignConfig
import com.example.qrcodescanner.domain.model.QrItem
import com.example.qrcodescanner.domain.model.QrType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val repository: QrRepository

    init {
        val database = AppDatabase.getDatabase(application)
        val prefs = UserPreferencesRepository(application)
        repository = QrRepository(database, prefs)
    }

    val scannedCount: StateFlow<Int> = repository.scannedCount.stateIn(viewModelScope, SharingStarted.Lazily, 0)
    val createdCount: StateFlow<Int> = repository.createdCount.stateIn(viewModelScope, SharingStarted.Lazily, 0)
    val allItems: StateFlow<List<QrItem>> = repository.allItems.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val scannedItems: StateFlow<List<QrItem>> = repository.scannedItems.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val createdItems: StateFlow<List<QrItem>> = repository.createdItems.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val favoriteItems: StateFlow<List<QrItem>> = repository.favoriteItems.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val isProEntitled: StateFlow<Boolean> = repository.userPreferences.isProEntitledFlow.stateIn(viewModelScope, SharingStarted.Lazily, false)
    val themeFlow: StateFlow<String> = repository.userPreferences.themeFlow.stateIn(viewModelScope, SharingStarted.Lazily, "DARK")

    // Current creation setup
    private val _selectedTypeForCreate = MutableStateFlow<QrType>(QrType.WEBSITE)
    val selectedTypeForCreate: StateFlow<QrType> = _selectedTypeForCreate.asStateFlow()

    private val _createPayloadContent = MutableStateFlow<String>("https://aperture.design")
    val createPayloadContent: StateFlow<String> = _createPayloadContent.asStateFlow()

    private val _currentDesignConfig = MutableStateFlow(QrDesignConfig())
    val currentDesignConfig: StateFlow<QrDesignConfig> = _currentDesignConfig.asStateFlow()

    fun setCreateSetup(type: QrType, content: String) {
        _selectedTypeForCreate.value = type
        _createPayloadContent.value = content
    }

    fun updateDesignConfig(config: QrDesignConfig) {
        _currentDesignConfig.value = config
    }

    fun saveQrItem(title: String, content: String, type: QrType, isCreated: Boolean, config: QrDesignConfig? = null) {
        viewModelScope.launch {
            val item = QrItem(
                title = title,
                content = content,
                type = type,
                isCreated = isCreated,
                designConfig = config
            )
            repository.saveItem(item)
        }
    }

    fun toggleFavorite(item: QrItem) {
        viewModelScope.launch {
            repository.updateItem(item.copy(isFavorite = !item.isFavorite))
        }
    }

    fun deleteItem(item: QrItem) {
        viewModelScope.launch {
            repository.deleteItem(item)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAllHistory()
        }
    }

    fun setProEntitled(entitled: Boolean) {
        viewModelScope.launch {
            repository.userPreferences.setProEntitled(entitled)
        }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            repository.userPreferences.setLanguage(lang)
        }
    }

    fun setTheme(theme: String) {
        viewModelScope.launch {
            repository.userPreferences.setTheme(theme)
        }
    }
}
