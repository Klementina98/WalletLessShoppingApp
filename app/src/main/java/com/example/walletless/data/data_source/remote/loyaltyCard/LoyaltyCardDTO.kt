package com.example.walletless.data.data_source.remote.loyaltyCard

data class LoyaltyCardDTO (
    val id: String = "",
    val name: String = "",
    val locations: List<LocationDTO> = emptyList()) {

    constructor() : this("", "", emptyList())
}