package com.makmur.app.ui.screen.admin

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.makmur.app.data.ApiClient
import com.makmur.app.data.admin.AdminRepository
import com.makmur.app.data.admin.PlaceInput
import com.makmur.app.data.catalog.FoodPlace
import com.makmur.app.ui.component.ErrorText
import com.makmur.app.ui.component.PillField
import com.makmur.app.ui.component.PrimaryButton
import com.makmur.app.ui.component.TextLink
import com.makmur.app.ui.theme.Cloud
import com.makmur.app.ui.theme.InkSoft

class AdminPlacesViewModel : AdminViewModel<List<FoodPlace>>() {
    private val repository = AdminRepository()

    // null berarti formulir tertutup.
    var form by mutableStateOf<PlaceForm?>(null)
        private set
    var deleting by mutableStateOf<FoodPlace?>(null)
        private set

    override suspend fun fetch() = repository.places()

    fun openForm(place: FoodPlace? = null) {
        clearMessages()
        form = if (place == null) PlaceForm() else PlaceForm(
            place.id, place.name, place.address, place.openingHours.orEmpty(), place.photoUrl.orEmpty()
        )
    }

    fun edit(value: PlaceForm) { form = value }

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
            // Kalau datanya gagal disimpan, foto yang sudah terkirim tidak perlu dikirim ulang.
            form = current.copy(photoUrl = photoUrl, pickedPhoto = null)
            repository.savePlace(
                current.id,
                PlaceInput(
                    name = current.name.trim(),
                    address = current.address.trim(),
                    openingHours = current.openingHours.trim().ifEmpty { null },
                    photoUrl = photoUrl.ifEmpty { null }
                )
            )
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

    if (form != null) {
        PlaceFormPage(form, vm)
        return
    }

    AdminPage("Tempat makan", onBack, notice = vm.notice, error = vm.error) {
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

    vm.deleting?.let { place ->
        DeleteDialog(
            place.name,
            (if (place.menuCount == 0) "Tanda favorit" else "${place.menuCount} menu dan tanda favorit") +
                " pengguna untuk warung ini ikut terhapus. Data yang dihapus tidak bisa dikembalikan.",
            onDismiss = { vm.askDelete(null) }, onConfirm = vm::delete
        )
    }
}

@Composable
private fun PlaceFormPage(form: PlaceForm, vm: AdminPlacesViewModel) {
    val close = { if (!vm.busy) vm.closeForm() }
    BackHandler(onBack = close)

    AdminPage(if (form.id == null) "Tambah tempat makan" else "Ubah tempat makan", close) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                PillField("Nama", form.name, { vm.edit(form.copy(name = it)) }, error = vm.fieldErrors["name"], enabled = !vm.busy)
                PillField(
                    "Alamat lengkap", form.address, { vm.edit(form.copy(address = it)) },
                    error = vm.fieldErrors["address"], enabled = !vm.busy, singleLine = false
                )
                PillField(
                    "Jam buka dan tutup (opsional)", form.openingHours, { vm.edit(form.copy(openingHours = it)) },
                    error = vm.fieldErrors["opening_hours"], enabled = !vm.busy, hint = "Contoh: Senin–Sabtu, 07.00–15.00"
                )
                PhotoFields(
                    form.photoUrl, form.pickedPhoto, vm, hint = "Diawali https://. Pakai foto tampak depan yang melebar.",
                    onPick = vm::pickPhoto, onChange = { vm.edit(form.copy(photoUrl = it, pickedPhoto = null)) }
                ) {
                    AsyncImage(
                        model = ApiClient.photoAddress(it), contentDescription = null, contentScale = ContentScale.Crop,
                        modifier = Modifier.size(128.dp, 80.dp).clip(RoundedCornerShape(14.dp)).background(Cloud)
                    )
                }
                vm.error?.let { ErrorText(it) }
                PrimaryButton(if (vm.busy) "Menyimpan…" else "Simpan", vm::save, enabled = !vm.busy && !vm.readingPhoto)
            }
        }
    }
}
