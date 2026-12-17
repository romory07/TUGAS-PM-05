package id.antasari.p05.wargahub.ui

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.antasari.p05.wargahub.R
import id.antasari.p05.wargahub.data.LaporanEntity
import id.antasari.p05.wargahub.data.LaporanRepository
import id.antasari.p05.wargahub.data.PengaturanPreferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DaftarState(
    val memuat: Boolean = true,
    val data: List<LaporanEntity> = emptyList(),
    val terbaru: Boolean = true,
    val preferensiSibuk: Boolean = false,
    @StringRes val pesanPreferensi: Int? = null,
    val gagal: Boolean = false,
)

class MainViewModel(
    private val repo: LaporanRepository,
    private val prefs: PengaturanPreferences,
) : ViewModel() {
    private val _ui = MutableStateFlow(DaftarState())
    val ui = _ui.asStateFlow()
    private val terbaru = MutableStateFlow(true)

    init {
        viewModelScope.launch {
            try {
                terbaru.value = prefs.bacaTerbaru()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _ui.update { it.copy(pesanPreferensi = R.string.preferensi_baca_gagal) }
            }

            try {
                combine(repo.laporan, terbaru) { data, baru ->
                    baru to if (baru) data else data.reversed()
                }.collect { (baru, data) ->
                    _ui.update { it.copy(memuat = false, data = data, terbaru = baru) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _ui.update { it.copy(memuat = false, gagal = true, data = emptyList()) }
            }
        }
    }

    fun aturUrutan(aktif: Boolean) {
        val state = _ui.value
        if (state.memuat || state.preferensiSibuk || state.gagal || aktif == terbaru.value) return
        _ui.update { it.copy(preferensiSibuk = true, pesanPreferensi = null) }
        viewModelScope.launch {
            try {
                check(prefs.simpanTerbaru(aktif))
                terbaru.value = aktif
                _ui.update { it.copy(terbaru = aktif, pesanPreferensi = R.string.preferensi_berhasil) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _ui.update { it.copy(pesanPreferensi = R.string.preferensi_gagal) }
            } finally {
                _ui.update { it.copy(preferensiSibuk = false) }
            }
        }
    }
}
