package com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.walletless.walletlessApp.domain.Location

@Entity(tableName = "scanned_loyalty_cards_locations")
data class LocationEntity(
    @PrimaryKey(autoGenerate = true)
    val locationId: Int = 0,
    val longitude: Double,
    val latitude: Double,
    val cardId: String
    )

fun LocationEntity.toLocation(): Location {
    return Location(
        latitude = latitude,
        longitude = longitude
    )
}