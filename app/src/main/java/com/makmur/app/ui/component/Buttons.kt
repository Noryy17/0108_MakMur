package com.makmur.app.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.makmur.app.R
import com.makmur.app.ui.theme.Cloud
import com.makmur.app.ui.theme.Ink
import com.makmur.app.ui.theme.InkMid
import com.makmur.app.ui.theme.InkSoft
import com.makmur.app.ui.theme.PinkDeep
import com.makmur.app.ui.theme.PinkLine
import com.makmur.app.ui.theme.PinkSoft
import com.makmur.app.ui.theme.PinkStrong
import com.makmur.app.ui.theme.White

// Tombol utama. Cukup satu di setiap layar.
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) =
    PillButton(text, onClick, modifier, enabled, PinkStrong, White)

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) =
    PillButton(text, onClick, modifier, enabled, Cloud, Ink)

@Composable
private fun PillButton(
    text: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean, container: Color, content: Color
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = container, contentColor = content,
            disabledContainerColor = Cloud, disabledContentColor = InkSoft
        ),
        modifier = modifier.fillMaxWidth().heightIn(min = 54.dp)
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

// Tautan berupa teks. Compose otomatis melebarkan area sentuhnya menjadi 48dp.
@Composable
fun TextLink(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, color: Color = PinkStrong
) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = if (enabled) color else InkSoft,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(vertical = 6.dp)
    )
}

@Composable
fun CircleButton(
    @DrawableRes icon: Int, description: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true, container: Color = Cloud, tint: Color = Ink, iconSize: Dp = 22.dp
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(container)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
    ) {
        Icon(painterResource(icon), contentDescription = description, tint = tint, modifier = Modifier.size(iconSize))
    }
}

// Pilihan berbentuk pil. Yang aktif diberi garis dan warna, bukan warna saja.
// dropdown menandai chip yang membuka lembar pilihan.
// Tingginya 40dp, tetapi Compose otomatis melebarkan area sentuhnya menjadi 48dp.
@Composable
fun ChoiceChip(
    text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true, role: Role = Role.RadioButton, dropdown: Boolean = false
) {
    val action = if (role == Role.Button) Modifier.clickable(enabled = enabled, role = role, onClick = onClick)
    else Modifier.selectable(selected = selected, enabled = enabled, role = role, onClick = onClick)
    val content = if (selected) PinkDeep else InkMid
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .clip(CircleShape)
            .background(if (selected) PinkSoft else Cloud)
            .then(if (selected) Modifier.border(1.dp, PinkLine, CircleShape) else Modifier)
            .then(action)
            .heightIn(min = 40.dp)
            .padding(horizontal = 16.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = content)
        if (dropdown) Icon(painterResource(R.drawable.ic_down), null, tint = content, modifier = Modifier.size(15.dp))
    }
}

// Pilihan ketiga yang tenang, misalnya "Masuk sebagai Guest" atau "Batal".
@Composable
fun PlainButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
    ) { Text(text, style = MaterialTheme.typography.titleMedium) }
}
