package com.walletless.walletlessApp.domain

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private const val EARTH_RADIUS_KM = 6371.0

/** Great-circle distance between two coordinates in kilometers (haversine formula). */
fun distanceInKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return EARTH_RADIUS_KM * c
}

/**
 * Returns the cards with [ScannedCard.distanceFromUser] set to the distance to their closest
 * location, ordered nearest first. Cards without locations get a distance of 0.0.
 * If the user location is unknown the cards are returned unchanged.
 */
fun List<ScannedCard>.sortedByDistanceFrom(userLatitude: Double?, userLongitude: Double?): List<ScannedCard> {
    if (userLatitude == null || userLongitude == null) return this
    return map { card ->
        val distance = card.locations
            .minOfOrNull { distanceInKm(userLatitude, userLongitude, it.latitude, it.longitude) }
            ?: 0.0
        card.copy(distanceFromUser = distance)
    }.sortedBy { it.distanceFromUser }
}
