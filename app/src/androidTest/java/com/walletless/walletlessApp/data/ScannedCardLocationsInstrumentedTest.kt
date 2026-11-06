package com.walletless.walletlessApp.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.walletless.walletlessApp.data.data_source.local.ScannedCardLocationsCleanup
import com.walletless.walletlessApp.data.data_source.local.scannedLoyaltyCard.ScannedCardLocalDataSourceImpl
import com.walletless.walletlessApp.data.repository.ScannedCardRepositoryImpl
import com.walletless.walletlessApp.di.WalletLessDatabase
import com.walletless.walletlessApp.domain.Location
import com.walletless.walletlessApp.domain.ScannedCard
import com.walletless.walletlessApp.presentation.camera.BarcodeType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScannedCardLocationsInstrumentedTest {

    private lateinit var db: WalletLessDatabase
    private lateinit var repository: ScannedCardRepositoryImpl

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, WalletLessDatabase::class.java).build()
        repository = ScannedCardRepositoryImpl(ScannedCardLocalDataSourceImpl(db.loyaltyCardsDao()))
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun count(table: String): Int =
        db.openHelper.readableDatabase.query("SELECT COUNT(*) FROM $table").use {
            it.moveToFirst()
            it.getInt(0)
        }

    private fun cards() = count("scanned_loyalty_cards")
    private fun locationRows() = count("scanned_loyalty_cards_locations")

    private fun card(id: String, vararg locations: Location) = ScannedCard(
        cardId = id,
        name = id,
        imageUrl = "",
        locations = locations.toList(),
        scannedCode = "123",
        typeOfCode = BarcodeType.QR_CODE
    )

    private val twoLocations = arrayOf(Location(44.0, 20.0), Location(45.0, 21.0))

    @Test
    fun deletingACardRemovesItsLocations() = runBlocking {
        repository.saveScannedCard(card("m1", *twoLocations))

        // delete the way the UI does: with the domain object read back from the repository
        repository.deleteScannedCard(repository.getScannedCards().first().single())

        assertEquals(0, cards())
        assertEquals(0, locationRows())
    }

    @Test
    fun savingTheSameCardAgainDoesNotDuplicateLocations() = runBlocking {
        repeat(3) { repository.saveScannedCard(card("m1", *twoLocations)) }

        assertEquals(1, cards())
        assertEquals(2, locationRows())
        assertEquals(2, repository.getScannedCards().first().single().locations.size)
    }

    @Test
    fun savingAgainReplacesTheLocations() = runBlocking {
        repository.saveScannedCard(card("m1", *twoLocations))

        repository.saveScannedCard(card("m1", Location(10.0, 10.0)))

        assertEquals(
            listOf(Location(10.0, 10.0)),
            repository.getScannedCards().first().single().locations
        )
    }

    @Test
    fun deletingOneCardKeepsTheLocationsOfOthers() = runBlocking {
        repository.saveScannedCard(card("m1", *twoLocations))
        repository.saveScannedCard(card("m2", Location(1.0, 1.0)))

        repository.deleteScannedCard(card("m1", *twoLocations))

        val remaining = repository.getScannedCards().first().single()
        assertEquals("m2", remaining.cardId)
        assertEquals(listOf(Location(1.0, 1.0)), remaining.locations)
        assertEquals(1, locationRows())
    }

    @Test
    fun cardWithoutLocationsCanBeSavedAndDeleted() = runBlocking {
        repository.saveScannedCard(card("unknown"))
        assertEquals(1, cards())

        repository.deleteScannedCard(card("unknown"))

        assertEquals(0, cards())
        assertEquals(0, locationRows())
    }

    @Test
    fun cleanupRemovesOrphansAndDuplicatesButKeepsValidLocations() = runBlocking {
        // state left behind by older app versions
        val sqlite = db.openHelper.writableDatabase
        sqlite.execSQL("INSERT INTO scanned_loyalty_cards VALUES ('m1','m1','','123','QR_CODE')")
        // valid distinct locations of m1, plus duplicates created by repeated saves
        sqlite.execSQL("INSERT INTO scanned_loyalty_cards_locations (longitude, latitude, cardId) VALUES (20.0, 44.0, 'm1')")
        sqlite.execSQL("INSERT INTO scanned_loyalty_cards_locations (longitude, latitude, cardId) VALUES (21.0, 45.0, 'm1')")
        sqlite.execSQL("INSERT INTO scanned_loyalty_cards_locations (longitude, latitude, cardId) VALUES (20.0, 44.0, 'm1')")
        sqlite.execSQL("INSERT INTO scanned_loyalty_cards_locations (longitude, latitude, cardId) VALUES (21.0, 45.0, 'm1')")
        // orphans of a card that was deleted
        sqlite.execSQL("INSERT INTO scanned_loyalty_cards_locations (longitude, latitude, cardId) VALUES (5.0, 5.0, 'gone')")
        sqlite.execSQL("INSERT INTO scanned_loyalty_cards_locations (longitude, latitude, cardId) VALUES (6.0, 6.0, 'gone')")
        assertEquals(6, locationRows())

        ScannedCardLocationsCleanup.run(sqlite)

        assertEquals(1, cards())
        assertEquals(2, locationRows())
        assertEquals(
            setOf(Location(44.0, 20.0), Location(45.0, 21.0)),
            repository.getScannedCards().first().single().locations.toSet()
        )
    }

    @Test
    fun cleanupOnAHealthyDatabaseChangesNothing() = runBlocking {
        repository.saveScannedCard(card("m1", *twoLocations))

        ScannedCardLocationsCleanup.run(db.openHelper.writableDatabase)
        ScannedCardLocationsCleanup.run(db.openHelper.writableDatabase)

        assertEquals(1, cards())
        assertEquals(2, locationRows())
    }

    @Test
    fun cleanupRunsWhenAnExistingDatabaseIsOpened() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "cleanup_on_open_test.db"
        context.deleteDatabase(name)
        try {
            // an "old" database containing orphaned and duplicated locations
            val old = Room.databaseBuilder(context, WalletLessDatabase::class.java, name).build()
            old.openHelper.writableDatabase.apply {
                execSQL("INSERT INTO scanned_loyalty_cards VALUES ('m1','m1','','123','QR_CODE')")
                execSQL("INSERT INTO scanned_loyalty_cards_locations (longitude, latitude, cardId) VALUES (20.0, 44.0, 'm1')")
                execSQL("INSERT INTO scanned_loyalty_cards_locations (longitude, latitude, cardId) VALUES (20.0, 44.0, 'm1')")
                execSQL("INSERT INTO scanned_loyalty_cards_locations (longitude, latitude, cardId) VALUES (5.0, 5.0, 'gone')")
            }
            old.close()

            // opening it again with the app's callback repairs it
            val reopened = Room.databaseBuilder(context, WalletLessDatabase::class.java, name)
                .addCallback(ScannedCardLocationsCleanup)
                .build()
            try {
                val rows = reopened.openHelper.readableDatabase
                    .query("SELECT COUNT(*) FROM scanned_loyalty_cards_locations").use {
                        it.moveToFirst()
                        it.getInt(0)
                    }
                assertEquals(1, rows)
            } finally {
                reopened.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
    }
}
