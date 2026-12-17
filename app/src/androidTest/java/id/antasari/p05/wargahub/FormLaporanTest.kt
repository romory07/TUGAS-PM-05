package id.antasari.p05.wargahub

import android.content.Intent
import android.graphics.Bitmap
import android.os.SystemClock
import android.view.View
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FormLaporanTest {
    private val instrumentasi = InstrumentationRegistry.getInstrumentation()
    private val app get() = instrumentasi.targetContext.applicationContext as WargaHubApp
    private val deskripsi = "Ini deskripsi fiktif yang cukup panjang untuk pengujian."

    @Test
    fun tigaInputTidakValidDitolakTanpaMenulis() {
        val sebelum = runBlocking { app.repository.laporan.first() }
        bukaForm(0L).use { scenario ->
            scenario.onActivity { activity ->
                val judul = activity.findViewById<EditText>(R.id.etJudul)
                val isi = activity.findViewById<EditText>(R.id.etDeskripsi)
                val kategori = activity.findViewById<Spinner>(R.id.spinnerKategori)
                val simpan = activity.findViewById<View>(R.id.btnSimpan)
                judul.setText("Abc")
                simpan.performClick()
                assertEquals(activity.getString(R.string.error_judul), judul.error.toString())

                judul.setText("UJI-P05 validasi")
                isi.setText(deskripsi)
                simpan.performClick()
                assertEquals(activity.getString(R.string.error_kategori), status(activity))

                kategori.setSelection(1)
                isi.setText("Pendek")
                simpan.performClick()
                assertEquals(activity.getString(R.string.error_deskripsi), isi.error.toString())
                assertEquals("UJI-P05 validasi", judul.text.toString())
            }
        }
        assertEquals(sebelum, runBlocking { app.repository.laporan.first() })
    }

    @Test
    fun rekreasiFormTambahMempertahankanDraf() {
        bukaForm(0L).use { scenario ->
            isiDraf(scenario)
            scenario.recreate()
            cekDraf(scenario)
        }
    }

    @Test
    fun rekreasiFormUbahTidakMenimpaDrafDenganDataAwal() {
        val id = runBlocking { app.repository.simpan(0L, "UJI-P05-ROTASI-AWAL", "Lainnya", deskripsi) }
        try {
            bukaForm(id).use { scenario ->
                tunggu(scenario) { it.findViewById<View>(R.id.btnSimpan).isEnabled }
                scenario.onActivity {
                    assertEquals("UJI-P05-ROTASI-AWAL", it.findViewById<EditText>(R.id.etJudul).text.toString())
                }
                isiDraf(scenario)
                scenario.recreate()
                cekDraf(scenario)
            }
        } finally {
            runBlocking { app.repository.hapus(id) }
        }
    }

    @Test
    fun idTidakAdaMenonaktifkanSimpanDanHapus() {
        bukaForm(-99L).use { scenario ->
            tunggu(scenario) { status(it) == it.getString(R.string.laporan_tidak_ada) }
            scenario.onActivity {
                assertFalse(it.findViewById<View>(R.id.btnSimpan).isEnabled)
                assertFalse(it.findViewById<View>(R.id.btnHapus).isShown)
                assertTrue(it.findViewById<View>(R.id.btnKembali).isEnabled)
            }
            val gambar = checkNotNull(instrumentasi.uiAutomation.takeScreenshot())
            app.cacheDir.resolve("T21-id-tidak-ada.png").outputStream().use {
                check(gambar.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        }
    }

    @Test
    fun teksSangatPanjangDibatasiSebelumRekreasi() {
        bukaForm(0L).use { scenario ->
            scenario.onActivity {
                val judul = it.findViewById<EditText>(R.id.etJudul)
                val isi = it.findViewById<EditText>(R.id.etDeskripsi)
                judul.setText("J".repeat(20_000))
                isi.setText("D".repeat(20_000))
                assertEquals(160, judul.length())
                assertEquals(4_000, isi.length())
            }
            scenario.recreate()
            scenario.onActivity {
                assertEquals(160, it.findViewById<EditText>(R.id.etJudul).length())
                assertEquals(4_000, it.findViewById<EditText>(R.id.etDeskripsi).length())
            }
        }
    }

    @Test
    fun repositoryMenolakUkuranDiLuarBatas() = runBlocking {
        for ((judul, isi) in listOf("J".repeat(161) to deskripsi, "Judul valid" to "D".repeat(4_001))) {
            val hasil = runCatching { app.repository.simpan(0L, judul, "Lainnya", isi) }
            hasil.getOrNull()?.let { app.repository.hapus(it) }
            assertTrue(hasil.exceptionOrNull() is IllegalArgumentException)
        }
    }

    private fun bukaForm(id: Long): ActivityScenario<FormActivity> = ActivityScenario.launch(
        Intent(app, FormActivity::class.java).putExtra(FormActivity.EXTRA_ID, id),
    )

    private fun isiDraf(scenario: ActivityScenario<FormActivity>) {
        scenario.onActivity {
            it.findViewById<EditText>(R.id.etJudul).setText("Draf rotasi")
            it.findViewById<EditText>(R.id.etDeskripsi).setText(deskripsi)
            it.findViewById<Spinner>(R.id.spinnerKategori).setSelection(2)
        }
    }

    private fun cekDraf(scenario: ActivityScenario<FormActivity>) {
        scenario.onActivity {
            assertEquals("Draf rotasi", it.findViewById<EditText>(R.id.etJudul).text.toString())
            assertEquals(deskripsi, it.findViewById<EditText>(R.id.etDeskripsi).text.toString())
            assertEquals(2, it.findViewById<Spinner>(R.id.spinnerKategori).selectedItemPosition)
        }
    }

    private fun status(activity: FormActivity) = activity.findViewById<TextView>(R.id.tvStatus).text.toString()

    private fun tunggu(scenario: ActivityScenario<FormActivity>, cocok: (FormActivity) -> Boolean) {
        val batas = SystemClock.uptimeMillis() + 5_000L
        do {
            var sesuai = false
            scenario.onActivity { sesuai = cocok(it) }
            if (sesuai) return
            SystemClock.sleep(30L)
        } while (SystemClock.uptimeMillis() < batas)
        error("State UI tidak tercapai sebelum batas waktu")
    }
}
