package com.example.afn_momogi

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.afn_momogi.databinding.FragmentPembayaranBinding
import com.example.afn_momogi.databinding.ItemPembayaranBinding
import com.example.afn_momogi.network.PembayaranItem
import com.example.afn_momogi.network.SupabaseClient
import com.google.android.material.tabs.TabLayout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.NumberFormat
import java.util.Locale

class PembayaranFragment : Fragment() {

    private var _binding: FragmentPembayaranBinding? = null
    private val binding get() = _binding!!
    private val allInvoices = mutableListOf<PembayaranItem>()
    private var filterTab = 0 // 0=Semua, 1=Menunggu, 2=Selesai

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPembayaranBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvPembayaran.layoutManager = LinearLayoutManager(requireContext())

        binding.tabPembayaran.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                filterTab = tab?.position ?: 0
                renderList()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        loadPembayaran()
    }

    override fun onResume() {
        super.onResume()
        loadPembayaran()
    }

    private fun loadPembayaran() {
        SupabaseClient.api.getPembayaran().enqueue(object : Callback<List<PembayaranItem>> {
            override fun onResponse(call: Call<List<PembayaranItem>>, response: Response<List<PembayaranItem>>) {
                if (response.isSuccessful && _binding != null) {
                    allInvoices.clear()
                    allInvoices.addAll(response.body() ?: emptyList())
                    renderList()
                }
            }

            override fun onFailure(call: Call<List<PembayaranItem>>, t: Throwable) {
                if (isAdded) Toast.makeText(requireContext(), "Gagal muat tagihan: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun renderList() {
        if (_binding == null) return
        val totalLunas = allInvoices.filter { it.status == "Lunas" }.sumOf { it.nominal }
        val countLunas = allInvoices.count { it.status == "Lunas" }
        val countWait = allInvoices.count { it.status != "Lunas" }
        val fmtTotal = NumberFormat.getIntegerInstance(Locale("id", "ID")).format(totalLunas)

        binding.tvTotalBayar.text = "Rp $fmtTotal"
        binding.tvRingkasanCount.text = "$countLunas Lunas • $countWait Menunggu Bayar"

        val filtered = when (filterTab) {
            1 -> allInvoices.filter { it.status != "Lunas" }
            2 -> allInvoices.filter { it.status == "Lunas" }
            else -> allInvoices
        }
        binding.rvPembayaran.adapter = InvoiceAdapter(filtered)
    }

    private fun konfirmasiHapus(item: PembayaranItem) {
        val id = item.id ?: return
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Tagihan?")
            .setMessage("Hapus tagihan \"${item.judul}\" dari daftar?")
            .setPositiveButton("Hapus") { _, _ ->
                SupabaseClient.api.deletePembayaran("eq.$id").enqueue(object : Callback<Void> {
                    override fun onResponse(call: Call<Void>, response: Response<Void>) {
                        if (response.isSuccessful) {
                            Toast.makeText(requireContext(), "Tagihan dihapus", Toast.LENGTH_SHORT).show()
                            loadPembayaran()
                        }
                    }
                    override fun onFailure(call: Call<Void>, t: Throwable) {}
                })
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    inner class InvoiceAdapter(private val items: List<PembayaranItem>) :
        RecyclerView.Adapter<InvoiceAdapter.VH>() {

        inner class VH(val b: ItemPembayaranBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemPembayaranBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val inv = items[position]
            val isLunas = inv.status == "Lunas"
            val fmt = NumberFormat.getIntegerInstance(Locale("id", "ID")).format(inv.nominal)

            holder.b.tvInvJudul.text = inv.judul
            holder.b.tvInvTanggal.text = "#INV-${inv.id ?: "-"} • ${inv.tanggal}"
            holder.b.tvInvNominal.text = "Rp $fmt"
            holder.b.tvInvStatus.text = inv.status

            if (isLunas) {
                holder.b.tvInvStatus.setBackgroundResource(R.drawable.green_chip_bg)
                holder.b.tvInvStatus.setTextColor(0xFF16865A.toInt())
                holder.b.tvInvNominal.setTextColor(0xFF17181B.toInt())
                holder.b.btnInvAksi.text = "Bukti Lunas"
                holder.b.btnInvAksi.setBackgroundColor(0xFFE6F5EE.toInt())
                holder.b.btnInvAksi.setTextColor(0xFF16865A.toInt())
            } else {
                holder.b.tvInvStatus.setBackgroundResource(R.drawable.status_chip_bg)
                holder.b.tvInvStatus.setTextColor(0xFFB78103.toInt())
                holder.b.tvInvNominal.setTextColor(0xFFC62828.toInt())
                holder.b.btnInvAksi.text = "Bayar QRIS"
                holder.b.btnInvAksi.setBackgroundColor(0xFFC62828.toInt())
                holder.b.btnInvAksi.setTextColor(0xFFFFFFFF.toInt())
            }

            holder.b.btnInvAksi.setOnClickListener {
                val intent = Intent(requireContext(), BayarQrisActivity::class.java).apply {
                    putExtra("ID_PEMBAYARAN", inv.id ?: -1L)
                    putExtra("JUDUL", inv.judul)
                    putExtra("NOMINAL", inv.nominal)
                    putExtra("STATUS", inv.status)
                }
                startActivity(intent)
            }

            holder.b.root.setOnLongClickListener {
                konfirmasiHapus(inv)
                true
            }
        }

        override fun getItemCount(): Int = items.size
    }
}