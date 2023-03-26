package com.example.walletless.domain

import com.example.walletless.data.data_source.local.scannedLoyaltyCard.ScannedCardWithLocations
import com.example.walletless.data.data_source.local.scannedLoyaltyCard.ScannedCardEntity

data class ScannedCardWithLocationsDomain(
    val cardId: String,
    val name: String,
    var imageUrl: String,
    val locations: List<Location>,
    var scannedCode: String,
    var typeOfCode: String,
)

fun ScannedCardWithLocationsDomain.toScannedCardWithLocations(): ScannedCardWithLocations {
    return ScannedCardWithLocations(
        scannedCardEntity = ScannedCardEntity(cardId = cardId, name = name, imageUrl = imageUrl, scannedCode = scannedCode, typeOfCode = typeOfCode),
        locations = locations.map {
            it.toLocationEntity(cardId)
        }
    )
}
