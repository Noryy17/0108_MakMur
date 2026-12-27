package com.makmur.app.ui.theme

import androidx.annotation.FontRes
import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.makmur.app.R

// Satu file huruf berisi semua ketebalan. Lisensinya ada di docs/licenses.
@OptIn(ExperimentalTextApi::class)
private fun family(@FontRes file: Int, vararg weights: FontWeight) = FontFamily(
    weights.map { Font(file, weight = it, variationSettings = FontVariation.Settings(FontVariation.weight(it.weight))) }
)

// Host Grotesk untuk judul, nama menu, harga, dan tombol. Plus Jakarta Sans untuk teks biasa.
private val HostGrotesk = family(R.font.host_grotesk, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)
private val Jakarta = family(R.font.plus_jakarta_sans, FontWeight.Medium, FontWeight.SemiBold)

private fun title(size: TextUnit, line: TextUnit, spacing: TextUnit = (-0.01).em) =
    TextStyle(fontFamily = HostGrotesk, fontWeight = FontWeight.SemiBold, fontSize = size, lineHeight = line, letterSpacing = spacing)

private fun text(size: TextUnit, line: TextUnit, weight: FontWeight = FontWeight.Medium) =
    TextStyle(fontFamily = Jakarta, fontWeight = weight, fontSize = size, lineHeight = line, letterSpacing = 0.sp)

val LogoStyle = title(20.sp, 24.sp, (-0.03).em).copy(fontWeight = FontWeight.Bold)

val Typography = Typography(
    displaySmall = title(33.sp, 39.sp, (-0.02).em),
    headlineLarge = title(30.sp, 36.sp, (-0.02).em),
    headlineMedium = title(28.sp, 34.sp, (-0.02).em),
    headlineSmall = title(26.sp, 32.sp, (-0.02).em),
    titleLarge = title(18.sp, 24.sp),
    titleMedium = title(16.sp, 21.sp),
    titleSmall = title(14.sp, 18.sp),
    bodyLarge = text(15.sp, 22.sp),
    bodyMedium = text(14.sp, 20.sp),
    bodySmall = text(13.sp, 18.sp),
    labelLarge = title(16.sp, 20.sp),
    labelMedium = text(13.sp, 18.sp, FontWeight.SemiBold),
    labelSmall = text(12.sp, 16.sp, FontWeight.SemiBold)
)
