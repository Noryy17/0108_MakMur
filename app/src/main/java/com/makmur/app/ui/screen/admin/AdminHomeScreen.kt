package com.makmur.app.ui.screen.admin

import androidx.compose.runtime.Composable
import com.makmur.app.ui.component.ListRow

@Composable
fun AdminHomeScreen(onBack: () -> Unit, onPlaces: () -> Unit, onCategories: () -> Unit, onSubmissions: () -> Unit) {
    AdminPage(title = "Menu Admin", onBack = onBack) {
        item { ListRow("Tempat makan dan menu", onPlaces, detail = "Warung, menu, harga, dan tanggal verifikasi") }
        item { ListRow("Kategori", onCategories, detail = "Pilihan rasa dan cara penyajian") }
        item { ListRow("Pengajuan masuk", onSubmissions, detail = "Usulan warung, saran, dan kritik dari pengguna") }
    }
}
