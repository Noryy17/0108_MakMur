package com.makmur.app.ui.screen.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.makmur.app.R
import com.makmur.app.data.auth.MakMurUser
import com.makmur.app.ui.component.ConfirmSheet
import com.makmur.app.ui.component.ErrorText
import com.makmur.app.ui.component.ListRow
import com.makmur.app.ui.component.PagePadding
import com.makmur.app.ui.theme.BlockYellow
import com.makmur.app.ui.theme.InkMid
import com.makmur.app.ui.theme.PinkDeep
import com.makmur.app.ui.theme.White

// Menampilkan data akun. Ubah profil tidak termasuk versi awal (REQ-AUTH-011).
@Composable
fun ProfileScreen(
    user: MakMurUser, busy: Boolean, error: String?,
    onFavorites: () -> Unit, onSuggestPlace: () -> Unit, onFeedback: () -> Unit,
    onAdmin: () -> Unit, onLogout: () -> Unit
) {
    var asking by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        ProfileHeader(user)
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = PagePadding, end = PagePadding, top = 10.dp, bottom = 24.dp)
        ) {
            if (user.isAdmin) ListRow("Menu Admin", onAdmin, enabled = !busy)
            ListRow("Warung favorit", onFavorites, enabled = !busy)
            ListRow("Usulkan warung", onSuggestPlace, enabled = !busy)
            ListRow("Kirim saran atau kritik", onFeedback, enabled = !busy)
            ListRow(if (busy) "Sedang keluar…" else "Keluar", { asking = true }, enabled = !busy, color = PinkDeep, arrow = false)
            if (error != null) ErrorText(error, Modifier.padding(top = 16.dp))
        }
    }

    if (asking) {
        ConfirmSheet(
            title = "Yakin mau keluar?", text = "Kamu perlu masuk lagi untuk membuka favorit.", confirm = "Ya, keluar",
            onConfirm = {
                asking = false
                onLogout()
            },
            onDismiss = { asking = false }
        )
    }
}

@Composable
private fun ProfileHeader(user: MakMurUser) {
    Box(Modifier.fillMaxWidth().background(BlockYellow).clipToBounds().statusBarsPadding()) {
        Image(
            painterResource(R.drawable.plate_campur), contentDescription = null,
            modifier = Modifier.align(Alignment.TopEnd).offset(x = 58.dp, y = (-6).dp).size(212.dp).clip(CircleShape)
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .heightIn(min = 186.dp)
                .padding(start = PagePadding, end = 168.dp, top = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                user.name, style = MaterialTheme.typography.headlineLarge, maxLines = 3, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() }
            )
            Text(user.email, style = MaterialTheme.typography.bodyMedium, color = InkMid)
            Text(
                if (user.isAdmin) "Admin" else "User", style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = 12.dp).background(White, CircleShape).padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}
