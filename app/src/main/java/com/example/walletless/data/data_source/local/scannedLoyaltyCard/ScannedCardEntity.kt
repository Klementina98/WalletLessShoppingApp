package com.example.walletless.data.data_source.local.scannedLoyaltyCard

import androidx.compose.ui.graphics.ImageBitmap
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "scanned_loyalty_cards")
data class ScannedCardEntity(
    @PrimaryKey val id: String,
    val name: String,
    val imageUrl: String,
    val image: ImageBitmap? = null,
    @Embedded val locations: List<LocationEntity>,
    val scannedCode: String,
    val typeOfCode: String
)