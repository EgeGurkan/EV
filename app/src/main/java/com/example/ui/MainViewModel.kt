package com.example.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.App
import com.example.data.Campaign
import com.example.data.SettingsRepository
import com.example.data.Station
import com.example.data.StationRepository
import com.example.worker.UpdateWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class UiState(
    val selectedFilters: Set<ChargeType> = setOf(ChargeType.AC, ChargeType.DC, ChargeType.HPC),
    val isRefreshing: Boolean = false,
    val searchQuery: String = "",
    val hasUnreadCampaigns: Boolean = false,
    val stations: List<Station> = emptyList(),
    val favoriteStations: List<Station> = emptyList(),
    val campaigns: List<Campaign> = emptyList(),
    val themeMode: Int = 1, // 1: Light, 2: Dark, 3: OLED
    val notificationsEnabled: Boolean = false,
    val refreshOnStartup: Boolean = true,
    val refreshInterval: Int = 15, // 0: None, 5, 15, 30, 60 minutes
    val lastUpdatedTime: String = "19:00"
)

enum class ChargeType { AC, DC, HPC }

data class CombinedParams(
    val filters: Set<ChargeType>,
    val isRefreshing: Boolean,
    val searchQuery: String,
    val lastUpdated: String
)

class MainViewModel(
    private val app: Application,
    private val stationRepository: StationRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _selectedFilters = MutableStateFlow(setOf(ChargeType.AC, ChargeType.DC, ChargeType.HPC))
    private val _isRefreshing = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")
    private val _lastUpdatedTime = MutableStateFlow(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()))

    val uiState: StateFlow<UiState> = combine(
        combine(_selectedFilters, _isRefreshing, _searchQuery, _lastUpdatedTime) { f, r, q, u -> 
            CombinedParams(f, r, q, u) 
        },
        combine(stationRepository.allStations, stationRepository.favoriteStations, stationRepository.allCampaigns) { a, f, c -> 
            Triple(a, f, c) 
        },
        combine(settingsRepository.themeModeFlow, settingsRepository.notificationsEnabledFlow, settingsRepository.refreshOnStartupFlow, settingsRepository.refreshIntervalFlow) { t, n, rs, ri -> 
            listOf(t, n, rs, ri) 
        }
    ) { params, data, settings ->
        UiState(
            selectedFilters = params.filters,
            isRefreshing = params.isRefreshing,
            searchQuery = params.searchQuery,
            hasUnreadCampaigns = data.third.any { it.isNew },
            stations = filterStations(data.first, params.filters, params.searchQuery),
            favoriteStations = filterStations(data.second, params.filters, params.searchQuery),
            campaigns = data.third,
            themeMode = settings[0] as Int,
            notificationsEnabled = settings[1] as Boolean,
            refreshOnStartup = settings[2] as Boolean,
            refreshInterval = settings[3] as Int,
            lastUpdatedTime = params.lastUpdated
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState())

    init {
        // App background work removed.
        val workManager = WorkManager.getInstance(app)
        workManager.cancelUniqueWork("UpdateWorker")

        viewModelScope.launch {
            stationRepository.initialPopulateIfEmpty()
        }
        
        viewModelScope.launch {
            settingsRepository.refreshOnStartupFlow.collect { refreshOnStartup ->
                if (refreshOnStartup) {
                    refreshData()
                }
            }
        }
        
        viewModelScope.launch {
            settingsRepository.refreshIntervalFlow.collectLatest { interval ->
                if (interval > 0) {
                    while (true) {
                        delay(interval * 60 * 1000L)
                        refreshData()
                    }
                }
            }
        }
    }

    private fun filterStations(stations: List<Station>, filters: Set<ChargeType>, query: String): List<Station> {
        return stations.filter { station ->
            val matchesQuery = query.isEmpty() || station.name.contains(query, ignoreCase = true)
            val hasSelectedType = (filters.contains(ChargeType.AC) && !station.acPrice.isNullOrBlank()) ||
                                  (filters.contains(ChargeType.DC) && (!station.dcPrice.isNullOrBlank() || !station.dcPriceOther.isNullOrBlank())) ||
                                  (filters.contains(ChargeType.HPC) && (!station.hpcPrice.isNullOrBlank() || !station.hpcPriceOther.isNullOrBlank()))
            matchesQuery && hasSelectedType
        }
    }

    fun toggleFilter(type: ChargeType) {
        val current = _selectedFilters.value.toMutableSet()
        if (current.contains(type)) {
            if (current.size > 1) current.remove(type) // Ensure at least one filter is active
        } else {
            current.add(type)
        }
        _selectedFilters.value = current
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(stationId: String, isFavorite: Boolean) {
        viewModelScope.launch {
            stationRepository.toggleFavorite(stationId, isFavorite)
        }
    }

    fun refreshData() {
        if (_isRefreshing.value) return
        _isRefreshing.value = true
        _searchQuery.value = ""
        viewModelScope.launch {
            stationRepository.refreshData()
            _lastUpdatedTime.value = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            _isRefreshing.value = false
        }
    }

    fun markCampaignsRead() {
        viewModelScope.launch {
            stationRepository.markCampaignsAsRead()
        }
    }

    fun setThemeMode(mode: Int) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setNotificationsEnabled(enabled)
        }
    }
    
    fun setRefreshOnStartup(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setRefreshOnStartup(enabled)
        }
    }
    
    fun setRefreshInterval(interval: Int) {
        viewModelScope.launch {
            settingsRepository.setRefreshInterval(interval)
        }
    }
}

class MainViewModelFactory(
    private val app: Application,
    private val stationRepository: StationRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(app, stationRepository, settingsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
