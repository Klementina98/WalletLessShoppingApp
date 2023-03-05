package com.example.walletless.domain

data class LoyaltyCard(
    val id: String = "",
    val name: String = "",
    val locations: List<Location> = emptyList()
) {

}