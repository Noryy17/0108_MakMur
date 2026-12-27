package com.makmur.app.ui.screen.admin

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.makmur.app.data.admin.AdminRepository
import com.makmur.app.data.catalog.FoodPlace
import com.makmur.app.ui.component.PillField
import com.makmur.app.ui.component.PrimaryButton
import com.makmur.app.ui.component.TextLink
import com.makmur.app.ui.theme.InkSoft

class AdminPlacesViewModel : AdminViewModel<List<FoodPlace>>() {
    private val repository = AdminRepository()

    // null berarti dialog tertutup.
    var form by mutableStateOf<PlaceForm?>(null)
        private set
    var deleting by mutableStateOf<FoodPlace?>(null)
        private set

    override suspend fun fetch() = repository.places()

    fun openForm(place: FoodPlace? = null) {
        clearMessages()
        form = PlaceForm(place?.id, place?.name.orEmpty(), place?.address.orEmpty())
    }

    fun edit(value: PlaceForm) { form = value }

    fun closeForm() {
        clearMessages()
        form = null
    }

    fun save() {
        val current = form ?: return
        submit(current.errors(), onDone = { form = null }) {
            repository.savePlace(current.id, current.name.trim(), current.address.trim())
        }
    }

    fun askDelete(place: FoodPlace?) { deleting = place }

    fun delete() {
        val place = deleting ?: return
        deleting = null
        submit(onDone = {}) { repository.deletePlace(place.id) }
    }
}

@Composable
fun AdminPlacesScreen(onBack: () -> Unit, onMenus: (Long) -> Unit, vm: AdminPlacesViewModel = viewModel()) {
    LaunchedEffect(vm) { vm.load() }
    val form = vm.form

    AdminPage("Tempat makan", onBack, notice = vm.notice, error = if (form == null) vm.error else null) {
        item { PrimaryButton("Tambah tempat makan", { vm.openForm() }, Modifier.padding(bottom = 6.dp), enabled = !vm.busy) }
        adminContent(vm.data, vm::load) { places ->
            if (places.isEmpty()) item { Text("Belum ada tempat makan.", color = InkSoft, modifier = Modifier.padding(top = 14.dp)) }
            items(places, key = { it.id }) { place ->
                Column(Modifier.padding(top = 16.dp)) {
                    Text(place.name, style = MaterialTheme.typography.titleMedium)
                    Text(place.address, style = MaterialTheme.typography.bodySmall, color = InkSoft)
                    AdminLinks(vm.busy, onEdit = { vm.openForm(place) }, onDelete = { vm.askDelete(place) }) {
                        TextLink("Kelola menu", { onMenus(place.id) })
                    }
                    HorizontalDivider(Modifier.padding(top = 10.dp))
                }
            }
        }
    }

    if (form != null) {
        FormDialog(
            title = if (form.id == null) "Tambah tempat makan" else "Ubah tempat makan",
            busy = vm.busy, error = vm.error.takeIf { vm.fieldErrors.isEmpty() }, onDismiss = vm::closeForm, onSave = vm::save
        ) {
            PillField("Nama", form.name, { vm.edit(form.copy(name = it)) }, error = vm.fieldErrors["name"], enabled = !vm.busy)
            PillField(
                "Alamat lengkap", form.address, { vm.edit(form.copy(address = it)) },
                error = vm.fieldErrors["address"], enabled = !vm.busy, singleLine = false
            )
        }
    }
    vm.deleting?.let { place ->
        DeleteDialog(
            place.name, "Tempat makan yang masih punya menu tidak bisa dihapus. Tanda favorit pengguna untuk warung ini ikut hilang.",
            onDismiss = { vm.askDelete(null) }, onConfirm = vm::delete
        )
    }
}
