package com.makmur.app.ui.screen.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.makmur.app.R
import com.makmur.app.ui.component.CircleButton
import com.makmur.app.ui.component.ConfirmSheet
import com.makmur.app.ui.component.ErrorText
import com.makmur.app.ui.component.LoadError
import com.makmur.app.ui.component.Loading
import com.makmur.app.ui.component.PagePadding
import com.makmur.app.ui.component.PageTitle
import com.makmur.app.ui.component.SuccessText
import com.makmur.app.ui.component.TextLink
import com.makmur.app.ui.screen.catalog.CatalogState
import com.makmur.app.ui.theme.InkSoft
import com.makmur.app.ui.theme.White

// Kerangka halaman kelola: tombol kembali, judul, pesan, lalu isi daftar.
@Composable
fun AdminPage(
    title: String,
    onBack: () -> Unit,
    subtitle: String? = null,
    notice: String? = null,
    error: String? = null,
    content: LazyListScope.() -> Unit
) {
    val listState = rememberLazyListState()
    // Pesan ada di atas, jadi daftar digulir ke atas saat pesan baru muncul.
    LaunchedEffect(notice, error) {
        if (notice != null || error != null) listState.animateScrollToItem(0)
    }
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().safeDrawingPadding(),
        contentPadding = PaddingValues(start = PagePadding, end = PagePadding, top = 8.dp, bottom = 24.dp)
    ) {
        item(key = "header") {
            Column(Modifier.padding(bottom = 18.dp)) {
                CircleButton(R.drawable.ic_back, "Kembali", onBack)
                PageTitle(title, Modifier.padding(top = 18.dp))
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = InkSoft, modifier = Modifier.padding(top = 2.dp))
                }
                if (notice != null) SuccessText(notice, Modifier.padding(top = 12.dp))
                if (error != null) ErrorText(error, Modifier.padding(top = 12.dp))
            }
        }
        content()
    }
}

// Menampilkan indikator memuat, pesan gagal, atau data yang sudah siap.
fun <T> LazyListScope.adminContent(state: CatalogState<T>, onRetry: () -> Unit, ready: LazyListScope.(T) -> Unit) {
    when (state) {
        CatalogState.Idle, CatalogState.Loading -> item { Loading() }
        is CatalogState.Failed -> item { LoadError(state.message, onRetry) }
        is CatalogState.Ready -> ready(state.data)
    }
}

// Tautan di setiap data. extra berisi tautan tambahan sebelum Ubah.
@Composable
fun AdminLinks(busy: Boolean, onEdit: () -> Unit, onDelete: () -> Unit, extra: (@Composable () -> Unit)? = null) {
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        extra?.invoke()
        TextLink("Ubah", onEdit, enabled = !busy)
        TextLink("Hapus", onDelete, enabled = !busy, color = InkSoft)
    }
}

@Composable
fun FormDialog(
    title: String,
    busy: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    fields: @Composable () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        // Sentuhan di luar dialog tidak menutup formulir, supaya isian tidak hilang.
        properties = DialogProperties(dismissOnClickOutside = false),
        shape = RoundedCornerShape(28.dp),
        containerColor = White,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                fields()
                if (error != null) ErrorText(error)
            }
        },
        confirmButton = {
            Button(onClick = onSave, enabled = !busy, shape = CircleShape) {
                Text(if (busy) "Menyimpan…" else "Simpan", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !busy) {
                Text("Batal", style = MaterialTheme.typography.labelLarge, color = InkSoft)
            }
        }
    )
}

@Composable
fun DeleteDialog(name: String, detail: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    ConfirmSheet("Hapus $name?", detail, "Hapus", onConfirm, onDismiss)
}
