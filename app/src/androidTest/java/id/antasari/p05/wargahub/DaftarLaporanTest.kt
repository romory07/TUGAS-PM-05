package id.antasari.p05.wargahub

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.view.descendants
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DaftarLaporanTest {
    @Test
    fun viewportLandscapePendekMasihMenyediakanRuangDaftar() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java)).use { scenario ->
            scenario.onActivity { activity ->
                val root = activity.findViewById<View>(R.id.mainRoot)
                val list = activity.findViewById<View>(R.id.rvLaporan)
                val density = activity.resources.displayMetrics.density
                fun exact(dp: Int) = View.MeasureSpec.makeMeasureSpec((dp * density).toInt(), View.MeasureSpec.EXACTLY)
                root.measure(exact(800), exact(160))
                assertTrue("Daftar tidak boleh kehilangan seluruh tinggi viewport", list.measuredHeight > 0)
            }
        }
    }

    @Test
    fun daftarMenampilkanAksiTambah() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java)).use { scenario ->
            scenario.onActivity { activity ->
                val root = activity.findViewById<ViewGroup>(android.R.id.content)
                assertTrue("Tombol Tambah Laporan harus terlihat", root.descendants
                    .filterIsInstance<Button>().any { it.isShown && it.text.toString() == "Tambah Laporan" })
            }
        }
    }
}
