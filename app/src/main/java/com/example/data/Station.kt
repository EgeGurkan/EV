package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stations")
data class Station(
    @PrimaryKey val id: String,
    val name: String,
    val isFavorite: Boolean = false,
    val acPrice: String?, 
    val dcPrice: String?,
    val hpcPrice: String?,
    val dcPriceOther: String? = null, 
    val hpcPriceOther: String? = null,
    val displayOrder: Int = 0,
    // İşgaliye bedeli (fee for staying plugged in after charging): true = var, false = yok, null = bilinmiyor
    val parkingFee: Boolean? = null
)
