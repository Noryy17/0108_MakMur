package com.makmur.app.ui.screen.catalog

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.makmur.app.data.catalog.CatalogFilterOption
import com.makmur.app.data.catalog.MenuSearchResult
import com.makmur.app.ui.component.BottomSheet
import com.makmur.app.ui.component.ChoiceChip
import com.makmur.app.ui.component.EmptyState
import com.makmur.app.ui.component.ListRow
import com.makmur.app.ui.component.LoadError
import com.makmur.app.ui.component.Loading
import com.makmur.app.ui.component.PagePadding
import com.makmur.app.ui.component.PageTitle
import com.makmur.app.ui.component.PlateTile
import com.makmur.app.ui.component.PriceText
import com.makmur.app.ui.component.PrimaryButton
import com.makmur.app.ui.component.SearchField
import com.makmur.app.ui.component.SectionTitle
import com.makmur.app.ui.component.TextLink
import com.makmur.app.ui.component.blockColor
import com.makmur.app.ui.format.formatRupiah
import com.makmur.app.ui.theme.InkFaint
import com.makmur.app.ui.theme.InkSoft
import com.makmur.app.ui.theme.Pink
import com.makmur.app.ui.theme.PinkStrong

// Batas harga dari SRS 3.3. Dipakai juga oleh pilihan budget di Home.
val PRICE_LIMITS = listOf(15000, 25000, 35000)

fun budgetLabel(limit: Int): String = "Maks. ${limit / 1000}rb"

// Teks sesuai SRS 4.1 bagian Pencarian. Dipakai juga di Home.
const val NO_RESULT_TEXT = "Kami belum menemukan hasil yang sesuai. Coba gunakan kata kunci lain " +
    "atau cari menu favoritmu di tempat makan lainnya."

// Halaman Kategori: pencarian, filter aktif, lalu menu dalam grid dua kolom (SRS 4.1).
// budget terisi kalau halaman ini dibuka dari pilihan budget di Home.
@Composable
fun CategoryScreen(
    budget: Int?, onBudgetUsed: () -> Unit, onOpenPlace: (Long) -> Unit, vm: CatalogSearchViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        if (budget != null) {
            vm.startWithBudget(budget)
            onBudgetUsed()
        } else {
            vm.refresh()
        }
    }
    var filtering by rememberSaveable { mutableStateOf(false) }
    val filters = vm.filters
    val taste = vm.categories.filter { it.type == "rasa" }
    val serving = vm.categories.filter { it.type == "penyajian" }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize().statusBarsPadding().imePadding(),
        contentPadding = PaddingValues(start = PagePadding, end = PagePadding, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        fullWidth {
            Column {
                PageTitle("Kategori", Modifier.padding(top = 12.dp))
                SearchField(filters.query, vm::editQuery, Modifier.padding(top = 14.dp))
                // Chip menunjukkan filter yang aktif dan membuka lembar pilihan yang sama.
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .edgeToEdge()
                        .horizontalScroll(rememberScrollState())
                        .padding(start = PagePadding, end = PagePadding, top = 14.dp, bottom = 18.dp)
                ) {
                    FilterChip(filters.maxPrice?.let(::budgetLabel), "Harga") { filtering = true }
                    FilterChip(taste.find { it.id == filters.tasteId }?.name, "Rasa") { filtering = true }
                    FilterChip(serving.find { it.id == filters.servingId }?.name, "Penyajian") { filtering = true }
                }
                HorizontalDivider(Modifier.edgeToEdge())
            }
        }
        val state = vm.state
        fullWidth {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle(if (state is CatalogState.Ready) "${state.data.menus.size} menu" else "Menu", Modifier.weight(1f))
                TextLink("Reset Filter", vm::reset, enabled = filters != SearchFilters())
            }
        }
        when (state) {
            CatalogState.Idle, CatalogState.Loading -> fullWidth { Row { Loading() } }
            is CatalogState.Failed -> fullWidth { LoadError(state.message, vm::retry) }
            is CatalogState.Ready -> {
                val result = state.data
                if (result.places.isEmpty() && result.menus.isEmpty()) {
                    fullWidth { EmptyState("Belum ketemu", NO_RESULT_TEXT) }
                }
                // Warung yang belum punya menu tetap bisa ditemukan lewat namanya.
                items(result.places, key = { "place-" + it.id }, span = { GridItemSpan(maxLineSpan) }) { place ->
                    ListRow(place.name, { onOpenPlace(place.id) }, detail = place.address)
                }
                itemsIndexed(result.menus, key = { _, menu -> "menu-" + menu.menuId }) { index, menu ->
                    MenuCard(menu, index) { onOpenPlace(menu.placeId) }
                }
            }
        }
    }

    if (filtering) FilterSheet(vm, taste, serving) { filtering = false }
}

