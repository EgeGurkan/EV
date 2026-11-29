package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM stations ORDER BY displayOrder ASC")
    fun getAllStations(): Flow<List<Station>>

    @Query("SELECT * FROM stations WHERE isFavorite = 1 ORDER BY displayOrder ASC")
    fun getFavoriteStations(): Flow<List<Station>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStations(stations: List<Station>)
    
    @Query("DELETE FROM stations")
    suspend fun clearStations()

    @Transaction
    suspend fun updateAllStations(stations: List<Station>) {
        clearStations()
        insertStations(stations)
    }

    @Update
    suspend fun updateStation(station: Station)
    
    @Query("UPDATE stations SET isFavorite = :isFavorite WHERE id = :stationId")
    suspend fun updateFavoriteStatus(stationId: String, isFavorite: Boolean)

    @Query("SELECT * FROM campaigns")
    fun getAllCampaigns(): Flow<List<Campaign>>
    
    @Query("DELETE FROM campaigns")
    suspend fun clearCampaigns()
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaigns(campaigns: List<Campaign>)

    @Transaction
    suspend fun updateAllCampaigns(campaigns: List<Campaign>) {
        clearCampaigns()
        insertCampaigns(campaigns)
    }
    
    @Query("UPDATE campaigns SET isNew = 0")
    suspend fun markCampaignsAsRead()
}
