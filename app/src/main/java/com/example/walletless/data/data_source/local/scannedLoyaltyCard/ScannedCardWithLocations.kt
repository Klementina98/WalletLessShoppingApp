package com.example.walletless.data.data_source.local.scannedLoyaltyCard

import androidx.room.Embedded
import androidx.room.Relation
import com.example.walletless.domain.ScannedCardWithLocationsDomain

data class ScannedCardWithLocations(
    @Embedded val scannedCardEntity: ScannedCardEntity,
    @Relation(
        parentColumn = "cardId",
        entityColumn = "cardId"
    )
    val locations: List<LocationEntity>
)

fun ScannedCardWithLocations.toLoyaltyCardWithLocationsDomain() : ScannedCardWithLocationsDomain{
    return ScannedCardWithLocationsDomain(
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