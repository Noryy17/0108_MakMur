package com.makmur.app

import com.makmur.app.data.submission.Submission
import com.makmur.app.data.submission.SubmissionType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SubmissionSearchTest {
    private val place = Submission(
        1, SubmissionType.PLACE, "Soto Uji", "Jalan Melati", null, "pending", "2026-12-28T09:00", "Pengirim Uji", "a@example.com"
    )

    @Test
    fun searchCoversPlaceAddressAndSender() {
        for (query in listOf("", "  ", "soto", "MELATI", " pengirim ")) assertTrue(query, place.matches(query))
        assertFalse(place.matches("bakso"))
    }

    @Test
    fun feedbackIsFoundByItsMessage() {
        val feedback = place.copy(type = SubmissionType.FEEDBACK, placeName = null, placeAddress = null, message = "Harga naik")
        assertTrue(feedback.matches("harga"))
        assertFalse(feedback.matches("soto"))
    }
}
