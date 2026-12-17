package id.antasari.p05.wargahub.ui

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.antasari.p05.wargahub.R
import id.antasari.p05.wargahub.data.LaporanEntity
import id.antasari.p05.wargahub.data.LaporanRepository
import id.antasari.p05.wargahub.data.LaporanTidakAdaException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormState(
    val memuat: Boolean = false,
    val data: LaporanEntity? = null,
    val dapatEdit: Boolean = true,
    val sibuk: Boolean = false,
    @StringRes val pesan: Int? = null,
    val selesai: Boolean = false,
)

class FormViewModel(private val repo: LaporanRepository, private val id: Long) : ViewModel() {
    private val _ui = MutableStateFlow(FormState(memuat = id != 0L, dapatEdit = id == 0L))
    val ui = _ui.asStateFlow()

    init {
        if (id != 0L) viewModelScope.launch {
            try {
                val data = repo.baca(id)
                _ui.value = if (data == null) {
                    FormState(dapatEdit = false, pesan = R.string.laporan_tidak_ada)
                } else {
                    FormState(data = data)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _ui.value = FormState(dapatEdit = false, pesan = R.string.laporan_gagal_baca)
            }
        }
    }

    fun simpan(judul: String, kategori: String, deskripsi: String) = jalankan {
        repo.simpan(id, judul, kategori, deskripsi)
    }

    fun hapus() {
        if (id > 0L) jalankan { repo.hapus(id) }
    }

    private fun jalankan(blok: suspend () -> Unit) {
        val state = _ui.value
        if (!state.dapatEdit || state.sibuk || state.selesai) return
        _ui.update { it.copy(sibuk = true, pesan = R.string.operasi_memproses) }
        viewModelScope.launch {
            try {
                blok()
                _ui.update { it.copy(selesai = true, pesan = null) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: IllegalArgumentException) {
                _ui.update { it.copy(pesan = R.string.periksa_isian) }
            } catch (_: LaporanTidakAdaException) {
                _ui.update { it.copy(dapatEdit = false, pesan = R.string.laporan_tidak_ada) }
            } catch (_: Exception) {
                _ui.update { it.copy(pesan = R.string.operasi_gagal) }
            } finally {
                _ui.update { it.copy(sibuk = false) }
            }
        }
    }
}
