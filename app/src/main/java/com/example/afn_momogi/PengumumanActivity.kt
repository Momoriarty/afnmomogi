package com.example.afn_momogi

import android.os.Bundle
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.afn_momogi.databinding.ActivityPengumumanBinding

class PengumumanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPengumumanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPengumumanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val pengumumanData = listOf(
            mapOf("title" to "Registrasi Liga Futsal 2026 Dibuka", "desc" to "Pendaftaran tim dibuka hingga 25 Nov 2026."),
            mapOf("title" to "Perubahan Venue Matchday 6", "desc" to "Pertandingan semifinal dialihkan ke Riau Sport Center."),
            mapOf("title" to "Aturan Akumulasi Kartu", "desc" to "2 kartu kuning otomatis larang main 1 laga.")
        )

        val adapter = SimpleAdapter(
            this,
            pengumumanData,
            android.R.layout.simple_list_item_2,
            arrayOf("title", "desc"),
            intArrayOf(android.R.id.text1, android.R.id.text2)
        )
        binding.lvPengumuman.adapter = adapter

        binding.lvPengumuman.setOnItemClickListener { _, _, position, _ ->
            Toast.makeText(this, "Info: ${pengumumanData[position]["title"]}", Toast.LENGTH_SHORT).show()
        }
    }
}