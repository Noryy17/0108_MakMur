package com.makmur.app.ui.screen.auth

import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.makmur.app.R
import com.makmur.app.ui.component.CircleButton
import com.makmur.app.ui.component.ErrorText
import com.makmur.app.ui.component.PagePadding
import com.makmur.app.ui.component.PillField
import com.makmur.app.ui.component.PrimaryButton
import com.makmur.app.ui.component.SuccessText
import com.makmur.app.ui.component.TextLink
import com.makmur.app.ui.theme.InkSoft

// Mengizinkan huruf, spasi, serta tanda hubung dan apostrof di antara bagian nama.
private val polaNama = Regex("""\p{L}[\p{L}\p{M}]*(?:(?: +|['’-])\p{L}[\p{L}\p{M}]*)*""")

@Composable
fun AuthFormScreen(
    isRegister: Boolean,
    onBack: () -> Unit,
    onSwitch: () -> Unit,
    initialEmail: String = "",
    busy: Boolean,
    fieldErrors: Map<String, String>,
    serverMessage: String?,
    successMessage: String? = null,
    onEdited: () -> Unit,
    onSubmit: (name: String, email: String, password: String) -> Unit
) {
    var nama by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf(initialEmail) }
    var sandi by remember { mutableStateOf("") }
    var sudahDiperiksa by remember { mutableStateOf(false) }
    BackHandler(enabled = busy) { /* Tunggu sampai permintaan selesai. */ }

    val judul = if (isRegister) "Daftar" else "Masuk"
    val focusManager = LocalFocusManager.current

    val namaBersih = nama.trim()
    val errorNama = when {
        !isRegister -> null
        nama.isBlank() -> "Nama wajib diisi."
        Character.codePointCount(namaBersih, 0, namaBersih.length) > 100 -> "Nama maksimal 100 karakter."
        !polaNama.matches(namaBersih) -> "Gunakan huruf. Spasi, tanda hubung, dan apostrof boleh di antara bagian nama."
        else -> null
    }
    val errorEmail = when {
        email.isBlank() -> "Email wajib diisi."
        email.trim().length > 254 || !formatEmailValid(email.trim()) -> "Masukkan email yang valid, misalnya arya12+kampus@example.com."
        else -> null
    }
    val errorSandi = when {
        sandi.isBlank() -> "Kata sandi wajib diisi."
        sandi.toByteArray(Charsets.UTF_8).size > 72 -> "Kata sandi terlalu panjang."
        else -> null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = PagePadding, end = PagePadding, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        CircleButton(R.drawable.ic_back, "Kembali", onBack, enabled = !busy)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)) {
            Text(if (isRegister) "Buat akun baru" else "Masuk ke akunmu", style = MaterialTheme.typography.headlineLarge)
            Text(
                if (isRegister) "Simpan warung favorit dan usulkan warung baru." else "Senang ketemu lagi.",
                style = MaterialTheme.typography.bodyLarge, color = InkSoft
            )
        }
        if (successMessage != null) SuccessText(successMessage)

        if (isRegister) {
            PillField(
                label = "Nama", value = nama, enabled = !busy, placeholder = "Nama panggilan atau lengkap",
                error = if (sudahDiperiksa) errorNama ?: fieldErrors["name"] else null,
                onChange = {
                    nama = it
                    onEdited()
                }
            )
        }
        PillField(
            label = "Email", value = email, enabled = !busy, placeholder = "nama@email.com",
            keyboard = KeyboardOptions(keyboardType = KeyboardType.Email),
            error = if (sudahDiperiksa) errorEmail ?: fieldErrors["email"] else null,
            onChange = {
                email = it
                onEdited()
            }
        )
        PillField(
            label = "Kata sandi", value = sandi, enabled = !busy, isPassword = true,
            keyboard = KeyboardOptions(keyboardType = KeyboardType.Password),
            error = if (sudahDiperiksa) errorSandi ?: fieldErrors["password"] else null,
            onChange = {
                sandi = it
                onEdited()
            }
        )
        if (serverMessage != null) ErrorText(serverMessage)
        PrimaryButton(
            text = if (busy) "Memproses…" else judul,
            enabled = !busy,
            modifier = Modifier.padding(top = 6.dp),
            onClick = {
                sudahDiperiksa = true
                if (errorNama == null && errorEmail == null && errorSandi == null) {
                    focusManager.clearFocus()
                    onSubmit(namaBersih, email.trim(), sandi)
                }
            }
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isRegister) "Sudah punya akun?" else "Belum punya akun?", style = MaterialTheme.typography.bodyMedium, color = InkSoft)
            TextLink(if (isRegister) "Masuk di sini" else "Daftar di sini", onSwitch, enabled = !busy)
        }
    }
}

private fun formatEmailValid(email: String): Boolean {
    if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) return false

    val sebelumAt = email.substringBefore('@')
    return !sebelumAt.startsWith('.') &&
            !sebelumAt.endsWith('.') &&
            ".." !in sebelumAt
}
