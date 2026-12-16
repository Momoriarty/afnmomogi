package com.example.afn_momogi

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.afn_momogi.databinding.FragmentHomeBinding
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPref = requireContext().getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE)
        val nama = sharedPref.getString("nama", "Arifin")?.takeIf { it.isNotBlank() } ?: "Arifin"
        val role = sharedPref.getString("role", "Peserta") ?: "Peserta"

        binding.tvGreeting.text = "Halo, $nama!"
        binding.tvSubGreeting.text = "Garuda Muda FC • $role"
        binding.btnProfile.text = nama.take(2).uppercase()

        val keProfil = View.OnClickListener {
            (requireActivity() as MainActivity)
                .findViewById<BottomNavigationView>(R.id.bottom_nav_view)
                .selectedItemId = R.id.nav_profile
        }
        binding.btnProfile.setOnClickListener(keProfil)
        binding.layoutHeaderUser.setOnClickListener(keProfil)

        // Halaman 12: Notifikasi
        binding.btnNotifikasi.setOnClickListener {
            startActivity(Intent(requireContext(), NotifikasiActivity::class.java))
        }

        // Halaman 10: WebView Live Score
        binding.btnOpenWeb.setOnClickListener {
            startActivity(Intent(requireContext(), WebActivity::class.java))
        }

        // Halaman 8: Cari Match
        val keCariMatch = View.OnClickListener {
            startActivity(Intent(requireContext(), CariMatchActivity::class.java))
        }
        binding.btnGridTanding.setOnClickListener(keCariMatch)
        binding.tvLihatSemuaMatch.setOnClickListener(keCariMatch)

        // Halaman 13: Tab Jadwal Liga
        binding.btnGridJadwal.setOnClickListener {
            (requireActivity() as MainActivity)
                .findViewById<BottomNavigationView>(R.id.bottom_nav_view)
                .selectedItemId = R.id.nav_jadwal
        }

        // Halaman 11: Klasemen Grup A & B
        val keKlasemen = View.OnClickListener {
            startActivity(Intent(requireContext(), KlasemenActivity::class.java))
        }
        binding.btnGridKlasemen.setOnClickListener(keKlasemen)
        binding.cardKlasemenRingkas.setOnClickListener(keKlasemen)

        // Halaman 9: Pengumuman & Aturan
        binding.btnGridAturan.setOnClickListener {
            startActivity(Intent(requireContext(), PengumumanActivity::class.java))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}