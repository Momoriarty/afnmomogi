package com.example.afn_momogi

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.afn_momogi.databinding.FragmentJadwalBinding
import com.example.afn_momogi.databinding.ItemTimBinding
import com.example.afn_momogi.jadwal.DaftarTimBottomSheet
import com.example.afn_momogi.network.PembayaranItem
import com.example.afn_momogi.network.SupabaseClient
import com.example.afn_momogi.network.TimItem
import com.google.android.material.tabs.TabLayout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class JadwalFragment : Fragment() {

    private var _binding: FragmentJadwalBinding? = null
    private val binding get() = _binding!!
    private val listTim = mutableListOf<TimItem>()
    private val listPembayaran = mutableListOf<PembayaranItem>()
    private lateinit var adapter: TimAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentJadwalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tabJadwal.getTabAt(1)?.select()
        binding.tabJadwal.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                binding.tvJadwalPeriod.text = "Oktober 2026 (${tab?.text ?: "Mendatang"})"
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        binding.btnCariMatch.setOnClickListener {
            startActivity(Intent(requireContext(), CariMatchActivity::class.java))
        }

        // Klik kartu turnamen -> Halaman 14 Detail Pertandingan
        binding.cardEvent1.setOnClickListener {
            bukaDetail("Melayu Champions League", "2 Okt 2026 • 19.00 WIB", "Riau Sport Center", 150000)
        }
        binding.cardEvent2.setOnClickListener {
            bukaDetail("Pekanbaru Futsal Series", "4 Okt 2026 • 20.30 WIB", "Vamos Arena", 120000)
        }

        // Klik Daftar -> Halaman 15 BottomSheet (bawa info turnamen & biaya)
        binding.btnDaftar1.setOnClickListener {
            DaftarTimBottomSheet.newInstance("Melayu Champions League", 150000)
                .show(parentFragmentManager, "DaftarTimBottomSheet")
        }
        binding.btnDaftar2.setOnClickListener {
            DaftarTimBottomSheet.newInstance("Pekanbaru Futsal Series", 120000)
                .show(parentFragmentManager, "DaftarTimBottomSheet")
        }

        adapter = TimAdapter(listTim) { item -> showAksiTimDialog(item) }
        binding.rvTim.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTim.adapter = adapter

        parentFragmentManager.setFragmentResultListener("refresh_tim", viewLifecycleOwner) { _, _ ->
            loadData()
        }
        loadData()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun bukaDetail(nama: String, jadwal: String, venue: String, biaya: Int) {
        val intent = Intent(requireContext(), DetailActivity::class.java).apply {
            putExtra("NAMA", nama)
            putExtra("JADWAL", jadwal)
            putExtra("VENUE", venue)
            putExtra("BIAYA", biaya)
        }
        startActivity(intent)
    }

    private fun loadData() {
        SupabaseClient.api.getPembayaran().enqueue(object : Callback<List<PembayaranItem>> {
            override fun onResponse(call: Call<List<PembayaranItem>>, response: Response<List<PembayaranItem>>) {
                if (response.isSuccessful) {
                    listPembayaran.clear()
                    listPembayaran.addAll(response.body() ?: emptyList())
                }
                loadTim()
            }
            override fun onFailure(call: Call<List<PembayaranItem>>, t: Throwable) {
                loadTim()
            }
        })
    }

    private fun loadTim() {
        SupabaseClient.api.getTim().enqueue(object : Callback<List<TimItem>> {
            override fun onResponse(call: Call<List<TimItem>>, response: Response<List<TimItem>>) {
                if (response.isSuccessful && _binding != null) {
                    listTim.clear()
                    listTim.addAll(response.body() ?: emptyList())
                    adapter.notifyDataSetChanged()
                }
            }
            override fun onFailure(call: Call<List<TimItem>>, t: Throwable) {
                if (isAdded) Toast.makeText(requireContext(), "Gagal muat tim: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showAksiTimDialog(item: TimItem) {
        val id = item.id ?: return
        AlertDialog.Builder(requireContext())
            .setTitle(item.nama_tim)
            .setItems(arrayOf("Edit Nama Tim", "Hapus Tim")) { _, which ->
                if (which == 0) showEditDialog(id, item.nama_tim) else hapusTim(id)
            }
            .show()
    }

    private fun showEditDialog(id: Long, namaLama: String) {
        val etNama = EditText(requireContext()).apply { setText(namaLama) }
        AlertDialog.Builder(requireContext())
            .setTitle("Edit Nama Tim")
            .setView(etNama)
            .setPositiveButton("Simpan") { _, _ ->
                val namaBaru = etNama.text.toString().trim()
                if (namaBaru.isEmpty()) return@setPositiveButton
                SupabaseClient.api.updateTim("eq.$id", mapOf("nama_tim" to namaBaru))
                    .enqueue(object : Callback<List<TimItem>> {
                        override fun onResponse(call: Call<List<TimItem>>, response: Response<List<TimItem>>) {
                            if (response.isSuccessful) {
                                Toast.makeText(requireContext(), "Tim diperbarui!", Toast.LENGTH_SHORT).show()
                                loadData()
                            }
                        }
                        override fun onFailure(call: Call<List<TimItem>>, t: Throwable) {}
                    })
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapusTim(id: Long) {
        SupabaseClient.api.deleteTim("eq.$id").enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Tim dihapus!", Toast.LENGTH_SHORT).show()
                    loadData()
                }
            }
            override fun onFailure(call: Call<Void>, t: Throwable) {}
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    inner class TimAdapter(
        private val items: List<TimItem>,
        private val onClick: (TimItem) -> Unit
    ) : RecyclerView.Adapter<TimAdapter.VH>() {

        inner class VH(val b: ItemTimBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemTimBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val belumLunas = listPembayaran.any {
                it.status != "Lunas" && it.judul.contains(item.nama_tim, ignoreCase = true)
            }

            holder.b.tvNamaTim.text = item.nama_tim
            holder.b.tvInfoTim.text = "${item.turnamen ?: "Turnamen"} • PJ: ${item.namaPeserta}"
            if (belumLunas) {
                holder.b.tvStatusTim.text = "Menunggu Bayar"
                holder.b.tvStatusTim.setBackgroundResource(R.drawable.status_chip_bg)
                holder.b.tvStatusTim.setTextColor(0xFFB78103.toInt())
            } else {
                holder.b.tvStatusTim.text = "Terdaftar"
                holder.b.tvStatusTim.setBackgroundResource(R.drawable.green_chip_bg)
                holder.b.tvStatusTim.setTextColor(0xFF16865A.toInt())
            }

            holder.b.root.setOnClickListener { onClick(item) }
        }

        override fun getItemCount(): Int = items.size
    }
}