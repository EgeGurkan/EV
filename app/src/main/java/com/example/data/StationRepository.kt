package com.example.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class StationRepository(private val dao: AppDao) {

    private val api: ChargingStationApi = MockChargingStationApi()

    val allStations: Flow<List<Station>> = dao.getAllStations()
    val favoriteStations: Flow<List<Station>> = dao.getFavoriteStations()
    val allCampaigns: Flow<List<Campaign>> = dao.getAllCampaigns()

    suspend fun toggleFavorite(stationId: String, isFavorite: Boolean) {
        dao.updateFavoriteStatus(stationId, isFavorite)
    }

    suspend fun markCampaignsAsRead() {
        dao.markCampaignsAsRead()
    }

    suspend fun initialPopulateIfEmpty() {
        val current = dao.getAllStations().first()
        if (current.isEmpty()) {
            val initial = api.fetchRealTimePrices()
            dao.insertStations(initial)
            
            val initialCampaigns = api.fetchCampaigns()
            dao.insertCampaigns(initialCampaigns)
        }
    }

    suspend fun refreshData(): Boolean {
        return try {
            val fetchedStations = api.fetchRealTimePrices()
            val currentFavorites = dao.getFavoriteStations().first().map { it.id }.toSet()
            
            // Maintain favorite status during update (Normally backend returns just data, client merges state)
            val stationsToSave = fetchedStations.map { station ->
                if (currentFavorites.contains(station.id)) station.copy(isFavorite = true) else station
            }
            
            dao.updateAllStations(stationsToSave)
            
            // Refresh campaigns
            val campaigns = api.fetchCampaigns()
            dao.updateAllCampaigns(campaigns)
            
            false // return false since we don't want a "new campaign" notification here
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
