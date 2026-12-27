package com.makmur.app.ui.screen.catalog

import android.content.ClipData
import android.content.ClipboardManager
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.makmur.app.R
import com.makmur.app.data.ApiClient
import com.makmur.app.data.catalog.FoodMenu
import com.makmur.app.data.catalog.FoodPlace
import com.makmur.app.ui.component.CheckedText
import com.makmur.app.ui.component.CircleButton
import com.makmur.app.ui.component.FavoriteControls
import com.makmur.app.ui.component.HeartButton
import com.makmur.app.ui.component.LoadError
import com.makmur.app.ui.component.Loading
import com.makmur.app.ui.component.PagePadding
import com.makmur.app.ui.component.Plate
import com.makmur.app.ui.component.PriceText
import com.makmur.app.ui.component.TextLink
import com.makmur.app.ui.format.formatRupiah
import com.makmur.app.ui.format.formatShortDate
import com.makmur.app.ui.theme.Cloud
import com.makmur.app.ui.theme.Green
import com.makmur.app.ui.theme.InkSoft
import com.makmur.app.ui.theme.White

@Composable
fun PlaceDetailScreen(id: Long, favorites: FavoriteControls, onBack: () -> Unit, vm: CatalogViewModel = viewModel()) {
    LaunchedEffect(id) { vm.loadPlace(id) }
    val state = vm.detail

    LazyColumn(Modifier.fillMaxSize().systemBarsPadding(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item(key = "header") { DetailHeader((state as? CatalogState.Ready)?.data?.place, favorites, onBack) }
        when (state) {
            CatalogState.Idle, CatalogState.Loading -> item { Loading(Modifier.padding(PagePadding)) }
            is CatalogState.Failed -> item { LoadError(state.message, { vm.loadPlace(id) }, Modifier.padding(PagePadding)) }
            is CatalogState.Ready -> {
                val menus = state.data.menus
                val latest = menus.maxOfOrNull { it.verifiedAt }
                // Warung yang belum punya foto menu sama sekali ditampilkan sebagai daftar tulisan saja.
                val withPhoto = menus.any { !it.photoUrl.isNullOrBlank() }
                item(key = "info") { PlaceInfo(state.data.place, latest) }
                item(key = "count") {
                    Text(
                        if (menus.isEmpty()) "Belum ada menu." else "${menus.size} menu, mulai " + formatRupiah(menus.minOf { it.price }),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(start = PagePadding, end = PagePadding, top = 20.dp, bottom = 4.dp).semantics { heading() }
                    )
                }
                items(menus, key = { it.id }) { menu ->
                    Column(Modifier.padding(horizontal = PagePadding)) {
                        DetailMenu(menu, withPhoto, showDate = menu.verifiedAt != latest)
                        HorizontalDivider()
                    }
                }
                item {
                    Text(
                        "Harga dapat berubah sewaktu-waktu. Sebelum membeli, pastikan kembali harga kepada penjual.",
                        style = MaterialTheme.typography.bodySmall, color = InkSoft,
                        modifier = Modifier.padding(horizontal = PagePadding).padding(top = 16.dp)
                    )
                }
            }
        }
    }
}

// Foto rumah makan selebar layar. Kalau belum ada atau gagal dibuka, yang tampil hanya tombolnya.
@Composable
private fun DetailHeader(place: FoodPlace?, favorites: FavoriteControls, onBack: () -> Unit) {
    var failed by remember(place?.photoUrl) { mutableStateOf(false) }
    val photo = place?.photoUrl?.takeIf { it.isNotBlank() && !failed }
    val button = if (photo == null) Cloud else White

    Box(Modifier.fillMaxWidth()) {
        if (photo != null) AsyncImage(
            model = ApiClient.photoAddress(photo), contentDescription = "Foto " + place.name, contentScale = ContentScale.Crop,
            onError = { failed = true }, modifier = Modifier.fillMaxWidth().aspectRatio(1.5f).background(Cloud)
        )
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().padding(start = PagePadding, end = PagePadding, top = 12.dp)
        ) {
            CircleButton(R.drawable.ic_back, "Kembali", onBack, container = button)
            if (place != null) HeartButton(place, favorites, container = button)
        }
    }
}

@Composable
private fun PlaceInfo(place: FoodPlace, latest: String?) {
    val context = LocalContext.current
    var copied by remember(place.id) { mutableStateOf(false) }

    Column(Modifier.padding(start = PagePadding, end = PagePadding, top = 20.dp, bottom = 14.dp)) {
        Text(place.name, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
        InfoRow(R.drawable.ic_pin, place.address) {
            TextLink(
                text = if (copied) "Tersalin" else "Salin", modifier = Modifier.padding(start = 10.dp),
                onClick = {
                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                    clipboard?.setPrimaryClip(ClipData.newPlainText("Alamat tempat makan", place.address))
                    copied = clipboard != null
                }
            )
        }
        if (!place.openingHours.isNullOrBlank()) InfoRow(R.drawable.ic_clock, place.openingHours)
        if (latest != null) InfoRow(R.drawable.ic_shield, "Harga dicek " + formatShortDate(latest), Green)
    }
    HorizontalDivider()
}

@Composable
private fun InfoRow(@DrawableRes icon: Int, text: String, color: Color = InkSoft, action: @Composable () -> Unit = {}) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(painterResource(icon), null, tint = Color.Unspecified, modifier = Modifier.padding(top = 7.dp).size(18.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = color, modifier = Modifier.weight(1f).padding(vertical = 6.dp))
        action()
    }
}

// showDate dipakai kalau tanggal cek menu ini berbeda dari tanggal terbaru yang tertulis di atas.
@Composable
private fun DetailMenu(menu: FoodMenu, withPhoto: Boolean, showDate: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp)
    ) {
        if (withPhoto) Plate(menu.photoUrl, Modifier.size(92.dp), rim = Cloud)
        Column(Modifier.weight(1f)) {
            Text(menu.name, style = MaterialTheme.typography.titleMedium)
            if (menu.categories.isNotEmpty()) SmallText(menu.categories.joinToString(", ") { it.name })
            if (menu.available == false) SmallText("Tidak tersedia")
            if (showDate) CheckedText(menu.verifiedAt)
            if (withPhoto) PriceText(menu.price, Modifier.padding(top = 4.dp))
        }
        if (!withPhoto) PriceText(menu.price)
    }
}

@Composable
private fun SmallText(text: String) = Text(text, style = MaterialTheme.typography.bodySmall, color = InkSoft)