private fun LazyGridScope.fullWidth(content: @Composable () -> Unit) {
    item(span = { GridItemSpan(maxLineSpan) }) { content() }
}

// Melebarkan isi sampai tepi layar, walau berada di dalam grid yang punya jarak tepi.
private fun Modifier.edgeToEdge() = layout { measurable, constraints ->
    val edge = PagePadding.roundToPx()
    val width = constraints.maxWidth + edge * 2
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-edge, 0) }
}

@Composable
private fun FilterChip(active: String?, label: String, onClick: () -> Unit) =
    ChoiceChip(active ?: label, selected = active != null, onClick = onClick, role = Role.Button, dropdown = true)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MenuCard(menu: MenuSearchResult, index: Int, onClick: () -> Unit) {
    Column(Modifier.clip(RoundedCornerShape(20.dp, 20.dp, 4.dp, 4.dp)).clickable(onClick = onClick)) {
        PlateTile(menu.photoUrl, blockColor(index), Modifier.fillMaxWidth().height(156.dp))
        Text(
            menu.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 9.dp)
        )
        SmallLine(menu.placeName)
        SmallLine(menu.categories.joinToString(", ").ifEmpty { "Tanpa kategori" })
        FlowRow(
            horizontalArrangement = Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(top = 3.dp, bottom = 4.dp)
        ) {
            PriceText(menu.price)
            Text("Lihat Detail", style = MaterialTheme.typography.labelSmall, color = PinkStrong)
        }
    }
}

@Composable
private fun SmallLine(text: String) =
    Text(text, style = MaterialTheme.typography.bodySmall, color = InkSoft, maxLines = 1, overflow = TextOverflow.Ellipsis)

// Setiap pilihan langsung menyaring daftar di belakangnya, jadi jumlah di tombol selalu sesuai.
@Composable
private fun FilterSheet(
    vm: CatalogSearchViewModel, taste: List<CatalogFilterOption>, serving: List<CatalogFilterOption>, onClose: () -> Unit
) {
    val filters = vm.filters
    BottomSheet(onClose) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Filter", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            TextLink("Reset Filter", vm::reset, enabled = filters != SearchFilters())
        }
        GroupLabel("Batas harga")
        PriceOption("Semua harga", filters.maxPrice == null) { vm.selectPrice(null) }
        PRICE_LIMITS.forEach { limit ->
            PriceOption("Maksimal " + formatRupiah(limit.toLong()), filters.maxPrice == limit) { vm.selectPrice(limit) }
        }
        CategoryOptions("Rasa", "Semua", taste, filters.tasteId, vm::selectTaste)
        CategoryOptions("Penyajian", "Semua Tipe", serving, filters.servingId, vm::selectServing)
        val count = (vm.state as? CatalogState.Ready)?.data?.menus?.size
        PrimaryButton(if (count == null) "Tampilkan menu" else "Tampilkan $count menu", onClose, Modifier.padding(top = 28.dp))
    }
}

@Composable
private fun GroupLabel(text: String) =
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))

@Composable
private fun PriceOption(text: String, selected: Boolean, onClick: () -> Unit) {
    Column(Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Box(Modifier.size(22.dp).border(if (selected) 6.5.dp else 1.5.dp, if (selected) Pink else InkFaint, CircleShape))
        }
        HorizontalDivider()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryOptions(
    label: String, allLabel: String, options: List<CatalogFilterOption>, selected: Long?, onSelect: (Long?) -> Unit
) {
    if (options.isEmpty()) return
    GroupLabel(label)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ChoiceChip(allLabel, selected == null, { onSelect(null) })
        options.forEach { option -> ChoiceChip(option.name, selected == option.id, { onSelect(option.id) }) }
    }
}
