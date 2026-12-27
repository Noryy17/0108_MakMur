package com.makmur.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.makmur.app.ui.theme.FieldLine
import com.makmur.app.ui.theme.Ink
import com.makmur.app.ui.theme.InkSoft
import com.makmur.app.ui.theme.White

// Lembar dari bawah layar, supaya tombolnya mudah dijangkau ibu jari.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = White, contentColor = Ink, scrimColor = Ink.copy(alpha = 0.5f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(Modifier.padding(top = 12.dp, bottom = 16.dp).size(width = 40.dp, height = 4.dp).background(FieldLine, CircleShape))
        }
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = PagePadding, end = PagePadding, bottom = 16.dp),
            content = content
        )
    }
}

@Composable
private fun QuestionSheet(title: String, text: String, onDismiss: () -> Unit, actions: @Composable () -> Unit) {
    BottomSheet(onDismiss) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Text(text, style = MaterialTheme.typography.bodyLarge, color = InkSoft, modifier = Modifier.padding(top = 6.dp, bottom = 22.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { actions() }
    }
}

// Muncul saat Guest membuka fitur khusus akun (REQ-AUTH-007). Teksnya mengikuti SRS 4.1.
@Composable
fun LoginRequiredSheet(onLogin: () -> Unit, onRegister: () -> Unit, onDismiss: () -> Unit) {
    QuestionSheet(
        "Masuk dulu, yuk", "Eitss, wajib login dulu ya~ Kalau belum punya akun, bisa register dulu kok!", onDismiss
    ) {
        PrimaryButton("Masuk", onLogin)
        SecondaryButton("Daftar", onRegister)
        PlainButton("Tutup", onDismiss)
    }
}

// Konfirmasi untuk tindakan yang mengeluarkan akun atau menghapus data.
@Composable
fun ConfirmSheet(title: String, text: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    QuestionSheet(title, text, onDismiss) {
        PrimaryButton(confirm, onConfirm)
        PlainButton("Batal", onDismiss)
    }
}
