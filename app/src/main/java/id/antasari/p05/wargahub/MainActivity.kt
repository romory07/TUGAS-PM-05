package id.antasari.p05.wargahub

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import id.antasari.p05.wargahub.adapter.HeaderLaporanAdapter
import id.antasari.p05.wargahub.adapter.LaporanAdapter
import id.antasari.p05.wargahub.databinding.ActivityMainBinding
import id.antasari.p05.wargahub.ui.AppViewModelFactory
import id.antasari.p05.wargahub.ui.MainViewModel
import id.antasari.p05.wargahub.ui.aturAreaAman
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private val vm: MainViewModel by viewModels {
        AppViewModelFactory(application as WargaHubApp)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aturAreaAman(binding.root)

        val header = HeaderLaporanAdapter({ bukaForm(0L) }, vm::aturUrutan)
        val adapter = LaporanAdapter(::bukaForm)
        binding.rvLaporan.layoutManager = LinearLayoutManager(this)
        binding.rvLaporan.adapter = ConcatAdapter(header, adapter)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.ui.collect { state ->
                    header.tampilkan(state)
                    adapter.submitList(state.data)
                }
            }
        }
    }

    private fun bukaForm(id: Long) {
        startActivity(Intent(this, FormActivity::class.java).putExtra(FormActivity.EXTRA_ID, id))
    }
}