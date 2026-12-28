package com.makmur.app.ui.screen.favorite

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.makmur.app.data.catalog.FoodPlace
import com.makmur.app.data.favorite.FavoriteRepository
import com.makmur.app.data.toApiError
import com.makmur.app.ui.screen.catalog.CatalogState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Pencarian dan batas harga di tab Favorit. null berarti harga berapa saja.
data class FavoriteFilters(val query: String = "", val maxPrice: Int? = null) {
    val active get() = query.isNotBlank() || maxPrice != null
}

// Catatan yang sedang ditulis untuk satu warung favorit. Boleh kosong, artinya catatannya dihapus.
data class NoteForm(val place: FoodPlace, val text: String) {
    fun error(): String? {
        val note = text.trim()
        return if (note.codePointCount(0, note.length) > 200) "Catatan maksimal 200 karakter." else null
    }
}

// Satu ViewModel dipakai bersama oleh Home, detail, dan tab Favorit,
// supaya ikon hati selalu sama di semua layar.
class FavoritesViewModel : ViewModel() {
    private val repository = FavoriteRepository()
    private var accountId: Int? = null
    private var loadJob: Job? = null
    private var searchJob: Job? = null

    var places by mutableStateOf<CatalogState<List<FoodPlace>>>(CatalogState.Idle)
        private set
    var ids by mutableStateOf<Set<Long>>(emptySet())
        private set

    // Hasil pencarian dipisah dari places, supaya ikon hati di layar lain tetap memakai daftar lengkap.
    var filters by mutableStateOf(FavoriteFilters())
        private set
    var results by mutableStateOf<CatalogState<List<FoodPlace>>>(CatalogState.Idle)
        private set

    var noteForm by mutableStateOf<NoteForm?>(null)
        private set
    var noteError by mutableStateOf<String?>(null)
        private set
    var savingNote by mutableStateOf(false)
        private set

    // Warung yang permintaannya belum dijawab server. Ikonnya dikunci agar tidak terkirim dua kali.
    var pending by mutableStateOf<Set<Long>>(emptySet())
        private set
    var message by mutableStateOf<String?>(null)
        private set

    // Data akun sebelumnya dibuang saat akun berganti (REQ-FAV-004).
    fun useAccount(id: Int?) {
        if (id == accountId) return
        accountId = id
        viewModelScope.coroutineContext.cancelChildren()
        places = CatalogState.Idle
        ids = emptySet()
        pending = emptySet()
        message = null
        filters = FavoriteFilters()
        results = CatalogState.Idle
        noteForm = null
        savingNote = false
        if (id != null) load()
    }

    fun load() {
        if (accountId == null) return
        if (places !is CatalogState.Ready) places = CatalogState.Loading
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val state = fetch { repository.list() }
            if (state is CatalogState.Ready) ids = state.data.map { it.id }.toSet()
            places = state
        }
        search()
    }

    fun editQuery(value: String) {
        filters = filters.copy(query = value.take(100))
        search(waitForTyping = true)
    }

    fun selectPrice(limit: Int?) {
        filters = filters.copy(maxPrice = limit)
        search()
    }

    fun resetFilters() {
        filters = FavoriteFilters()
        search()
    }

    // Dicari di server, karena kartu di layar hanya memuat tiga menu dari setiap warung.
    private fun search(waitForTyping: Boolean = false) {
        searchJob?.cancel()
        if (!filters.active) {
            results = CatalogState.Idle
            return
        }
        if (results !is CatalogState.Ready) results = CatalogState.Loading
        val current = filters
        searchJob = viewModelScope.launch {
            if (waitForTyping) delay(300)
            results = fetch { repository.list(current.query.trim(), current.maxPrice) }
        }
    }

    private suspend fun fetch(request: suspend () -> List<FoodPlace>): CatalogState<List<FoodPlace>> =
        try {
            CatalogState.Ready(request())
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            CatalogState.Failed(error.toApiError().message ?: "Favorit gagal dimuat. Coba lagi.")
        }

    fun openNote(place: FoodPlace) {
        noteError = null
        noteForm = NoteForm(place, place.note.orEmpty())
    }

    fun editNote(text: String) {
        noteError = null
        noteForm = noteForm?.copy(text = text)
    }

    fun closeNote() {
        noteForm = null
    }

    fun saveNote() {
        val form = noteForm ?: return
        if (savingNote) return
        noteError = form.error()
        if (noteError != null) return
        savingNote = true
        viewModelScope.launch {
            try {
                message = repository.saveNote(form.place.id, form.text.trim())
                noteForm = null
                load()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                val problem = error.toApiError()
                noteError = problem.errors?.get("note") ?: problem.message ?: "Catatan gagal disimpan. Coba lagi."
            } finally {
                savingNote = false
            }
        }
    }

    // Ikon hati baru berubah setelah server menyimpan, jadi tidak ada tanda sukses palsu.
    fun toggle(place: FoodPlace) {
        if (accountId == null || place.id in pending) return
        val saved = place.id in ids
        pending = pending + place.id
        viewModelScope.launch {
            try {
                message = if (saved) repository.remove(place.id) else repository.add(place.id)
                ids = if (saved) ids - place.id else ids + place.id
                load()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                message = error.toApiError().message ?: "Favorit gagal diperbarui. Coba lagi."
            } finally {
                pending = pending - place.id
            }
        }
    }

    fun clearMessage() {
        message = null
    }
}
