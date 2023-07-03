package com.walletless.walletlessApp.data.data_source.remote.loyaltyCard

import com.walletless.walletlessApp.domain.Location

data class LocationDTO(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
) {
    constructor() : this(0.0, 0.0)
}
fun LocationDTO.toDomainModel(): Location {
    return Location(
        latitude = latitude,
        longitude = longitude
    )
}