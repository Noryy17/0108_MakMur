package com.makmur.app.ui.screen.favorite

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.makmur.app.ui.component.ChoiceChip
import com.makmur.app.ui.component.EmptyState
import com.makmur.app.ui.component.FavoriteControls
import com.makmur.app.ui.component.LoadError
import com.makmur.app.ui.component.Loading
import com.makmur.app.ui.component.PagePadding
import com.makmur.app.ui.component.PageTitle
import com.makmur.app.ui.component.PillField
import com.makmur.app.ui.component.PlaceSection
import com.makmur.app.ui.component.PrimaryButton
import com.makmur.app.ui.component.SearchField
import com.makmur.app.ui.component.SecondaryButton
import com.makmur.app.ui.component.TextLink
import com.makmur.app.ui.screen.admin.FormDialog
import com.makmur.app.ui.screen.catalog.CatalogState
import com.makmur.app.ui.screen.catalog.PRICE_LIMITS
import com.makmur.app.ui.screen.catalog.budgetLabel

@Composable
fun FavoritesScreen(
    vm: FavoritesViewModel, controls: FavoriteControls, onOpenPlace: (Long) -> Unit, onBrowse: () -> Unit
) {
    LaunchedEffect(Unit) { vm.load() }
    val filters = vm.filters
    val noFavorites = (vm.places as? CatalogState.Ready)?.data?.isEmpty() == true

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().imePadding(), contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item(key = "title") { PageTitle("Favorit", Modifier.padding(start = PagePadding, end = PagePadding, top = 12.dp)) }
        if (!noFavorites) item(key = "filter") { FavoriteFilterBar(filters, vm::editQuery, vm::selectPrice) }

        when (val state = if (filters.active && !noFavorites) vm.results else vm.places) {
            CatalogState.Idle, CatalogState.Loading -> item { Loading(Modifier.padding(PagePadding)) }
            is CatalogState.Failed -> item { LoadError(state.message, vm::load, Modifier.padding(PagePadding)) }
            is CatalogState.Ready -> {
                if (state.data.isEmpty()) item {
                    Box(Modifier.padding(horizontal = PagePadding).padding(top = 24.dp)) {
                        if (noFavorites) EmptyState(
                            "Belum ada warung favorit", "Ketuk ikon hati di sebelah nama warung untuk menyimpannya."
                        ) { PrimaryButton("Cari warung", onBrowse) }
                        else EmptyState("Belum ketemu", "Tidak ada warung favorit yang cocok dengan pencarian ini.") {
                            SecondaryButton("Tampilkan semua favorit", vm::resetFilters)
                        }
                    }
                }
                itemsIndexed(state.data, key = { _, place -> place.id }) { index, place ->
                    if (index > 0) HorizontalDivider()
                    PlaceSection(place, controls) { onOpenPlace(place.id) }
                    NoteRow(place.note, onEdit = { vm.openNote(place) })
                }
            }
        }
    }

    vm.noteForm?.let { form ->
        FormDialog(
            title = if (form.place.note == null) "Tambah catatan" else "Ubah catatan",
            busy = vm.savingNote, error = null, onDismiss = vm::closeNote, onSave = vm::saveNote
        ) {
            PillField(
                "Catatan untuk ${form.place.name}", form.text, vm::editNote,
                placeholder = "Misalnya: sambalnya pedas", error = vm.noteError,
                hint = "Hanya kamu yang bisa melihatnya. Kosongkan untuk menghapus.",
                enabled = !vm.savingNote, singleLine = false
            )
        }
    }
}

// Kolom cari dan batas harga. Mengetuk batas harga yang aktif akan mematikannya.
@Composable
private fun FavoriteFilterBar(filters: FavoriteFilters, onQuery: (String) -> Unit, onPrice: (Int?) -> Unit) {
    Column(Modifier.padding(top = 14.dp)) {
        SearchField(filters.query, onQuery, Modifier.padding(horizontal = PagePadding), "Cari warung, menu, atau catatan")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(start = PagePadding, end = PagePadding, top = 14.dp)
        ) {
            PRICE_LIMITS.forEach { limit ->
                val selected = filters.maxPrice == limit
                ChoiceChip(
                    budgetLabel(limit), selected, onClick = { onPrice(if (selected) null else limit) }, role = Role.Checkbox
                )
            }
        }
    }
}

@Composable
private fun NoteRow(note: String?, onEdit: () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().padding(start = PagePadding, end = PagePadding, bottom = 22.dp)
    ) {
        if (note != null) Text(note, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).alignByBaseline())
        TextLink(if (note == null) "Tambah catatan" else "Ubah catatan", onEdit, Modifier.alignByBaseline())
    }
}
