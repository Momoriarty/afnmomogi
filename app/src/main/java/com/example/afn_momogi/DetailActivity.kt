package com.example.afn_momogi

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.afn_momogi.databinding.ActivityDetailBinding
import com.example.afn_momogi.jadwal.DaftarTimBottomSheet
import java.text.NumberFormat
import java.util.Locale

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val nama = intent.getStringExtra("NAMA") ?: "Melayu Champions League"
        val jadwal = intent.getStringExtra("JADWAL") ?: "2 Okt 2026 • 19.00 WIB"
        val venue = intent.getStringExtra("VENUE") ?: "Riau Sport Center"
        val biaya = intent.getIntExtra("BIAYA", 150000)

        val fmt = NumberFormat.getIntegerInstance(Locale("id", "ID")).format(biaya)
        binding.tvDetailNama.text = nama
        binding.tvDetailJadwal.text = jadwal
        binding.tvDetailVenue.text = venue
        binding.tvDetailBiaya.text = "Rp $fmt"

        binding.btnBagikan.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Yuk daftar turnamen futsal $nama ($jadwal di $venue)! Biaya Rp $fmt via aplikasi GMS.")
            }
            startActivity(Intent.createChooser(shareIntent, "Bagikan Turnamen"))
        }

        binding.btnDaftarSekarang.setOnClickListener {
            DaftarTimBottomSheet.newInstance(nama, biaya)
                .show(supportFragmentManager, "DaftarTimBottomSheet")
        }
    }
}