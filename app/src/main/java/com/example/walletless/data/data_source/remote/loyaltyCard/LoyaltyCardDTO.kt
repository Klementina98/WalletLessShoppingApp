package com.example.walletless.data.data_source.remote.loyaltyCard

import com.example.walletless.domain.LoyaltyCard

data class LoyaltyCardDTO (
    val id: String = "",
    val name: String = "",
    val locations: List<LocationDTO> = emptyList()) {

    constructor() : this("", "", emptyList())
}

fun LoyaltyCardDTO.toDomainModel(): LoyaltyCard{
    return LoyaltyCard(
        id = id,
        name = name,
        locations = locations.map { it.toDomainModel() }
    )
}