package com.example.walletless.domain

import com.example.walletless.data.data_source.local.scannedLoyaltyCard.ScannedCardWithLocations
import com.example.walletless.data.data_source.local.scannedLoyaltyCard.ScannedCardEntity
import com.example.walletless.presentation.camera.BarcodeType

data class ScannedCard(
    val cardId: String,
    val name: String,
    var imageUrl: String,
    val locations: List<Location>,
    var scannedCode: String,
    var typeOfCode: BarcodeType,
    var distanceFromUser: Double = 0.0  // Add this property for distance from the user's location
)

fun ScannedCard.toScannedCardWithLocations(): ScannedCardWithLocations {
    return ScannedCardWithLocations(
        scannedCardEntity = ScannedCardEntity(cardId = cardId, name = name, imageUrl = imageUrl, scannedCode = scannedCode, typeOfCode = typeOfCode),
        locations = locations.map {
            it.toLocationEntity(cardId)
        }
    )
}
