package com.example.afn_momogi

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.afn_momogi.databinding.FragmentAdminDashboardBinding
import com.example.afn_momogi.network.PembayaranItem
import com.example.afn_momogi.network.SupabaseClient
import com.example.afn_momogi.network.TimItem
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.NumberFormat
import java.util.Locale

class AdminDashboardFragment : Fragment() {

    private var _binding: FragmentAdminDashboardBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnAdminLogout.setOnClickListener {
            requireContext().getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE)
                .edit().clear().apply()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        val act = activity as? AdminActivity
        binding.cardAksiKelola.setOnClickListener { act?.pindahTab(R.id.nav_admin_kelola) }
        binding.cardAksiQris.setOnClickListener { act?.pindahTab(R.id.nav_admin_qris) }
        binding.cardAksiLaporan.setOnClickListener { act?.pindahTab(R.id.nav_admin_laporan) }

        muatKpi()
    }

    private fun muatKpi() {
        val sp = requireContext().getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE)
        val extraEvents = sp.getStringSet("admin_events_extra", emptySet())?.size ?: 0
        binding.tvKpiEvent.text = "${4 + extraEvents} Event"

        SupabaseClient.api.getTim().enqueue(object : Callback<List<TimItem>> {
            override fun onResponse(call: Call<List<TimItem>>, response: Response<List<TimItem>>) {
                if (_binding != null && response.isSuccessful) {
                    val jml = response.body()?.size ?: 0
                    binding.tvKpiTim.text = "$jml Tim"
                }
            }
            override fun onFailure(call: Call<List<TimItem>>, t: Throwable) {}
        })

        SupabaseClient.api.getPembayaran().enqueue(object : Callback<List<PembayaranItem>> {
            override fun onResponse(call: Call<List<PembayaranItem>>, response: Response<List<PembayaranItem>>) {
                if (_binding != null && response.isSuccessful) {
                    val totalLunas = (response.body() ?: emptyList())
                        .filter { it.status == "Lunas" }
                        .sumOf { it.nominal }
                    val fmt = NumberFormat.getIntegerInstance(Locale("id", "ID")).format(totalLunas)
                    binding.tvKpiKas.text = "Rp $fmt"
                }
            }
            override fun onFailure(call: Call<List<PembayaranItem>>, t: Throwable) {}
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}