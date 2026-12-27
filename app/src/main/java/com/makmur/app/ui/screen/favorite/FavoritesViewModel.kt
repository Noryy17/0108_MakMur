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
import kotlinx.coroutines.launch

// Satu ViewModel dipakai bersama oleh Home, detail, dan tab Favorit,
// supaya ikon hati selalu sama di semua layar.
class FavoritesViewModel : ViewModel() {
    private val repository = FavoriteRepository()
    private var accountId: Int? = null
    private var loadJob: Job? = null

    var places by mutableStateOf<CatalogState<List<FoodPlace>>>(CatalogState.Idle)
        private set
    var ids by mutableStateOf<Set<Long>>(emptySet())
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
        if (id != null) load()
    }

    fun load() {
        if (accountId == null) return
        if (places !is CatalogState.Ready) places = CatalogState.Loading
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            places = try {
                val result = repository.list()
                ids = result.map { it.id }.toSet()
                CatalogState.Ready(result)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                CatalogState.Failed(error.toApiError().message ?: "Favorit gagal dimuat. Coba lagi.")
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
