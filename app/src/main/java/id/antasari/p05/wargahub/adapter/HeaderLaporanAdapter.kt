package id.antasari.p05.wargahub.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import id.antasari.p05.wargahub.R
import id.antasari.p05.wargahub.databinding.ItemHeaderLaporanBinding
import id.antasari.p05.wargahub.ui.DaftarState

class HeaderLaporanAdapter(private val tambah: () -> Unit, private val aturUrutan: (Boolean) -> Unit) :
    RecyclerView.Adapter<HeaderLaporanAdapter.Holder>() {
    private var state = DaftarState()

    fun tampilkan(state: DaftarState) {
        if (this.state == state) return
        this.state = state
        notifyItemChanged(0, Unit)
    }

    override fun getItemCount(): Int = 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder = Holder(
        ItemHeaderLaporanBinding.inflate(LayoutInflater.from(parent.context), parent, false),
    )

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(state, tambah, aturUrutan)
    }

    class Holder(private val binding: ItemHeaderLaporanBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(state: DaftarState, tambah: () -> Unit, aturUrutan: (Boolean) -> Unit) {
            val context = binding.root.context
            binding.btnTambah.setOnClickListener { tambah() }
            binding.tvStatus.text = when {
                state.memuat -> context.getString(R.string.memuat)
                state.gagal -> context.getString(R.string.daftar_gagal)
                state.data.isEmpty() -> context.getString(R.string.daftar_kosong)
                else -> context.getString(R.string.jumlah_laporan, state.data.size)
            }
            val pesan = if (state.preferensiSibuk) R.string.preferensi_memproses else state.pesanPreferensi
            binding.tvPreferensi.text = pesan?.let { context.getString(it) }.orEmpty()
            binding.tvPreferensi.isVisible = pesan != null
            binding.cbTerbaru.setOnCheckedChangeListener(null)
            binding.cbTerbaru.isChecked = state.terbaru
            binding.cbTerbaru.isEnabled = !state.memuat && !state.preferensiSibuk && !state.gagal
            binding.cbTerbaru.setOnCheckedChangeListener { _, aktif -> aturUrutan(aktif) }
        }
    }
}
