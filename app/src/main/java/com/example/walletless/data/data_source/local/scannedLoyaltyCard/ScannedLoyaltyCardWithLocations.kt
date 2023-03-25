package com.example.walletless.data.data_source.local.scannedLoyaltyCard

import androidx.room.Embedded
import androidx.room.Relation
import com.example.walletless.domain.LoyaltyCardWithLocationsDomain

data class ScannedLoyaltyCardWithLocations(
    @Embedded val scannedCardEntity: ScannedCardEntity,
    @Relation(
        parentColumn = "cardId",
        entityColumn = "cardId"
    )
    val locations: List<LocationEntity>
)

fun ScannedLoyaltyCardWithLocations.toLoyaltyCardWithLocationsDomain() : LoyaltyCardWithLocationsDomain{
    return LoyaltyCardWithLocationsDomain(
        cardId = scannedCardEntity.cardId,
        name = scannedCardEntity.name,
        imageUrl = scannedCardEntity.imageUrl,
        scannedCode = scannedCardEntity.scannedCode,
        typeOfCode = scannedCardEntity.typeOfCode,
        locations = locations.map {
            it.toLocation()
        }
    )
}