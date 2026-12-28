package com.makmur.app.ui.screen.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.makmur.app.data.admin.AdminCategory
import com.makmur.app.data.admin.AdminRepository
import com.makmur.app.ui.component.ChoiceChip
import com.makmur.app.ui.component.PillField
import com.makmur.app.ui.component.PrimaryButton
import com.makmur.app.ui.component.SearchField
import com.makmur.app.ui.component.SectionTitle
import com.makmur.app.ui.theme.InkSoft

private val categoryTypes = listOf("rasa" to "Rasa", "penyajian" to "Penyajian")

class AdminCategoriesViewModel : AdminViewModel<List<AdminCategory>>() {
    private val repository = AdminRepository()

    var form by mutableStateOf<CategoryForm?>(null)
        private set
    var deleting by mutableStateOf<AdminCategory?>(null)
        private set

    override suspend fun fetch() = repository.categories()

    fun openForm(category: AdminCategory? = null) {
        clearMessages()
        form = CategoryForm(category?.id, category?.name.orEmpty(), category?.type ?: "rasa")
    }

    fun edit(value: CategoryForm) { form = value }

    fun closeForm() {
        clearMessages()
        form = null
    }

    fun save() {
        val current = form ?: return
        submit(current.errors(), onDone = { form = null }) {
            repository.saveCategory(current.id, current.name.trim(), current.type)
        }
    }

    fun askDelete(category: AdminCategory?) { deleting = category }

    fun delete() {
        val category = deleting ?: return
        deleting = null
        submit(onDone = {}) { repository.deleteCategory(category.id) }
    }
}

@Composable
fun AdminCategoriesScreen(onBack: () -> Unit, vm: AdminCategoriesViewModel = viewModel()) {
    LaunchedEffect(vm) { vm.load() }
    val form = vm.form
    var query by rememberSaveable { mutableStateOf("") }

    AdminPage("Kategori", onBack, notice = vm.notice, error = if (form == null) vm.error else null) {
        item { PrimaryButton("Tambah kategori", { vm.openForm() }, enabled = !vm.busy) }
        adminContent(vm.data, vm::load) { all ->
            // Semua kategori sudah dimuat, jadi pencarian cukup menyaring daftar di layar.
            val categories = all.filter { it.name.contains(query.trim(), ignoreCase = true) }
            item(key = "cari") { SearchField(query, { query = it }, Modifier.padding(top = 14.dp), "Cari kategori") }
            if (categories.isEmpty()) item {
                Text("Tidak ada kategori yang cocok.", color = InkSoft, modifier = Modifier.padding(top = 24.dp))
            }
            categoryTypes.forEach { (type, label) ->
                val group = categories.filter { it.type == type }
                if (group.isNotEmpty()) item(key = type) { SectionTitle(label, Modifier.padding(top = 26.dp, bottom = 2.dp)) }
                items(group, key = { it.id }) { category ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 11.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(category.name, style = MaterialTheme.typography.titleMedium)
                            Text("Dipakai ${category.menuCount} menu", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                        }
                        AdminLinks(vm.busy, onEdit = { vm.openForm(category) }, onDelete = { vm.askDelete(category) })
                    }
                    HorizontalDivider()
                }
            }
        }
    }

    if (form != null) {
        FormDialog(
            title = if (form.id == null) "Tambah kategori" else "Ubah kategori",
            busy = vm.busy, error = vm.error.takeIf { vm.fieldErrors.isEmpty() },
            onDismiss = vm::closeForm, onSave = vm::save
        ) {
            PillField("Nama kategori", form.name, { vm.edit(form.copy(name = it)) }, error = vm.fieldErrors["name"], enabled = !vm.busy)
            // Jenis hanya dipilih saat membuat kategori baru.
            if (form.id == null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categoryTypes.forEach { (type, label) ->
                    ChoiceChip(label, form.type == type, { vm.edit(form.copy(type = type)) })
                }
            }
        }
    }
    vm.deleting?.let { category ->
        DeleteDialog(
            category.name,
            if (category.menuCount == 0) "Kategori ini belum dipakai menu mana pun."
            else "${category.menuCount} menu akan kehilangan label ini. Menunya tidak ikut terhapus.",
            onDismiss = { vm.askDelete(null) }, onConfirm = vm::delete
        )
    }
}
