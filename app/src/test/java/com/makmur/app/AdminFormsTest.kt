package com.makmur.app

import com.makmur.app.data.ApiClient
import com.makmur.app.ui.format.formatDate
import com.makmur.app.ui.format.formatDateTime
import com.makmur.app.ui.format.formatDay
import com.makmur.app.ui.format.formatRupiah
import com.makmur.app.ui.screen.admin.CategoryForm
import com.makmur.app.ui.screen.admin.MenuForm
import com.makmur.app.ui.screen.admin.PlaceForm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class AdminFormsTest {
    private val today = LocalDate.of(2026, 12, 24)
    private val menu = MenuForm(name = "Soto Ayam", price = "14000", verifiedAt = today)

    @Test
    fun placeNeedsNameAndAddress() {
        assertEquals(setOf("name", "address"), PlaceForm(name = "  ", address = "").errors().keys)
        assertTrue(PlaceForm(name = "Warung 1", address = "Jl. Uji").errors().isEmpty())
    }

    @Test
    fun openingHoursAndPlacePhotoAreOptional() {
        val place = PlaceForm(name = "Warung 1", address = "Jl. Uji", openingHours = "Setiap hari, 07.00–21.00")
        assertTrue(place.copy(photoUrl = "/uploads/a.jpg").errors().isEmpty())
        assertEquals(setOf("opening_hours"), place.copy(openingHours = "a".repeat(101)).errors().keys)
        assertEquals(setOf("photo_url"), place.copy(photoUrl = "warung.jpg").errors().keys)
    }

    @Test
    fun categoryNameIsRequired() {
        assertEquals(setOf("name"), CategoryForm(name = " ").errors().keys)
        assertTrue(CategoryForm(name = "Asin & Gurih").errors().isEmpty())
    }

    @Test
    fun wrongPricesAreRejected() {
        for (price in listOf("", "abc", "-1", "0", "15.000", "1500,5", "10000001")) {
            assertEquals(price, setOf("price"), menu.copy(price = price).errors(today).keys)
        }
        assertTrue(menu.errors(today).isEmpty())
    }

    @Test
    fun futureDateAndUnsafePhotoAreRejected() {
        assertEquals(setOf("verified_at"), menu.copy(verifiedAt = today.plusDays(1)).errors(today).keys)
        assertEquals(setOf("photo_url"), menu.copy(photoUrl = "http://example.com/a.jpg").errors(today).keys)
    }

    @Test
    fun uploadedPhotoIsAcceptedAndOpenedFromServer() {
        assertTrue(menu.copy(photoUrl = "/uploads/a.jpg").errors(today).isEmpty())
        assertTrue(ApiClient.photoAddress("/uploads/a.jpg").matches(Regex("http://[^/]+/uploads/a.jpg")))
        assertEquals("https://example.com/a.jpg", ApiClient.photoAddress("https://example.com/a.jpg"))
    }

    @Test
    fun priceAndDateUseIndonesianFormat() {
        assertEquals("Rp25.000", formatRupiah(25000))
        assertEquals("15 Desember 2026", formatDate("2026-12-15"))
        assertEquals("15 Desember 2026, 09.05", formatDateTime("2026-12-15T09:05"))
        assertEquals("15 Des", formatDay("2026-12-15", today))
        assertEquals("15 Des 2025", formatDay("2025-12-15", today))
    }
}
