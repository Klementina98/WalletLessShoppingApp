package com.example.walletless.data.data_source.local.scannedLoyaltyCard

import androidx.room.Entity
@Entity(tableName = "scanned_loyalty_cards_locations")
data class LocationEntity(
    val longitude: Double,
    val latitude: Double
)