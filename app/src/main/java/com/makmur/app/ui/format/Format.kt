package com.makmur.app.ui.format

import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

private val indonesia = Locale.forLanguageTag("id-ID")
private val dateFormat = DateTimeFormatter.ofPattern("d MMMM yyyy", indonesia)
private val shortDateFormat = DateTimeFormatter.ofPattern("d MMM yyyy", indonesia)
private val dayFormat = DateTimeFormatter.ofPattern("d MMM", indonesia)
private val dateTimeFormat = DateTimeFormatter.ofPattern("d MMMM yyyy, HH.mm", indonesia)

// 25000 menjadi Rp25.000
fun formatRupiah(price: Long): String = "Rp" + NumberFormat.getIntegerInstance(indonesia).format(price)

fun formatDate(date: LocalDate): String = date.format(dateFormat)

// 2026-12-15 menjadi 15 Desember 2026
fun formatDate(text: String): String = try {
    formatDate(LocalDate.parse(text))
} catch (_: DateTimeParseException) {
    text
}

// 2026-12-15T09:05 menjadi 15 Desember 2026, 09.05
fun formatDateTime(text: String): String = try {
    LocalDateTime.parse(text).format(dateTimeFormat)
} catch (_: DateTimeParseException) {
    text
}

// 2026-12-15 menjadi 15 Des 2026
fun formatShortDate(text: String): String = try {
    LocalDate.parse(text).format(shortDateFormat)
} catch (_: DateTimeParseException) {
    text
}

// 2026-12-15 menjadi 15 Des. Tahunnya ikut ditulis kalau bukan tahun ini.
fun formatDay(text: String, today: LocalDate = LocalDate.now()): String = try {
    val date = LocalDate.parse(text)
    date.format(if (date.year == today.year) dayFormat else shortDateFormat)
} catch (_: DateTimeParseException) {
    text
}
