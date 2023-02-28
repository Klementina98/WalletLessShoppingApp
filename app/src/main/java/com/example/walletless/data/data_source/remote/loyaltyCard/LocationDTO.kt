package com.example.walletless.data.data_source.remote.loyaltyCard

data class LocationDTO(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
) {
    constructor() : this(0.0, 0.0)
}