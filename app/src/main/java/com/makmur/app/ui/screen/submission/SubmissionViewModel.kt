package com.makmur.app.ui.screen.submission

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.makmur.app.data.submission.SubmissionInput
import com.makmur.app.data.submission.SubmissionRepository
import com.makmur.app.data.submission.SubmissionType
import com.makmur.app.data.toApiError
import com.makmur.app.ui.screen.admin.checkText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Isi formulir beserta pemeriksaannya. Aturannya sama dengan validateSubmission di server.
data class SubmissionForm(
    val isPlace: Boolean, val placeName: String = "", val placeAddress: String = "", val message: String = ""
) {
    fun errors(): Map<String, String> = buildMap {
        if (isPlace) {
            checkText("place_name", "Nama tempat makan", placeName, 100)
            checkText("place_address", "Alamat", placeAddress, 200)
        }
        // Catatan pada usulan warung boleh kosong.
        if (!isPlace || message.isNotBlank()) checkText("message", if (isPlace) "Catatan" else "Pesan", message, 1000)
    }

    fun toInput() = SubmissionInput(
        type = if (isPlace) SubmissionType.PLACE else SubmissionType.FEEDBACK,
        placeName = if (isPlace) placeName.trim() else null,
        placeAddress = if (isPlace) placeAddress.trim() else null,
        message = message.trim().ifEmpty { null }
    )
}

// type diisi otomatis oleh Navigation dari alamat submission/{type}.
class SubmissionViewModel(handle: SavedStateHandle) : ViewModel() {
    private val repository = SubmissionRepository()
    private val emptyForm = SubmissionForm(isPlace = handle.get<String>("type") == SubmissionType.PLACE)

    var form by mutableStateOf(emptyForm)
        private set
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var fieldErrors by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    // Baru terisi setelah server memastikan pengajuannya tersimpan (REQ-SUB-006).
    var sent by mutableStateOf<String?>(null)
        private set

    // Tanda salah pada kolom hilang begitu isinya diperbaiki.
    fun edit(value: SubmissionForm) {
        form = value
        error = null
        if (fieldErrors.isNotEmpty()) fieldErrors = value.errors().filterKeys { it in fieldErrors }
    }

    fun startOver() {
        form = emptyForm
        sent = null
    }

    fun send() {
        if (busy) return
        error = null
        fieldErrors = form.errors()
        if (fieldErrors.isNotEmpty()) return
        busy = true
        viewModelScope.launch {
            try {
                sent = repository.send(form.toInput())
            } catch (problem: CancellationException) {
                throw problem
            } catch (problem: Exception) {
                val detail = problem.toApiError()
                fieldErrors = detail.errors.orEmpty()
                error = detail.message ?: "Pengajuan gagal dikirim. Coba lagi."
            } finally {
                busy = false
            }
        }
    }
}
