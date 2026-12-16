package com.example.afn_momogi

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.afn_momogi.databinding.ActivityKlasemenBinding
import com.google.android.material.tabs.TabLayout

class KlasemenActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKlasemenBinding

    private val grupA = listOf(
        KlasemenItem(1, "Garuda Melayu FC", 5, "+9", 13),
        KlasemenItem(2, "Vamos Riau FC", 5, "+6", 11),
        KlasemenItem(3, "PCR Futsal Club", 5, "+3", 9),
        KlasemenItem(4, "Melayu Pride FC", 5, "0", 6),
        KlasemenItem(5, "Pekanbaru United", 5, "-4", 3)
    )

    private val grupB = listOf(
        KlasemenItem(1, "Riau United FC", 5, "+8", 12),
        KlasemenItem(2, "Putra Melayu", 5, "+4", 10),
        KlasemenItem(3, "Siak Futsal", 5, "+1", 7),
        KlasemenItem(4, "Kampar FC", 5, "-3", 4)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKlasemenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.rvKlasemen.layoutManager = LinearLayoutManager(this)
        binding.rvKlasemen.adapter = KlasemenAdapter(grupA)

        binding.tabKlasemen.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                val data = if (tab?.position == 1) grupB else grupA
                binding.rvKlasemen.adapter = KlasemenAdapter(data)
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }
}