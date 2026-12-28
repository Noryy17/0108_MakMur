package com.makmur.app

import com.makmur.app.data.catalog.FoodPlace
import com.makmur.app.ui.screen.favorite.FavoriteFilters
import com.makmur.app.ui.screen.favorite.NoteForm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FavoriteFormTest {
    private val place = FoodPlace(1, "Warung Uji", "Jl. Uji")

    @Test
    fun filterIsActiveOnlyWhenFilled() {
        assertFalse(FavoriteFilters().active)
        assertFalse(FavoriteFilters(query = "   ").active)
        assertTrue(FavoriteFilters(query = "soto").active)
        assertTrue(FavoriteFilters(maxPrice = 15000).active)
    }

    @Test
    fun noteMayBeEmptyButNotTooLong() {
        assertNull(NoteForm(place, "").error())
        assertNull(NoteForm(place, " " + "a".repeat(200) + " ").error())
        assertEquals("Catatan maksimal 200 karakter.", NoteForm(place, "a".repeat(201)).error())
    }
}
