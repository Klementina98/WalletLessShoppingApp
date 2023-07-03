package com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.walletless.walletlessApp.presentation.camera.BarcodeType

@Entity(tableName = "scanned_loyalty_cards")
data class ScannedCardEntity(
    @PrimaryKey
    val cardId: String,
    val name: String,
    val imageUrl: String,
    val scannedCode: String,
    val typeOfCode: BarcodeType
)