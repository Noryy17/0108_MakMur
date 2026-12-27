package com.makmur.app.ui.screen.admin

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.makmur.app.data.admin.PickedPhoto
import com.makmur.app.ui.component.PillField
import com.makmur.app.ui.component.SecondaryButton
import com.makmur.app.ui.component.TextLink
import com.makmur.app.ui.theme.InkSoft

// Isian foto untuk menu dan tempat makan: pilih dari galeri atau tempel tautan.
// Yang terakhir diisi yang dipakai. preview menggambar contohnya sesuai bentuk di aplikasi.
@Composable
fun PhotoFields(
    photoUrl: String,
    picked: PickedPhoto?,
    vm: AdminViewModel<*>,
    hint: String,
    onPick: (Context, Uri) -> Unit,
    onChange: (String) -> Unit,
    preview: @Composable (String) -> Unit
) {
    val context = LocalContext.current
    // Pemilih foto bawaan Android, jadi aplikasi tidak perlu meminta izin membuka galeri.
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri -> if (uri != null) onPick(context, uri) }
    val photo = picked?.preview ?: photoUrl.trim()
    val enabled = !vm.busy && !vm.readingPhoto

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Foto (opsional)", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            preview(photo)
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                SecondaryButton(
                    if (vm.readingPhoto) "Membuka foto…" else if (photo.isEmpty()) "Pilih foto" else "Ganti foto",
                    { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }, enabled = enabled
                )
                if (photo.isNotEmpty()) TextLink("Hapus foto", { onChange("") }, enabled = enabled, color = InkSoft)
            }
        }
        PillField(
            "Atau tempel tautan foto", if (isUploaded(photoUrl)) "" else photoUrl, onChange,
            error = vm.fieldErrors["photo_url"], enabled = enabled, hint = hint,
            keyboard = KeyboardOptions(keyboardType = KeyboardType.Uri)
        )
    }
}
