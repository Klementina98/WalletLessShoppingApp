package com.example.walletless.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
@Parcelize
data class LoyaltyCard(
    val id: String = "",
    val name: String = "",
    val imageUrl: String = "",
    val locations: List<Location> = emptyList(),
    val websiteURL: String,
): Parcelable {

}