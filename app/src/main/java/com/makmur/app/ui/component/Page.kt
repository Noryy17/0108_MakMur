package com.makmur.app.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.makmur.app.R
import com.makmur.app.ui.theme.BlockYellow
import com.makmur.app.ui.theme.Green
import com.makmur.app.ui.theme.Ink
import com.makmur.app.ui.theme.InkSoft
import com.makmur.app.ui.theme.Pink
import com.makmur.app.ui.theme.PinkDeep

val PagePadding = 24.dp

@Composable
fun PageTitle(text: String, modifier: Modifier = Modifier) =
    Text(text, style = MaterialTheme.typography.headlineMedium, modifier = modifier.semantics { heading() })

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) =
    Text(text, style = MaterialTheme.typography.titleLarge, modifier = modifier.semantics { heading() })

// Baris pilihan dengan garis bawah, dipakai di Profil, Menu Admin, dan hasil cari warung.
@Composable
fun ListRow(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    detail: String? = null, enabled: Boolean = true, color: Color = Ink, arrow: Boolean = true
) {
    Column(modifier.fillMaxWidth().clickable(enabled = enabled, role = Role.Button, onClick = onClick)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.heightIn(min = 58.dp).padding(vertical = 10.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(text, style = MaterialTheme.typography.titleMedium, color = color)
                if (detail != null) Text(detail, style = MaterialTheme.typography.bodySmall, color = InkSoft)
            }
            if (arrow) Icon(painterResource(R.drawable.ic_next), null, tint = InkSoft, modifier = Modifier.size(18.dp))
        }
        HorizontalDivider()
    }
}

@Composable
fun Loading(modifier: Modifier = Modifier) =
    CircularProgressIndicator(color = Pink, strokeWidth = 3.dp, modifier = modifier.size(32.dp))

// liveRegion membuat pesan baru langsung dibacakan TalkBack.
@Composable
fun ErrorText(text: String, modifier: Modifier = Modifier) = Text(
    text, style = MaterialTheme.typography.bodyMedium, color = PinkDeep,
    modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite }
)

@Composable
fun SuccessText(text: String, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite }
    ) {
        Icon(painterResource(R.drawable.ic_shield), null, tint = Color.Unspecified, modifier = Modifier.size(20.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = Green)
    }
}

// Pesan gagal memuat beserta tombol untuk mencoba lagi.
@Composable
fun LoadError(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = modifier) {
        ErrorText(message)
        SecondaryButton("Coba lagi", onRetry)
    }
}

// Piring kosong untuk halaman yang belum punya isi.
@Composable
fun EmptyState(title: String, text: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth().padding(vertical = 32.dp)
    ) {
        Plate(null, Modifier.size(128.dp), rim = BlockYellow)
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 14.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = InkSoft, textAlign = TextAlign.Center)
        if (action != null) Column(Modifier.padding(top = 16.dp)) { action() }
    }
}
