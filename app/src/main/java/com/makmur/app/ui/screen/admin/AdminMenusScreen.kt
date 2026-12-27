package com.makmur.app.ui.screen.admin

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.makmur.app.data.admin.AdminCategory
import com.makmur.app.data.admin.AdminRepository
import com.makmur.app.data.admin.MenuInput
import com.makmur.app.data.catalog.FoodMenu
import com.makmur.app.data.catalog.FoodPlace
import com.makmur.app.ui.component.CheckedText
import com.makmur.app.ui.component.ChoiceChip
import com.makmur.app.ui.component.ErrorText
import com.makmur.app.ui.component.PillField
import com.makmur.app.ui.component.PlateTile
import com.makmur.app.ui.component.PriceText
import com.makmur.app.ui.component.PrimaryButton
import com.makmur.app.ui.component.SecondaryButton
import com.makmur.app.ui.component.blockColor
import com.makmur.app.ui.format.formatDate
import com.makmur.app.ui.screen.catalog.CatalogState
import com.makmur.app.ui.theme.BlockYellow
import com.makmur.app.ui.theme.InkSoft
import com.makmur.app.ui.theme.PinkDeep
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

data class AdminMenus(val place: FoodPlace, val menus: List<FoodMenu>, val categories: List<AdminCategory>)

// placeId diisi otomatis oleh Navigation dari alamat admin_menus/{placeId}.
class AdminMenusViewModel(handle: SavedStateHandle) : AdminViewModel<AdminMenus>() {
    private val placeId = checkNotNull(handle.get<Long>("placeId"))
    private val repository = AdminRepository()

    var form by mutableStateOf<MenuForm?>(null)
        private set
    var deleting by mutableStateOf<FoodMenu?>(null)
        private set

    override suspend fun fetch(): AdminMenus {
        val detail = repository.place(placeId)
        return AdminMenus(detail.place, detail.menus, repository.categories())
    }

    fun openForm(menu: FoodMenu? = null) {
        clearMessages()
        form = if (menu == null) MenuForm() else MenuForm(
            id = menu.id,
            name = menu.name,
            price = menu.price.toString(),
            verifiedAt = LocalDate.parse(menu.verifiedAt),
            categoryIds = menu.categories.map { it.id }.toSet(),
            photoUrl = menu.photoUrl.orEmpty()
        )
    }

    fun edit(value: MenuForm) { form = value }

    fun closeForm() {
        clearMessages()
        form = null
    }

    fun pickPhoto(context: Context, uri: Uri) =
        openPhoto(context, uri) { form = form?.copy(pickedPhoto = it, photoUrl = "") }

    fun save() {
        val current = form ?: return
        if (readingPhoto) return
        submit(current.errors(), onDone = { form = null }) {
            val photoUrl = current.pickedPhoto?.let { repository.uploadPhoto(it.jpeg) } ?: current.photoUrl.trim()
            // Kalau menunya gagal disimpan, foto yang sudah terkirim tidak perlu dikirim ulang.
            form = current.copy(photoUrl = photoUrl, pickedPhoto = null)
            repository.saveMenu(
                current.id, placeId,
                MenuInput(
                    name = current.name.trim(),
                    price = current.price.trim().toLong(),
                    verifiedAt = current.verifiedAt.toString(),
                    categoryIds = current.categoryIds.toList(),
                    photoUrl = photoUrl.ifEmpty { null }
                )
            )
        }
    }

    fun askDelete(menu: FoodMenu?) { deleting = menu }

