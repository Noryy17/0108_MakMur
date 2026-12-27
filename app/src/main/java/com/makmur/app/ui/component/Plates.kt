package com.makmur.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.makmur.app.data.ApiClient
import com.makmur.app.ui.theme.BlockOrange
import com.makmur.app.ui.theme.BlockPink
import com.makmur.app.ui.theme.BlockYellow
import com.makmur.app.ui.theme.Ink
import com.makmur.app.ui.theme.White

// Ukuran piring dibanding alasnya.
private const val PLATE_SIZE = 0.845f

private val blocks = listOf(BlockYellow, BlockPink, BlockOrange)

// Warna alas dipakai bergiliran, jadi menu yang bersebelahan tidak pernah sama warnanya.
fun blockColor(index: Int): Color = blocks[index % blocks.size]

// Foto menu berbentuk piring. Selama foto dimuat, atau kalau fotonya belum ada (REQ-MENU-003),
// yang tampil adalah piring kosong. rim memberi alas warna untuk piring yang berada di latar putih.
// Nama menunya selalu ditulis di dekatnya, jadi foto tidak perlu dibacakan TalkBack.
@Composable
fun Plate(photoUrl: String?, modifier: Modifier = Modifier, rim: Color = White) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.aspectRatio(1f).clip(CircleShape).background(rim)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(if (rim == White) 1f else PLATE_SIZE).background(White, CircleShape)
        ) { Box(Modifier.fillMaxSize(0.7f).border(1.5.dp, Ink.copy(alpha = 0.14f), CircleShape)) }
        if (!photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = ApiClient.photoAddress(photoUrl), contentDescription = null, contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// Piring di atas blok warna: ciri khas tampilan MakMur.
@Composable
fun PlateTile(photoUrl: String?, color: Color, modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(20.dp)) {
    Box(contentAlignment = Alignment.Center, modifier = modifier.clip(shape).background(color)) {
        Plate(photoUrl, Modifier.fillMaxHeight(PLATE_SIZE))
    }
}
