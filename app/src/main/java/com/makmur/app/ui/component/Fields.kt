package com.makmur.app.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.makmur.app.R
import com.makmur.app.ui.theme.FieldLine
import com.makmur.app.ui.theme.Ink
import com.makmur.app.ui.theme.InkSoft
import com.makmur.app.ui.theme.Pink
import com.makmur.app.ui.theme.PinkDeep
import com.makmur.app.ui.theme.PinkLine
import com.makmur.app.ui.theme.PinkSoft
import com.makmur.app.ui.theme.PinkStrong
import com.makmur.app.ui.theme.White

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PinkStrong, unfocusedBorderColor = FieldLine, cursorColor = PinkStrong,
    focusedPlaceholderColor = InkSoft, unfocusedPlaceholderColor = InkSoft,
    errorBorderColor = PinkLine, errorContainerColor = PinkSoft.copy(alpha = 0.45f),
    errorCursorColor = PinkDeep, errorTextColor = Ink, errorPlaceholderColor = InkSoft
)

// Kolom isian untuk semua formulir: label di atas, pesan salah atau petunjuk di bawah.
@Composable
fun PillField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    error: String? = null,
    hint: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboard: KeyboardOptions = KeyboardOptions.Default,
    isPassword: Boolean = false
) {
    var visible by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = Ink)
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            enabled = enabled,
            singleLine = singleLine,
            isError = error != null,
            shape = if (singleLine) CircleShape else RoundedCornerShape(26.dp),
            textStyle = MaterialTheme.typography.bodyLarge,
            placeholder = placeholder?.let { { Text(it) } },
            trailingIcon = if (!isPassword) null else {
                {
                    TextLink(
                        if (visible) "Tutup" else "Lihat", { visible = !visible },
                        Modifier.padding(end = 18.dp).semantics {
                            contentDescription = if (visible) "Sembunyikan kata sandi" else "Tampilkan kata sandi"
                        }
                    )
                }
            },
            visualTransformation = if (isPassword && !visible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = keyboard,
            colors = fieldColors(),
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label }
        )
        val note = error ?: hint
        if (note != null) {
            Text(note, style = MaterialTheme.typography.bodySmall, color = if (error != null) PinkDeep else InkSoft)
        }
    }
}

@Composable
fun SearchField(
    value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier, placeholder: String = "Cari warung atau menu"
) {
    val focus = LocalFocusManager.current
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        shape = CircleShape,
        textStyle = MaterialTheme.typography.bodyLarge,
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
        trailingIcon = {
            if (value.isEmpty()) {
                Icon(painterResource(R.drawable.ic_search), null, tint = Pink, modifier = Modifier.size(22.dp))
            } else {
                IconButton(onClick = { onChange("") }) {
                    Icon(painterResource(R.drawable.ic_close), "Hapus pencarian", modifier = Modifier.size(22.dp))
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
        colors = fieldColors(),
        modifier = modifier.fillMaxWidth().semantics { contentDescription = "Kolom cari" }
    )
}
