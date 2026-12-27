package com.makmur.app

import com.makmur.app.ui.screen.submission.SubmissionForm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SubmissionFormTest {
    private val place = SubmissionForm(isPlace = true, placeName = " Warung Uji ", placeAddress = "Jl. Uji")

    @Test
    fun placeNeedsNameAndAddressButNotMessage() {
        assertEquals(setOf("place_name", "place_address"), SubmissionForm(isPlace = true, placeName = "  ").errors().keys)
        assertTrue(place.errors().isEmpty())
        assertEquals("Warung Uji", place.toInput().placeName)
        assertNull(place.toInput().message)
    }

    @Test
    fun feedbackNeedsMessage() {
        assertEquals(setOf("message"), SubmissionForm(isPlace = false, message = " \n ").errors().keys)
        assertTrue(SubmissionForm(isPlace = false, message = "Harga soto naik").errors().isEmpty())
    }

    @Test
    fun messageHasMaximumLength() {
        assertTrue(place.copy(message = "a".repeat(1000)).errors().isEmpty())
        assertEquals(setOf("message"), place.copy(message = "a".repeat(1001)).errors().keys)
    }
}
