package id.antasari.p05.wargahub.data

class LaporanTidakAdaException : Exception("Laporan tidak ditemukan.")

internal const val MAKS_JUDUL = 160
internal const val MAKS_DESKRIPSI = 4_000

class LaporanRepository(private val dao: LaporanDao) {
    val laporan = dao.amatiSemua()
    private val kategoriValid = setOf(
        "Jalan rusak", "Sampah menumpuk", "Lampu jalan padam", "Drainase tersumbat", "Lainnya",
    )

    suspend fun baca(id: Long): LaporanEntity? = if (id > 0L) dao.baca(id) else null

    suspend fun simpan(id: Long, judul: String, kategori: String, deskripsi: String): Long {
        require(id >= 0L) { "ID laporan tidak valid." }
        val data = LaporanEntity(id, judul.trim(), kategori, deskripsi.trim())
        require(data.judul.length in 5..MAKS_JUDUL) { "Judul harus 5–$MAKS_JUDUL karakter." }
        require(kategori in kategoriValid) { "Pilih kategori yang valid." }
        require(data.deskripsi.length in 20..MAKS_DESKRIPSI) {
            "Deskripsi harus 20–$MAKS_DESKRIPSI karakter."
        }

        if (id == 0L) return dao.tambah(data)
        if (dao.ubah(data) != 1) throw LaporanTidakAdaException()
        return id
    }

    suspend fun hapus(id: Long) {
        require(id > 0L) { "ID laporan tidak valid." }
        if (dao.hapus(id) != 1) throw LaporanTidakAdaException()
    }
}
