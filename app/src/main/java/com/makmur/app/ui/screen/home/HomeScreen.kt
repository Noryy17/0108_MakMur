package com.makmur.app.ui.screen.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.makmur.app.R
import com.makmur.app.data.auth.MakMurUser
import com.makmur.app.data.catalog.CatalogSearchResults
import com.makmur.app.ui.component.ChoiceChip
import com.makmur.app.ui.component.CircleButton
import com.makmur.app.ui.component.EmptyState
import com.makmur.app.ui.component.FavoriteControls
import com.makmur.app.ui.component.ListRow
import com.makmur.app.ui.component.LoadError
import com.makmur.app.ui.component.Loading
import com.makmur.app.ui.component.MenuRow
import com.makmur.app.ui.component.PagePadding
import com.makmur.app.ui.component.PlaceSection
import com.makmur.app.ui.component.SearchField
import com.makmur.app.ui.component.SectionTitle
import com.makmur.app.ui.screen.catalog.CatalogSearchViewModel
import com.makmur.app.ui.screen.catalog.CatalogState
import com.makmur.app.ui.screen.catalog.CatalogViewModel
import com.makmur.app.ui.screen.catalog.NO_RESULT_TEXT
import com.makmur.app.ui.screen.catalog.PRICE_LIMITS
import com.makmur.app.ui.screen.catalog.budgetLabel
import com.makmur.app.ui.theme.InkMid
import com.makmur.app.ui.theme.InkSoft
import com.makmur.app.ui.theme.LogoStyle

// Satu Home untuk semua peran. user bernilai null berarti Mode Tamu.
@Composable
fun HomeScreen(
    user: MakMurUser?,
    favorites: FavoriteControls,
    onProfile: () -> Unit,
    onAdmin: () -> Unit,
    onBudget: (Int) -> Unit,
    onOpenPlace: (Long) -> Unit,
    catalog: CatalogViewModel = viewModel(),
    search: CatalogSearchViewModel = viewModel()
) {
    val query = search.filters.query
    val searching = query.isNotBlank()

    // Dimuat ulang setiap layar dibuka, jadi perubahan dari Admin langsung terlihat.
    LaunchedEffect(Unit) {
        catalog.loadPlaces()
        if (searching) search.refresh()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().imePadding(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item(key = "header") { HomeHeader(user, query, search::editQuery, onProfile, onBudget.takeUnless { searching }) }
        if (searching) {
            searchResults(search.state, search::retry, onOpenPlace)
        } else {
            // Baris ini hanya mempermudah tampilan. Pembatasan yang sebenarnya ada di server.
            if (user?.isAdmin == true) item { ListRow("Menu Admin", onAdmin, Modifier.padding(horizontal = PagePadding).padding(top = 8.dp)) }
            when (val state = catalog.places) {
                CatalogState.Idle, CatalogState.Loading -> padded { Loading(Modifier.padding(top = 28.dp)) }
                is CatalogState.Failed -> padded { LoadError(state.message, catalog::loadPlaces, Modifier.padding(top = 24.dp)) }
                is CatalogState.Ready -> {
                    if (state.data.isEmpty()) padded { EmptyState("Belum ada tempat makan", "Warung yang ditambahkan Admin akan muncul di sini.") }
                    itemsIndexed(state.data, key = { _, place -> place.id }) { index, place ->
                        if (index > 0) HorizontalDivider()
                        PlaceSection(place, favorites) { onOpenPlace(place.id) }
                    }
                }
            }
        }
    }
}

private fun LazyListScope.padded(content: @Composable () -> Unit) {
    item { Box(Modifier.padding(horizontal = PagePadding)) { content() } }
}

// Kepala yang sederhana: logo, sapaan, kolom cari, lalu pilihan budget (SRS 4.1).
@Composable
private fun HomeHeader(
    user: MakMurUser?, query: String, onQuery: (String) -> Unit, onProfile: () -> Unit, onBudget: ((Int) -> Unit)?
) {
    Column(Modifier.padding(top = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = PagePadding)) {
            Text("MakMur", style = LogoStyle, modifier = Modifier.weight(1f))
            CircleButton(R.drawable.ic_user, "Profil", onProfile, tint = InkMid)
        }
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Medium)) {
                    append(if (user == null) "Mode Tamu" else "Hi " + user.name + ",")
                }
                append("\nmau makan apa nih?")
            },
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(start = PagePadding, end = PagePadding, top = 14.dp)
        )
        SearchField(query, onQuery, Modifier.padding(start = PagePadding, end = PagePadding, top = 16.dp))
        if (onBudget != null) {
            // Sekali ketuk, halaman Kategori terbuka dengan batas harga yang sudah aktif.
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(start = PagePadding, end = PagePadding, top = 14.dp)
            ) {
                PRICE_LIMITS.forEach { limit ->
                    ChoiceChip(budgetLabel(limit), selected = false, onClick = { onBudget(limit) }, role = Role.Button)
                }
            }
        }
    }
}

// Hasil ringkas di bawah kolom cari: nama tempat, menu yang cocok, dan harga (SRS 4.1).
private fun LazyListScope.searchResults(
    state: CatalogState<CatalogSearchResults>, onRetry: () -> Unit, onOpenPlace: (Long) -> Unit
) {
    when (state) {
        CatalogState.Idle, CatalogState.Loading -> padded { Loading(Modifier.padding(top = 28.dp)) }
        is CatalogState.Failed -> padded { LoadError(state.message, onRetry, Modifier.padding(top = 24.dp)) }
        is CatalogState.Ready -> {
            val result = state.data
            if (result.places.isEmpty() && result.menus.isEmpty()) padded { EmptyState("Belum ketemu", NO_RESULT_TEXT) }
            if (result.places.isNotEmpty()) {
                padded { SectionTitle("Tempat makan", Modifier.padding(top = 24.dp, bottom = 2.dp)) }
                items(result.places, key = { "place-" + it.id }) { place ->
                    ListRow(place.name, { onOpenPlace(place.id) }, Modifier.padding(horizontal = PagePadding), detail = place.address)
                }
            }
            if (result.menus.isNotEmpty()) {
                padded { SectionTitle("Menu", Modifier.padding(top = 24.dp, bottom = 2.dp)) }
                itemsIndexed(result.menus, key = { _, menu -> "menu-" + menu.menuId }) { index, menu ->
                    Column(Modifier.clickable { onOpenPlace(menu.placeId) }.padding(horizontal = PagePadding)) {
                        MenuRow(menu.name, menu.photoUrl, menu.price, index) {
                            Text(menu.placeName, style = MaterialTheme.typography.bodySmall, color = InkSoft)
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
