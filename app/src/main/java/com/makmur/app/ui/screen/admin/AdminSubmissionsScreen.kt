package com.makmur.app.ui.screen.admin

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.makmur.app.data.submission.Submission
import com.makmur.app.data.submission.SubmissionRepository
import com.makmur.app.ui.component.ListRow
import com.makmur.app.ui.component.PrimaryButton
import com.makmur.app.ui.component.SecondaryButton
import com.makmur.app.ui.component.SectionTitle
import com.makmur.app.ui.format.formatDateTime
import com.makmur.app.ui.format.formatDay
import com.makmur.app.ui.screen.catalog.CatalogState
import com.makmur.app.ui.theme.InkSoft

class AdminSubmissionsViewModel : AdminViewModel<List<Submission>>() {
    private val repository = SubmissionRepository()
    override suspend fun fetch() = repository.list()
}

// Daftar usulan dan saran yang masuk (REQ-SUB-007). Yang belum dicek tampil lebih dulu.
@Composable
fun AdminSubmissionsScreen(onBack: () -> Unit, onOpen: (Long) -> Unit, vm: AdminSubmissionsViewModel = viewModel()) {
    LaunchedEffect(vm) { vm.load() }

    AdminPage("Pengajuan masuk", onBack) {
        adminContent(vm.data, vm::load) { all ->
            val (reviewed, pending) = all.partition { it.isReviewed }
            if (all.isEmpty()) item { Text("Belum ada pengajuan.", color = InkSoft) }
            submissionGroup("Belum dicek", pending, onOpen)
            submissionGroup("Sudah dicek", reviewed, onOpen)
        }
    }
}

private fun LazyListScope.submissionGroup(title: String, submissions: List<Submission>, onOpen: (Long) -> Unit) {
    if (submissions.isEmpty()) return
    item(key = title) { SectionTitle("$title (${submissions.size})", Modifier.padding(bottom = 4.dp)) }
    items(submissions, key = { it.id }) { submission ->
        ListRow(
            submission.title, { onOpen(submission.id) },
            detail = (if (submission.isPlace) "Usulan" else "Saran") +
                " dari ${submission.senderName}, ${formatDay(submission.createdAt.substringBefore('T'))}"
        )
    }
    item(key = "$title akhir") { Spacer(Modifier.height(24.dp)) }
}

// Nama warung, atau potongan awal pesannya kalau berupa saran.
private val Submission.title: String
    get() {
        val text = placeName ?: message.orEmpty().lineSequence().first()
        return if (text.length > 60) text.take(60).trimEnd() + "…" else text
    }

// submissionId diisi otomatis oleh Navigation dari alamat admin_submission/{submissionId}.
class AdminSubmissionViewModel(handle: SavedStateHandle) : AdminViewModel<Submission>() {
    private val id = checkNotNull(handle.get<Long>("submissionId"))
    private val repository = SubmissionRepository()

    override suspend fun fetch() = repository.detail(id)

    fun setReviewed(reviewed: Boolean) = submit(onDone = {}) { repository.setReviewed(id, reviewed) }
}

// Usulan tidak otomatis masuk katalog. Admin mengeceknya, lalu menambahkannya sendiri (REQ-SUB-009).
@Composable
fun AdminSubmissionScreen(onBack: () -> Unit, onPlaces: () -> Unit, vm: AdminSubmissionViewModel = viewModel()) {
    LaunchedEffect(vm) { vm.load() }
    val ready = (vm.data as? CatalogState.Ready)?.data
    val title = when (ready?.isPlace) {
        true -> "Usulan warung"
        false -> "Saran dan kritik"
        null -> "Pengajuan"
    }
    val status = ready?.let { if (it.isReviewed) "Sudah dicek" else "Belum dicek" }

    AdminPage(title, onBack, subtitle = status, notice = vm.notice, error = vm.error) {
        adminContent(vm.data, vm::load) { submission ->
            item {
                // Teksnya bisa ditekan lama untuk disalin ke formulir tempat makan.
                SelectionContainer {
                    Column {
                        submission.placeName?.let { Detail("Nama tempat makan", it) }
                        submission.placeAddress?.let { Detail("Alamat", it) }
                        submission.message?.let { Detail(if (submission.isPlace) "Catatan" else "Pesan", it) }
                        Detail("Pengirim", submission.senderName + "\n" + submission.senderEmail)
                        Detail("Dikirim", formatDateTime(submission.createdAt))
                    }
                }
            }
            item {
                if (submission.isReviewed) {
                    SecondaryButton("Tandai belum dicek", { vm.setReviewed(false) }, enabled = !vm.busy)
                } else {
                    PrimaryButton("Tandai sudah dicek", { vm.setReviewed(true) }, enabled = !vm.busy)
                }
            }
            if (submission.isPlace) item {
                Text(
                    "Usulan ini belum tampil di katalog. Kalau datanya benar, tambahkan sendiri lewat tombol di bawah.",
                    style = MaterialTheme.typography.bodyMedium, color = InkSoft,
                    modifier = Modifier.padding(top = 24.dp, bottom = 12.dp)
                )
                SecondaryButton("Buka daftar tempat makan", onPlaces)
            }
        }
    }
}

@Composable
private fun Detail(label: String, value: String) {
    Column(Modifier.padding(bottom = 18.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = InkSoft)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
