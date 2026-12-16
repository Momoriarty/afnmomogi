package com.example.afn_momogi.jadwal

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.example.afn_momogi.BayarQrisActivity
import com.example.afn_momogi.databinding.FragmentDaftarTimBottomSheetBinding
import com.example.afn_momogi.network.PembayaranItem
import com.example.afn_momogi.network.SupabaseClient
import com.example.afn_momogi.network.TimItem
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DaftarTimBottomSheet : BottomSheetDialogFragment() {

    private var _binding: FragmentDaftarTimBottomSheetBinding? = null
    private val binding get() = _binding!!

    companion object {
        fun newInstance(turnamen: String, biaya: Int): DaftarTimBottomSheet {
            return DaftarTimBottomSheet().apply {
                arguments = Bundle().apply {
                    putString("TURNAMEN", turnamen)
                    putInt("BIAYA", biaya)
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDaftarTimBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val turnamen = arguments?.getString("TURNAMEN") ?: "Melayu Champions League"
        val biaya = arguments?.getInt("BIAYA") ?: 150000
        val fmt = NumberFormat.getIntegerInstance(Locale("id", "ID")).format(biaya)

        binding.tvTurnamenTerpilih.text = turnamen
        binding.tvBiayaOtomatis.text = "Rp $fmt"

        val namaDefault = requireContext()
            .getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE)
            .getString("nama", "") ?: ""
        if (namaDefault.isNotEmpty()) binding.etNamaPeserta.setText(namaDefault)

        binding.btnSubmitPendaftaran.setOnClickListener {
            val namaTim = binding.etNamaTim.text.toString().trim()
            val peserta = binding.etNamaPeserta.text.toString().trim()
            val wa = binding.etNoWa.text.toString().trim()

            if (namaTim.isEmpty() || peserta.isEmpty() || wa.isEmpty()) {
                Toast.makeText(requireContext(), "Semua data wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnSubmitPendaftaran.isEnabled = false
            binding.btnSubmitPendaftaran.text = "Membuat tagihan..."

            val tim = TimItem(
                nama_tim = namaTim,
                namaPeserta = peserta,
                no_wa = wa,
                turnamen = turnamen
            )

            // 1. Simpan tim ke Supabase
            SupabaseClient.api.createTim(tim).enqueue(object : Callback<List<TimItem>> {
                override fun onResponse(call: Call<List<TimItem>>, response: Response<List<TimItem>>) {
                    if (response.isSuccessful) {
                        buatTagihanOtomatis(turnamen, namaTim, biaya)
                    } else {
                        resetTombol("Gagal simpan tim: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<List<TimItem>>, t: Throwable) {
                    resetTombol("Error: ${t.message}")
                }
            })
        }
    }

    // 2. Otomatis buat tagihan di tabel pembayaran Supabase -> lanjut ke BayarQrisActivity
    private fun buatTagihanOtomatis(turnamen: String, namaTim: String, biaya: Int) {
        val tgl = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date())
        val invoice = PembayaranItem(
            judul = "Daftar: $turnamen ($namaTim)",
            nominal = biaya,
            status = "Menunggu",
            tanggal = tgl
        )

        SupabaseClient.api.createPembayaran(invoice).enqueue(object : Callback<List<PembayaranItem>> {
            override fun onResponse(call: Call<List<PembayaranItem>>, response: Response<List<PembayaranItem>>) {
                val created = response.body()?.firstOrNull()
                if (!isAdded) return
                Toast.makeText(requireContext(), "Tagihan otomatis dibuat! Silakan bayar QRIS.", Toast.LENGTH_SHORT).show()
                parentFragmentManager.setFragmentResult("refresh_tim", Bundle())

                val intent = Intent(requireContext(), BayarQrisActivity::class.java).apply {
                    putExtra("ID_PEMBAYARAN", created?.id ?: -1L)
                    putExtra("JUDUL", created?.judul ?: invoice.judul)
                    putExtra("NOMINAL", created?.nominal ?: biaya)
                    putExtra("STATUS", created?.status ?: "Menunggu")
                }
                startActivity(intent)
                dismiss()
            }

            override fun onFailure(call: Call<List<PembayaranItem>>, t: Throwable) {
                resetTombol("Tim tersimpan, gagal buat tagihan: ${t.message}")
            }
        })
    }

    private fun resetTombol(msg: String) {
        if (!isAdded || _binding == null) return
        binding.btnSubmitPendaftaran.isEnabled = true
        binding.btnSubmitPendaftaran.text = "Daftar & Buat Tagihan Otomatis"
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}