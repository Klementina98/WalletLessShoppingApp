package com.example.walletless.domain

import com.example.walletless.data.data_source.local.scannedLoyaltyCard.ScannedLoyaltyCardWithLocations
import com.example.walletless.data.data_source.local.scannedLoyaltyCard.ScannedCardEntity


data class LoyaltyCardWithLocationsDomain(
    val cardId: String,
    val name: String,
    var imageUrl: String,
    val locations: List<Location>,
    var scannedCode: String,
    var typeOfCode: String,
)

fun LoyaltyCardWithLocationsDomain.toLoyaltyCardWithLocations(): ScannedLoyaltyCardWithLocations {
    return ScannedLoyaltyCardWithLocations(
        scannedCardEntity = ScannedCardEntity(cardId = cardId, name = name, imageUrl = imageUrl, scannedCode = scannedCode, typeOfCode = typeOfCode),
        locations = locations.map {
            it.toLocationEntity(cardId)
        }
    )
}
