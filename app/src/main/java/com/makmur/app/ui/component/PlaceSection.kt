package com.makmur.app.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.makmur.app.R
import com.makmur.app.data.catalog.FoodPlace
import com.makmur.app.data.catalog.MenuPreview
import com.makmur.app.ui.format.formatDay
import com.makmur.app.ui.theme.InkSoft
import com.makmur.app.ui.theme.Pink

// Data favorit yang dibutuhkan daftar warung dan halaman detail.
data class FavoriteControls(
    val ids: Set<Long>,
    val pending: Set<Long>,
    val onToggle: (FoodPlace) -> Unit
)

@Composable
fun HeartButton(
    place: FoodPlace, favorites: FavoriteControls, modifier: Modifier = Modifier, container: Color = Color.Transparent
) {
    val saved = place.id in favorites.ids
    CircleButton(
        icon = if (saved) R.drawable.ic_heart else R.drawable.ic_heart_outline,
        // Dibacakan TalkBack untuk pengguna yang tidak melihat layar.
        description = if (saved) "Hapus ${place.name} dari favorit" else "Simpan ${place.name} ke favorit",
        onClick = { favorites.onToggle(place) },
        enabled = place.id !in favorites.pending,
        container = container, tint = Pink, iconSize = 24.dp, modifier = modifier
    )
}

// Satu warung di Home dan Favorit: nama, alamat, tanggal cek, lalu tiga menunya. Yang berfoto didahulukan.
@Composable
fun PlaceSection(place: FoodPlace, favorites: FavoriteControls, onClick: () -> Unit) {
    val preview = place.preview.orEmpty()
    Box(Modifier.fillMaxWidth().clickable(onClickLabel = "Lihat detail", onClick = onClick)) {
        Column(Modifier.padding(horizontal = PagePadding, vertical = 22.dp)) {
            Text(place.name, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(end = 44.dp))
            PlaceMeta(place)
            if (preview.isEmpty()) {
                Text("Belum ada menu.", style = MaterialTheme.typography.bodyMedium, color = InkSoft, modifier = Modifier.padding(top = 10.dp))
            } else {
                // Tinggi kolom disamakan supaya harga tetap sejajar walau ada nama yang dua baris.
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 14.dp).height(IntrinsicSize.Max)
                ) {
                    repeat(3) { index ->
                        Box(Modifier.weight(1f)) { preview.getOrNull(index)?.let { PreviewMenu(it, index) } }
                    }
                }
            }
        }
        HeartButton(place, favorites, Modifier.align(Alignment.TopEnd).offset(x = (-14).dp, y = 12.dp))
    }
}

@Composable
private fun PreviewMenu(menu: MenuPreview, index: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxHeight()) {
        Plate(menu.photoUrl, Modifier.fillMaxWidth(), rim = blockColor(index))
        Text(
            menu.name, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center,
            maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 9.dp).weight(1f)
        )
        PriceText(menu.price, style = MaterialTheme.typography.titleSmall)
    }
}

// Kalau alamatnya panjang, tanggal cek turun ke baris berikutnya.
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlaceMeta(place: FoodPlace) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.padding(top = 3.dp)
    ) {
        IconText(R.drawable.ic_pin, place.address)
        place.verifiedAt?.let { IconText(R.drawable.ic_shield, "Dicek " + formatDay(it)) }
    }
}

@Composable
private fun IconText(@DrawableRes icon: Int, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        // Warnanya sudah ada di gambar ikon.
        Icon(painterResource(icon), null, tint = Color.Unspecified, modifier = Modifier.size(15.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = InkSoft, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
