package com.walletless.walletlessApp.data.data_source.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * One-off repair of location rows left behind by older versions of the app, which did not delete
 * a card's locations together with the card and added a new set of locations on every save.
 * Idempotent and cheap, so it is safe to run every time the database is opened.
 */
object ScannedCardLocationsCleanup : RoomDatabase.Callback() {

    private const val DELETE_ORPHANED_LOCATIONS =
        "DELETE FROM scanned_loyalty_cards_locations " +
                "WHERE cardId NOT IN (SELECT cardId FROM scanned_loyalty_cards)"

    private const val DELETE_DUPLICATE_LOCATIONS =
        "DELETE FROM scanned_loyalty_cards_locations WHERE locationId NOT IN (" +
                "SELECT MIN(locationId) FROM scanned_loyalty_cards_locations " +
                "GROUP BY cardId, latitude, longitude)"

    override fun onOpen(db: SupportSQLiteDatabase) {
        run(db)
    }

    fun run(db: SupportSQLiteDatabase) {
        db.execSQL(DELETE_ORPHANED_LOCATIONS)
        db.execSQL(DELETE_DUPLICATE_LOCATIONS)
    }
}
