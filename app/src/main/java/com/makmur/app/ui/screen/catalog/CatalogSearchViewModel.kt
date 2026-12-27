package com.makmur.app.ui.screen.catalog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.makmur.app.data.catalog.CatalogFilterOption
import com.makmur.app.data.catalog.CatalogSearchRepository
import com.makmur.app.data.catalog.CatalogSearchResults
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Pilihan pencarian yang sedang aktif. null berarti "Semua".
data class SearchFilters(
    val query: String = "",
    val tasteId: Long? = null,
    val servingId: Long? = null,
    val maxPrice: Int? = null
)

class CatalogSearchViewModel : ViewModel() {
    private val repository = CatalogSearchRepository()
    private var searchJob: Job? = null

    var filters by mutableStateOf(SearchFilters())
        private set
    var categories by mutableStateOf<List<CatalogFilterOption>>(emptyList())
        private set
    var state by mutableStateOf<CatalogState<CatalogSearchResults>>(CatalogState.Idle)
        private set

    // Dipanggil setiap layar dibuka. Hasil lama tetap tampil sampai data terbaru datang.
    fun refresh() = load(keepResult = true)

    fun editQuery(value: String) {
        filters = filters.copy(query = value.take(100))
        load(waitForTyping = true)
    }

    // null berarti "Semua", jadi filter pada kelompok itu mati.
    fun selectTaste(id: Long?) {
        filters = filters.copy(tasteId = id)
        applyFilter()
    }

    fun selectServing(id: Long?) {
        filters = filters.copy(servingId = id)
        applyFilter()
    }

    fun selectPrice(limit: Int?) {
        filters = filters.copy(maxPrice = limit)
        applyFilter()
    }

    // Dibuka dari pilihan budget di Home: filter lama dibersihkan, lalu harga langsung aktif.
    fun startWithBudget(maxPrice: Int) {
        filters = SearchFilters(maxPrice = maxPrice)
        load()
    }

    fun reset() {
        filters = SearchFilters()
        load()
    }

    fun retry() = load()

    // Daftar tidak dikosongkan dulu supaya layar cukup digambar sekali (PERF-002).
    // Tanda memuat baru muncul kalau server belum menjawab dalam 0,3 detik.
    private fun applyFilter() {
        load(keepResult = true)
        val job = searchJob
        viewModelScope.launch {
            delay(300)
            if (job === searchJob && job?.isActive == true) state = CatalogState.Loading
        }
    }

    private fun load(waitForTyping: Boolean = false, keepResult: Boolean = false) {
        // Pencarian lama dibatalkan supaya hasil yang datang terlambat tidak menimpa hasil baru.
        searchJob?.cancel()
        val current = filters
        if (!keepResult || state !is CatalogState.Ready) state = CatalogState.Loading
        searchJob = viewModelScope.launch {
            try {
                if (waitForTyping) delay(300)
                val result = repository.search(current.query, current.tasteId, current.servingId, current.maxPrice)
                if (current != filters) return@launch
                categories = result.categories
                state = CatalogState.Ready(result)
            } catch (error: CancellationException) {
                throw error
            } catch (error: HttpException) {
                state = CatalogState.Failed(
                    if (error.code() == 400) "Filter tidak valid. Tekan Reset Filter."
                    else "Pencarian gagal. Coba lagi."
                )
            } catch (_: IOException) {
                state = CatalogState.Failed("Tidak bisa terhubung ke server MakMur.")
            } catch (_: Exception) {
                state = CatalogState.Failed("Hasil pencarian gagal dibaca.")
            }
        }
    }
}
