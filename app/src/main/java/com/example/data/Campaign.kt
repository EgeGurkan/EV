package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "campaigns")
data class Campaign(
    @PrimaryKey val title: String,
    val description: String,
    val companyName: String,
    val isNew: Boolean = true,
    val promoCode: String? = null,
    val detailedDescription: String? = null
)
