package id.antasari.p05.wargahub

import android.os.Bundle
import android.text.InputFilter
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import id.antasari.p05.wargahub.data.MAKS_DESKRIPSI
import id.antasari.p05.wargahub.data.MAKS_JUDUL
import id.antasari.p05.wargahub.databinding.ActivityFormBinding
import id.antasari.p05.wargahub.ui.AppViewModelFactory
import id.antasari.p05.wargahub.ui.FormState
import id.antasari.p05.wargahub.ui.FormViewModel
import id.antasari.p05.wargahub.ui.aturAreaAman
import kotlinx.coroutines.launch

class FormActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFormBinding
    private var sudahIsi = false
    private var restorasiSelesai = false
    private val idLaporan get() = intent.getLongExtra(EXTRA_ID, 0L)
    private val vm: FormViewModel by viewModels {
        AppViewModelFactory(application as WargaHubApp, idLaporan)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityFormBinding.inflate(layoutInflater)
        binding.etJudul.filters += InputFilter.LengthFilter(MAKS_JUDUL)
        binding.etDeskripsi.filters += InputFilter.LengthFilter(MAKS_DESKRIPSI)
        setContentView(binding.root)
        aturAreaAman(binding.root)

        sudahIsi = savedInstanceState?.getBoolean(KEY_TERISI) ?: false
        binding.tvPetunjuk.setText(if (idLaporan == 0L) R.string.info_tambah else R.string.info_ubah)
        binding.btnSimpan.setOnClickListener { validasiDanSimpan() }
        binding.btnKembali.setOnClickListener { kembaliJikaSiap() }
        onBackPressedDispatcher.addCallback(this) { kembaliJikaSiap() }
        binding.btnHapus.setOnClickListener {
            if (!vm.ui.value.dapatEdit || vm.ui.value.sibuk || vm.ui.value.selesai) return@setOnClickListener
            AlertDialog.Builder(this)
                .setMessage(R.string.konfirmasi_hapus)
                .setNegativeButton(R.string.batal, null)
                .setPositiveButton(R.string.ya_hapus) { _, _ -> vm.hapus() }
                .show()
        }

        tampilkan(vm.ui.value)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) { vm.ui.collect(::tampilkan) }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        // Android restores EditText and Spinner after onStart. Prefill only after that step.
        restorasiSelesai = true
        tampilkan(vm.ui.value)
    }

    private fun tampilkan(state: FormState) {
        if (state.selesai) {
            finish()
            return
        }
        if (restorasiSelesai && !state.memuat && state.dapatEdit && !sudahIsi) {
            state.data?.let { data ->
                binding.etJudul.setText(data.judul)
                binding.etDeskripsi.setText(data.deskripsi)
                val opsi = resources.getStringArray(R.array.kategori_laporan)
                binding.spinnerKategori.setSelection(opsi.indexOf(data.kategori).coerceAtLeast(0))
            }
            sudahIsi = true
        }
        binding.tvId.isVisible = state.data != null
        state.data?.let { binding.tvId.text = getString(R.string.id_laporan, it.id) }

        val aktif = restorasiSelesai && !state.memuat && state.dapatEdit && !state.sibuk
        binding.etJudul.isEnabled = aktif
        binding.etDeskripsi.isEnabled = aktif
        binding.spinnerKategori.isEnabled = aktif
        binding.btnSimpan.isEnabled = aktif
        binding.btnHapus.isVisible = idLaporan > 0L && state.data != null
        binding.btnHapus.isEnabled = aktif
        binding.btnKembali.isEnabled = !state.sibuk
        binding.tvStatus.setText(if (state.memuat) R.string.memuat else state.pesan ?: R.string.catatan_lokal)
    }

    private fun validasiDanSimpan() {
        val state = vm.ui.value
        if (!state.dapatEdit || state.sibuk || state.selesai) return
        binding.etJudul.error = null
        binding.etDeskripsi.error = null
        binding.tvStatus.setText(R.string.catatan_lokal)
        val judul = binding.etJudul.text.toString().trim()
        val deskripsi = binding.etDeskripsi.text.toString().trim()
        when {
            judul.length < 5 -> {
                binding.etJudul.requestFocus()
                binding.etJudul.error = getString(R.string.error_judul)
            }
            binding.spinnerKategori.selectedItemPosition <= 0 -> {
                binding.tvStatus.setText(R.string.error_kategori)
                binding.spinnerKategori.requestFocus()
            }
            deskripsi.length < 20 -> {
                binding.etDeskripsi.requestFocus()
                binding.etDeskripsi.error = getString(R.string.error_deskripsi)
            }
            else -> vm.simpan(judul, binding.spinnerKategori.selectedItem.toString(), deskripsi)
        }
    }

    private fun kembaliJikaSiap() {
        if (!vm.ui.value.sibuk) finish()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(KEY_TERISI, sudahIsi)
        super.onSaveInstanceState(outState)
    }

    companion object {
        const val EXTRA_ID = "laporan_id"
        private const val KEY_TERISI = "form_terisi"
    }
}
