package com.makmur.app.ui.screen.submission

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.makmur.app.R
import com.makmur.app.ui.component.CircleButton
import com.makmur.app.ui.component.ErrorText
import com.makmur.app.ui.component.PagePadding
import com.makmur.app.ui.component.PageTitle
import com.makmur.app.ui.component.PillField
import com.makmur.app.ui.component.PrimaryButton
import com.makmur.app.ui.component.SecondaryButton
import com.makmur.app.ui.component.SuccessText
import com.makmur.app.ui.theme.InkSoft

// Satu layar untuk dua formulir: usulan warung (REQ-SUB-001) serta saran dan kritik (REQ-SUB-005).
@Composable
fun SubmissionScreen(onBack: () -> Unit, vm: SubmissionViewModel = viewModel()) {
    val focusManager = LocalFocusManager.current
    BackHandler(enabled = vm.busy) { /* Tunggu sampai pengajuannya selesai dikirim. */ }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = PagePadding, end = PagePadding, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        CircleButton(R.drawable.ic_back, "Kembali", onBack, enabled = !vm.busy)
        val sent = vm.sent
        if (sent != null) {
            SentMessage(sent, vm.form.isPlace, onBack, vm::startOver)
        } else {
            SubmissionFields(vm) {
                focusManager.clearFocus()
                vm.send()
            }
        }
    }
}

@Composable
private fun SubmissionFields(vm: SubmissionViewModel, onSend: () -> Unit) {
    val form = vm.form
    Heading(
        if (form.isPlace) "Usulkan warung" else "Saran dan kritik",
        if (form.isPlace) "Tahu warung murah yang belum ada di MakMur? Kasih tahu Admin."
        else "Ada harga yang sudah berubah, alamat yang salah, atau ide buat MakMur? Tulis di sini."
    )
    if (form.isPlace) {
        PillField(
            "Nama tempat makan", form.placeName, { vm.edit(form.copy(placeName = it)) },
            error = vm.fieldErrors["place_name"], enabled = !vm.busy
        )
        PillField(
            "Alamat lengkap", form.placeAddress, { vm.edit(form.copy(placeAddress = it)) },
            error = vm.fieldErrors["place_address"], enabled = !vm.busy, singleLine = false
        )
    }
    PillField(
        if (form.isPlace) "Catatan (boleh kosong)" else "Pesan", form.message, { vm.edit(form.copy(message = it)) },
        placeholder = if (form.isPlace) "Misalnya menu andalan dan harganya" else null,
        error = vm.fieldErrors["message"], enabled = !vm.busy, singleLine = false
    )
    vm.error?.let { ErrorText(it) }
    PrimaryButton(if (vm.busy) "Mengirim…" else "Kirim", onSend, Modifier.padding(top = 6.dp), enabled = !vm.busy)
    Text("Admin bisa melihat nama dan emailmu.", style = MaterialTheme.typography.bodySmall, color = InkSoft)
}

@Composable
private fun SentMessage(message: String, isPlace: Boolean, onBack: () -> Unit, onAgain: () -> Unit) {
    Heading(
        "Makasih, ya!",
        if (isPlace) "Admin akan mengecek warungnya dulu sebelum ditambahkan ke MakMur." else "Admin akan membaca pesanmu."
    )
    SuccessText(message)
    Column(Modifier.padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PrimaryButton("Kembali ke Profil", onBack)
        SecondaryButton("Kirim lagi", onAgain)
    }
}

@Composable
private fun Heading(title: String, text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 8.dp)) {
        PageTitle(title)
        Text(text, style = MaterialTheme.typography.bodyLarge, color = InkSoft)
    }
}
