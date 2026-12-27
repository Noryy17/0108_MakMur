package com.makmur.app.ui.screen.auth

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.makmur.app.R
import com.makmur.app.ui.component.PagePadding
import com.makmur.app.ui.component.PlainButton
import com.makmur.app.ui.component.PrimaryButton
import com.makmur.app.ui.component.SecondaryButton
import com.makmur.app.ui.theme.BlockOrange
import com.makmur.app.ui.theme.BlockPink
import com.makmur.app.ui.theme.BlockYellow
import com.makmur.app.ui.theme.InkSoft
import com.makmur.app.ui.theme.MakMurTheme
import com.makmur.app.ui.theme.White

@Composable
fun WelcomeScreen(onLoginClick: () -> Unit, onRegisterClick: () -> Unit, onGuestClick: () -> Unit) {
    Column(Modifier.fillMaxSize().background(White)) {
        PlateMosaic(Modifier.weight(1f).fillMaxWidth())
        Column(Modifier.navigationBarsPadding().padding(start = PagePadding, end = PagePadding, top = 26.dp, bottom = 8.dp)) {
            Text("Makan enak,\ntetap hemat.", style = MaterialTheme.typography.displaySmall)
            Text(
                "Cek harga warung sekitar kampus sebelum berangkat.",
                style = MaterialTheme.typography.bodyLarge, color = InkSoft, modifier = Modifier.padding(top = 8.dp, bottom = 22.dp)
            )
            // Tombol diletakkan di bawah supaya mudah dijangkau ibu jari (SRS 4.1).
            PrimaryButton("Masuk", onLoginClick)
            SecondaryButton("Daftar", onRegisterClick, Modifier.padding(top = 10.dp))
            PlainButton("Masuk sebagai Guest", onGuestClick, Modifier.padding(top = 6.dp))
        }
    }
}

// Empat piring di atas blok warna. Ukurannya mengikuti sisa tinggi layar.
@Composable
private fun PlateMosaic(modifier: Modifier) {
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    BoxWithConstraints(modifier) {
        val row = ((maxHeight - statusBar) / 2).coerceAtLeast(0.dp)
        val plate = minOf(maxWidth / 2, row) * 0.9f
        Column {
            Row(Modifier.height(row + statusBar)) {
                MosaicCell(BlockPink, R.drawable.plate_soto, plate, Modifier.weight(1f), statusBar)
                MosaicCell(BlockOrange, R.drawable.plate_ayam, plate, Modifier.weight(1f), statusBar)
            }
            Row(Modifier.height(row)) {
                MosaicCell(BlockYellow, R.drawable.plate_campur, plate, Modifier.weight(1f))
                MosaicCell(BlockPink, R.drawable.plate_bakso, plate, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MosaicCell(color: Color, @DrawableRes photo: Int, plate: Dp, modifier: Modifier, top: Dp = 0.dp) {
    Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize().background(color).padding(top = top)) {
        Image(painterResource(photo), contentDescription = null, modifier = Modifier.size(plate).clip(CircleShape))
    }
}

@Preview(showBackground = true)
@Composable
private fun WelcomeScreenPreview() {
    MakMurTheme { WelcomeScreen({}, {}, {}) }
}
