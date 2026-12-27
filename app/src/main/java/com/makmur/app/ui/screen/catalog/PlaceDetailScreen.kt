package com.makmur.app.ui.screen.catalog

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.makmur.app.R
import com.makmur.app.data.catalog.PlaceDetail
import com.makmur.app.ui.component.CheckedText
import com.makmur.app.ui.component.CircleButton
import com.makmur.app.ui.component.FavoriteControls
import com.makmur.app.ui.component.HeartButton
import com.makmur.app.ui.component.LoadError
import com.makmur.app.ui.component.Loading
import com.makmur.app.ui.component.MenuRow
import com.makmur.app.ui.component.PagePadding
import com.makmur.app.ui.component.Plate
import com.makmur.app.ui.component.TextLink
import com.makmur.app.ui.format.formatRupiah
import com.makmur.app.ui.format.formatShortDate
import com.makmur.app.ui.theme.BlockOrange
import com.makmur.app.ui.theme.InkSoft
import com.makmur.app.ui.theme.White

@Composable
fun PlaceDetailScreen(id: Long, favorites: FavoriteControls, onBack: () -> Unit, vm: CatalogViewModel = viewModel()) {
    LaunchedEffect(id) { vm.loadPlace(id) }
    val list = rememberLazyListState()
    val headerVisible by remember { derivedStateOf { list.firstVisibleItemIndex == 0 } }

    Box(Modifier.fillMaxSize().navigationBarsPadding()) {
        LazyColumn(state = list, contentPadding = PaddingValues(bottom = 24.dp)) {
            val state = vm.detail
            item(key = "header") { DetailHeader((state as? CatalogState.Ready)?.data, favorites, onBack) }
            when (state) {
                CatalogState.Idle, CatalogState.Loading -> item { Loading(Modifier.padding(PagePadding)) }
                is CatalogState.Failed -> item { LoadError(state.message, { vm.loadPlace(id) }, Modifier.padding(PagePadding)) }
                is CatalogState.Ready -> {
                    val menus = state.data.menus
                    item(key = "info") { PlaceInfo(state.data) }
                    if (menus.isEmpty()) item {
                        Text("Belum ada menu.", color = InkSoft, modifier = Modifier.padding(horizontal = PagePadding, vertical = 20.dp))
                    }
                    itemsIndexed(menus, key = { _, menu -> menu.id }) { index, menu ->
                        Column(Modifier.padding(horizontal = PagePadding)) {
                            MenuRow(menu.name, menu.photoUrl, menu.price, index) {
                                if (menu.categories.isNotEmpty()) SmallText(menu.categories.joinToString(", ") { it.name })
                                if (menu.available == false) SmallText("Tidak tersedia")
                                CheckedText(menu.verifiedAt)
                            }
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
        // Menutup area jam dan baterai supaya tulisan yang digulir tidak bertumpuk dengannya.
        Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(if (headerVisible) BlockOrange else White))
    }
}

@Composable
private fun SmallText(text: String) = Text(text, style = MaterialTheme.typography.bodySmall, color = InkSoft)

// Sampai tiga foto menu warung ini di atas blok oranye.
@Composable
private fun DetailHeader(detail: PlaceDetail?, favorites: FavoriteControls, onBack: () -> Unit) {
    val photos = detail?.menus.orEmpty().mapNotNull { menu -> menu.photoUrl?.ifBlank { null } }
    Box(Modifier.fillMaxWidth().background(BlockOrange).clipToBounds().statusBarsPadding().height(218.dp)) {
        photos.getOrNull(1)?.let { Plate(it, Modifier.align(Alignment.TopStart).offset(x = (-52).dp, y = 62.dp).size(128.dp)) }
        photos.getOrNull(2)?.let { Plate(it, Modifier.align(Alignment.TopEnd).offset(x = 52.dp, y = 62.dp).size(128.dp)) }
        Plate(photos.firstOrNull(), Modifier.align(Alignment.TopCenter).offset(y = 6.dp).size(200.dp))
        CircleButton(
            R.drawable.ic_back, "Kembali", onBack,
            Modifier.align(Alignment.TopStart).padding(start = PagePadding, top = 6.dp), container = White
        )
        if (detail != null) {
            HeartButton(
                detail.place, favorites,
                Modifier.align(Alignment.TopEnd).padding(end = PagePadding, top = 6.dp), container = White
            )
        }
    }
}

@Composable
private fun PlaceInfo(detail: PlaceDetail) {
    val context = LocalContext.current
    val place = detail.place
    var copied by remember(place.id) { mutableStateOf(false) }

    Column(Modifier.padding(start = PagePadding, end = PagePadding, top = 20.dp)) {
        Text(place.name, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)) {
            Icon(painterResource(R.drawable.ic_pin), null, tint = Color.Unspecified, modifier = Modifier.padding(top = 8.dp).size(16.dp))
            Text(
                place.address, style = MaterialTheme.typography.bodyMedium, color = InkSoft,
                modifier = Modifier.weight(1f).padding(vertical = 6.dp)
            )
            TextLink(
                text = if (copied) "Tersalin" else "Salin", modifier = Modifier.padding(start = 10.dp),
                onClick = {
                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                    clipboard?.setPrimaryClip(ClipData.newPlainText("Alamat tempat makan", place.address))
                    copied = clipboard != null
                }
            )
        }
        HorizontalDivider()
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            val latest = detail.menus.maxOfOrNull { it.verifiedAt }
            val cheapest = detail.menus.minOfOrNull { it.price }
            Fact("Harga dicek", latest?.let(::formatShortDate) ?: "Belum", Modifier.weight(1.25f))
            VerticalDivider()
            Fact("Mulai dari", cheapest?.let(::formatRupiah) ?: "-", Modifier.weight(1f).padding(start = 14.dp))
            VerticalDivider()
            Fact("Pilihan", "${detail.menus.size} menu", Modifier.weight(0.85f).padding(start = 14.dp))
        }
        HorizontalDivider()
    }
}

@Composable
private fun Fact(label: String, value: String, modifier: Modifier) {
    Column(modifier.padding(vertical = 13.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = InkSoft)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}
