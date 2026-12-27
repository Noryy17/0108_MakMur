package com.makmur.app.ui.screen.favorite

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.makmur.app.ui.component.EmptyState
import com.makmur.app.ui.component.FavoriteControls
import com.makmur.app.ui.component.LoadError
import com.makmur.app.ui.component.Loading
import com.makmur.app.ui.component.PagePadding
import com.makmur.app.ui.component.PageTitle
import com.makmur.app.ui.component.PlaceSection
import com.makmur.app.ui.component.PrimaryButton
import com.makmur.app.ui.screen.catalog.CatalogState

@Composable
fun FavoritesScreen(
    vm: FavoritesViewModel, controls: FavoriteControls, onOpenPlace: (Long) -> Unit, onBrowse: () -> Unit
) {
    LaunchedEffect(Unit) { vm.load() }

    LazyColumn(modifier = Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item { PageTitle("Favorit", Modifier.padding(start = PagePadding, end = PagePadding, top = 12.dp)) }
        when (val state = vm.places) {
            CatalogState.Idle, CatalogState.Loading -> item { Loading(Modifier.padding(PagePadding)) }
            is CatalogState.Failed -> item { LoadError(state.message, vm::load, Modifier.padding(PagePadding)) }
            is CatalogState.Ready -> {
                if (state.data.isEmpty()) item {
                    Box(Modifier.padding(horizontal = PagePadding).padding(top = 24.dp)) {
                        EmptyState("Belum ada warung favorit", "Ketuk ikon hati di sebelah nama warung untuk menyimpannya.") {
                            PrimaryButton("Cari warung", onBrowse)
                        }
                    }
                }
                itemsIndexed(state.data, key = { _, place -> place.id }) { index, place ->
                    if (index > 0) HorizontalDivider()
                    PlaceSection(place, controls) { onOpenPlace(place.id) }
                }
            }
        }
    }
}