    fun delete() {
        val menu = deleting ?: return
        deleting = null
        submit(onDone = {}) { repository.deleteMenu(menu.id) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminMenusScreen(onBack: () -> Unit, vm: AdminMenusViewModel = viewModel()) {
    LaunchedEffect(vm) { vm.load() }
    val form = vm.form
    val ready = (vm.data as? CatalogState.Ready)?.data

    if (form != null) {
        MenuFormPage(form, ready?.categories.orEmpty(), vm)
        return
    }

    AdminPage("Kelola menu", onBack, subtitle = ready?.place?.name, notice = vm.notice, error = vm.error) {
        adminContent(vm.data, vm::load) { data ->
            item { PrimaryButton("Tambah menu", { vm.openForm() }, Modifier.padding(bottom = 4.dp), enabled = !vm.busy) }
            if (data.menus.isEmpty()) item { Text("Belum ada menu.", color = InkSoft, modifier = Modifier.padding(top = 14.dp)) }
            itemsIndexed(data.menus, key = { _, menu -> menu.id }) { index, menu ->
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(vertical = 14.dp)) {
                    PlateTile(menu.photoUrl, blockColor(index), Modifier.size(76.dp), RoundedCornerShape(18.dp))
                    Column(Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(menu.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            PriceText(menu.price)
                        }
                        Text(
                            menu.categories.joinToString(", ") { it.name }.ifEmpty { "Tanpa kategori" },
                            style = MaterialTheme.typography.bodySmall, color = InkSoft
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CheckedText(menu.verifiedAt)
                            AdminLinks(vm.busy, onEdit = { vm.openForm(menu) }, onDelete = { vm.askDelete(menu) })
                        }
                    }
                }
                HorizontalDivider()
            }
        }
    }

    vm.deleting?.let { menu ->
        DeleteDialog(
            menu.name, "Menu ini akan hilang dari katalog dan tidak bisa dikembalikan.",
            onDismiss = { vm.askDelete(null) }, onConfirm = vm::delete
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MenuFormPage(form: MenuForm, categories: List<AdminCategory>, vm: AdminMenusViewModel) {
    var pickingDate by remember { mutableStateOf(false) }
    val close = { if (!vm.busy) vm.closeForm() }
    BackHandler(onBack = close)

    AdminPage(if (form.id == null) "Tambah menu" else "Ubah menu", close) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                PillField("Nama menu", form.name, { vm.edit(form.copy(name = it)) }, error = vm.fieldErrors["name"], enabled = !vm.busy)
                PillField(
                    "Harga (rupiah)", form.price, { vm.edit(form.copy(price = it)) }, error = vm.fieldErrors["price"],
                    enabled = !vm.busy, hint = "Contoh: 15000", keyboard = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tanggal verifikasi harga", style = MaterialTheme.typography.titleMedium)
                    SecondaryButton(formatDate(form.verifiedAt), { pickingDate = true }, enabled = !vm.busy)
                    Text(
                        vm.fieldErrors["verified_at"] ?: "Isi dengan tanggal harga dicek langsung di warung.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if ("verified_at" in vm.fieldErrors) PinkDeep else InkSoft
                    )
                }
                listOf("rasa" to "Rasa", "penyajian" to "Penyajian").forEach { (type, label) ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(label, style = MaterialTheme.typography.titleMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            categories.filter { it.type == type }.forEach { category ->
                                val selected = category.id in form.categoryIds
                                ChoiceChip(category.name, selected, enabled = !vm.busy, role = Role.Checkbox, onClick = {
                                    val ids = if (selected) form.categoryIds - category.id else form.categoryIds + category.id
                                    vm.edit(form.copy(categoryIds = ids))
                                })
                            }
                        }
                    }
                }
                vm.fieldErrors["category_ids"]?.let { ErrorText(it) }
                PhotoFields(
                    form.photoUrl, form.pickedPhoto, vm, hint = "Diawali https://. Foto dari atas paling pas untuk piring.",
                    onPick = vm::pickPhoto, onChange = { vm.edit(form.copy(photoUrl = it, pickedPhoto = null)) }
                ) { PlateTile(it, BlockYellow, Modifier.size(96.dp)) }
                vm.error?.let { ErrorText(it) }
                PrimaryButton(if (vm.busy) "Menyimpan…" else "Simpan", vm::save, enabled = !vm.busy && !vm.readingPhoto)
            }
        }
    }

    if (pickingDate) {
        VerificationDateDialog(
            initial = form.verifiedAt,
            onDismiss = { pickingDate = false },
            onPicked = {
                vm.edit(form.copy(verifiedAt = it))
                pickingDate = false
            }
        )
    }
}

// Tanggal setelah hari ini tidak bisa dipilih, karena harga harus sudah dicek.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VerificationDateDialog(initial: LocalDate, onDismiss: () -> Unit, onPicked: (LocalDate) -> Unit) {
    val today = LocalDate.now()
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        yearRange = 2000..today.year,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = !toDate(utcTimeMillis).isAfter(today)
            override fun isSelectableYear(year: Int) = year <= today.year
        }
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let { onPicked(toDate(it)) } }, enabled = state.selectedDateMillis != null
            ) { Text("Pilih") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal", color = InkSoft) } }
    ) { DatePicker(state = state) }
}

private fun toDate(utcMillis: Long): LocalDate = Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()
