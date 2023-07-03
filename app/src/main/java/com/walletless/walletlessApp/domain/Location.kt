package com.walletless.walletlessApp.domain

import android.os.Parcelable
import com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard.LocationEntity
import kotlinx.parcelize.Parcelize

@Parcelize
data class Location(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
):Parcelable

fun Location.toLocationEntity(cardId: String): LocationEntity {
    return LocationEntity(
        longitude = longitude,
        latitude = latitude,
        cardId = cardId
    )
}
