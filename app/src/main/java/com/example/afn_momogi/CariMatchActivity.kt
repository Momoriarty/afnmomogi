package com.example.afn_momogi

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.afn_momogi.databinding.ActivityCariMatchBinding
import com.example.afn_momogi.databinding.ItemMatchSearchBinding

class CariMatchActivity : AppCompatActivity() {

    data class MatchTournament(
        val name: String,
        val tag: String,
        val datetime: String,
        val venue: String,
        val fee: String,
        val status: String
    )

    private lateinit var binding: ActivityCariMatchBinding
    private var selectedTag = "Semua"
    private var keyword = ""

    private val allMatches = mutableListOf(
        MatchTournament("Melayu Champions League", "Kompetitif", "2 Okt • 19.00 WIB", "Riau Sport Center", "Rp 150.000", "Tersedia"),
        MatchTournament("Pekanbaru Futsal Series", "Kompetitif", "4 Okt • 20.30 WIB", "Vamos Arena", "Rp 120.000", "Tersedia"),
        MatchTournament("Riau Sparring Night", "Sparring", "6 Okt • 21.00 WIB", "Arena Futsal PCR", "Rp 80.000", "Tersedia"),
        MatchTournament("Garuda Community Cup", "Pekanbaru", "8 Okt • 18.45 WIB", "Gelanggang Remaja", "Rp 100.000", "Penuh")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCariMatchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Sinkronkan event baru yang ditambah Admin dari GmsPrefs
        val extraEvents = getSharedPreferences("GmsPrefs", MODE_PRIVATE)
            .getStringSet("admin_events_extra", emptySet()) ?: emptySet()
        extraEvents.forEach { raw ->
            val parts = raw.split(" • ")
            val namaEv = parts.getOrNull(0) ?: return@forEach
            val biayaRaw = parts.getOrNull(1)?.replace("[^0-9]".toRegex(), "")?.toIntOrNull() ?: 150000
            val fmtBiaya = java.text.NumberFormat.getIntegerInstance(java.util.Locale("id", "ID")).format(biayaRaw)
            val venue = parts.getOrNull(2) ?: "Arena Futsal PCR"
            if (allMatches.none { it.name == namaEv }) {
                allMatches.add(0, MatchTournament(namaEv, "Kompetitif", "12 Okt • 19.00 WIB", venue, "Rp $fmtBiaya", "Tersedia"))
            }
        }

        binding.rvMatchSearch.layoutManager = LinearLayoutManager(this)
        updateList()

        binding.etSearchMatch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                keyword = s?.toString().orEmpty().trim()
                updateList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedTag = when (checkedIds.firstOrNull()) {
                R.id.chipKompetitif -> "Kompetitif"
                R.id.chipSparring -> "Sparring"
                R.id.chipPekanbaru -> "Pekanbaru"
                else -> "Semua"
            }
            updateList()
        }
    }

    private fun updateList() {
        val filtered = allMatches.filter { m ->
            val matchTag = selectedTag == "Semua" || m.tag == selectedTag || m.venue.contains(selectedTag, true)
            val matchKey = keyword.isEmpty() || m.name.contains(keyword, true) || m.venue.contains(keyword, true)
            matchTag && matchKey
        }
        binding.rvMatchSearch.adapter = MatchAdapter(filtered)
    }

    inner class MatchAdapter(private val items: List<MatchTournament>) :
        RecyclerView.Adapter<MatchAdapter.VH>() {

        inner class VH(val b: ItemMatchSearchBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemMatchSearchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val m = items[position]
            holder.b.tvMatchTitle.text = m.name
            holder.b.tvMatchMeta.text = "${m.datetime} • ${m.venue}"
            holder.b.tvMatchFee.text = m.fee
            holder.b.tvMatchStatus.text = m.status

            if (m.status == "Tersedia") {
                holder.b.tvMatchStatus.setBackgroundResource(R.drawable.green_chip_bg)
                holder.b.tvMatchStatus.setTextColor(ContextCompat.getColor(this@CariMatchActivity, android.R.color.holo_green_dark))
            } else {
                holder.b.tvMatchStatus.setBackgroundResource(R.drawable.red_chip_bg)
                holder.b.tvMatchStatus.setTextColor(0xFFC62828.toInt())
            }

            holder.b.btnDetail.setOnClickListener {
                val biayaInt = m.fee.replace("[^0-9]".toRegex(), "").toIntOrNull() ?: 150000
                val intent = android.content.Intent(this@CariMatchActivity, DetailActivity::class.java).apply {
                    putExtra("NAMA", m.name)
                    putExtra("JADWAL", m.datetime)
                    putExtra("VENUE", m.venue)
                    putExtra("BIAYA", biayaInt)
                }
                startActivity(intent)
            }
        }

        override fun getItemCount(): Int = items.size
    }
}