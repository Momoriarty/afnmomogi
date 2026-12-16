package com.example.afn_momogi

import android.content.Context
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.afn_momogi.databinding.FragmentAdminKelolaBinding
import com.example.afn_momogi.databinding.ItemAdminTimBinding
import com.example.afn_momogi.network.PembayaranItem
import com.example.afn_momogi.network.SupabaseClient
import com.example.afn_momogi.network.TimItem
import com.google.android.material.tabs.TabLayout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminKelolaFragment : Fragment() {

    private var _binding: FragmentAdminKelolaBinding? = null
    private val binding get() = _binding!!
    private val listTim = mutableListOf<TimItem>()
    private val listPembayaran = mutableListOf<PembayaranItem>()
    private var tabIndex = 0 // 0=Tim Terdaftar, 1=Event

    private val defaultEvents = mutableListOf(
        "Melayu Champions League • Rp 150.000 • Riau Sport Center",
        "Pekanbaru Futsal Series • Rp 120.000 • Vamos Arena",
        "Riau Sparring Night • Rp 80.000 • Arena Futsal PCR",
        "Garuda Community Cup • Rp 100.000 • Gelanggang Remaja"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminKelolaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvAdminKelola.layoutManager = LinearLayoutManager(requireContext())

        val sp = requireContext().getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE)
        sp.getStringSet("admin_events_extra", emptySet())?.forEach {
            if (!defaultEvents.contains(it)) defaultEvents.add(0, it)
        }

        binding.tabAdminKelola.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tabIndex = tab?.position ?: 0
                updateTampilanTab()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        binding.btnTambahEvent.setOnClickListener { dialogTambahEvent() }
        muatDataSupabase()
    }

    private fun muatDataSupabase() {
        SupabaseClient.api.getPembayaran().enqueue(object : Callback<List<PembayaranItem>> {
            override fun onResponse(call: Call<List<PembayaranItem>>, response: Response<List<PembayaranItem>>) {
                if (response.isSuccessful) {
                    listPembayaran.clear()
                    listPembayaran.addAll(response.body() ?: emptyList())
                }
                SupabaseClient.api.getTim().enqueue(object : Callback<List<TimItem>> {
                    override fun onResponse(call: Call<List<TimItem>>, r: Response<List<TimItem>>) {
                        if (_binding != null && r.isSuccessful) {
                            listTim.clear()
                            listTim.addAll(r.body() ?: emptyList())
                            updateTampilanTab()
                        }
                    }
                    override fun onFailure(call: Call<List<TimItem>>, t: Throwable) {}
                })
            }
            override fun onFailure(call: Call<List<PembayaranItem>>, t: Throwable) {}
        })
    }

    private fun updateTampilanTab() {
        if (_binding == null) return
        if (tabIndex == 0) {
            binding.tvInfoAutoTim.visibility = View.VISIBLE
            binding.btnTambahEvent.visibility = View.GONE
            binding.rvAdminKelola.adapter = AdminTimAdapter(listTim)
        } else {
            binding.tvInfoAutoTim.visibility = View.GONE
            binding.btnTambahEvent.visibility = View.VISIBLE
            binding.rvAdminKelola.adapter = AdminEventAdapter(defaultEvents)
        }
    }

    private fun dialogTambahEvent() {
        val box = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 0)
        }
        val etNama = EditText(requireContext()).apply { hint = "Nama Turnamen" }
        val etBiaya = EditText(requireContext()).apply {
            hint = "Biaya (Rp)"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText("150000")
        }
        val etVenue = EditText(requireContext()).apply { hint = "Lokasi Venue" }
        box.addView(etNama); box.addView(etBiaya); box.addView(etVenue)

        AlertDialog.Builder(requireContext())
            .setTitle("Tambah Turnamen Baru")
            .setView(box)
            .setPositiveButton("Simpan") { _, _ ->
                val nama = etNama.text.toString().trim().ifEmpty { "Riau Open Futsal Cup" }
                val biaya = etBiaya.text.toString().trim().ifEmpty { "150000" }
                val venue = etVenue.text.toString().trim().ifEmpty { "Arena Futsal PCR" }
                val itemStr = "$nama • Rp $biaya • $venue"
                defaultEvents.add(0, itemStr)

                val sp = requireContext().getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE)
                val saved = (sp.getStringSet("admin_events_extra", emptySet()) ?: emptySet()).toMutableSet()
                saved.add(itemStr)
                sp.edit().putStringSet("admin_events_extra", saved).apply()

                updateTampilanTab()
                Toast.makeText(requireContext(), "Event baru ditambahkan!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    inner class AdminTimAdapter(private val items: List<TimItem>) :
        RecyclerView.Adapter<AdminTimAdapter.VH>() {

        inner class VH(val b: ItemAdminTimBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemAdminTimBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val tm = items[position]
            val belumBayar = listPembayaran.any {
                it.status != "Lunas" && it.judul.contains(tm.nama_tim, ignoreCase = true)
            }

            holder.b.tvAdminNamaTim.text = tm.nama_tim
            holder.b.tvAdminDetailTim.text = "${tm.turnamen ?: "Turnamen"} • PJ: ${tm.namaPeserta} • ${tm.no_wa}"

            if (belumBayar) {
                holder.b.tvAdminStatusTim.text = "Menunggu Bayar"
                holder.b.tvAdminStatusTim.setBackgroundResource(R.drawable.status_chip_bg)
                holder.b.tvAdminStatusTim.setTextColor(0xFFB78103.toInt())
                holder.b.tvAdminKetBayar.text = "⏳ Menunggu pelunasan QRIS user"
                holder.b.tvAdminKetBayar.setTextColor(0xFFB78103.toInt())
            } else {
                holder.b.tvAdminStatusTim.text = "Terdaftar"
                holder.b.tvAdminStatusTim.setBackgroundResource(R.drawable.green_chip_bg)
                holder.b.tvAdminStatusTim.setTextColor(0xFF16865A.toInt())
                holder.b.tvAdminKetBayar.text = "✓ Lunas via QRIS (Otomatis Terdaftar)"
                holder.b.tvAdminKetBayar.setTextColor(0xFF16865A.toInt())
            }

            holder.b.btnAdminHapusTim.setOnClickListener {
                val id = tm.id ?: return@setOnClickListener
                SupabaseClient.api.deleteTim("eq.$id").enqueue(object : Callback<Void> {
                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        if (response.isSuccessful) {
                            Toast.makeText(requireContext(), "Tim dihapus!", Toast.LENGTH_SHORT).show()
                            muatDataSupabase()
                        }
                    }
                    override fun onFailure(call: Call<Void>, t: Throwable) {}
                })
            }
        }

        override fun getItemCount(): Int = items.size
    }

    inner class AdminEventAdapter(private val events: List<String>) :
        RecyclerView.Adapter<AdminEventAdapter.VH>() {

        inner class VH(val b: ItemAdminTimBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemAdminTimBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val parts = events[position].split(" • ")
            holder.b.tvAdminNamaTim.text = parts.getOrNull(0) ?: events[position]
            holder.b.tvAdminDetailTim.text = "${parts.getOrNull(2) ?: "Pekanbaru"} • ${parts.getOrNull(1) ?: ""}"
            holder.b.tvAdminStatusTim.text = "Aktif"
            holder.b.tvAdminStatusTim.setBackgroundResource(R.drawable.green_chip_bg)
            holder.b.tvAdminStatusTim.setTextColor(0xFF16865A.toInt())
            holder.b.tvAdminKetBayar.text = "Otomatis Terima Pendaftaran"
            holder.b.btnAdminHapusTim.visibility = View.GONE
        }

        override fun getItemCount(): Int = events.size
    }
}