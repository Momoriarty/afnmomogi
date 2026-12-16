package com.example.afn_momogi

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.afn_momogi.databinding.ActivityOnboardingBinding

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    private val onboardingList = listOf(
        OnboardingItem(
            "Garuda Melayu Futsal",
            "Platform manajemen liga dan turnamen futsal modern di Riau. Cepat, transparan, dan terpercaya.",
            R.drawable.ic_home
        ),
        OnboardingItem(
            "Live Score & Klasemen",
            "Pantau skor pertandingan, jadwal liga, dan peringkat klasemen tim secara real-time.",
            R.drawable.ic_jadwal
        ),
        OnboardingItem(
            "Daftar & Bayar Otomatis",
            "Daftarkan tim futsalmu, tagihan otomatis terbuat, dan langsung terdaftar setelah pembayaran QRIS lunas.",
            R.drawable.ic_pembayaran
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val isLoggedIn = getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE)
            .getBoolean("isLoggedIn", false)

        val adapter = OnboardingAdapter(onboardingList)
        binding.vpOnboarding.adapter = adapter
        binding.dotsIndicator.attachTo(binding.vpOnboarding)

        binding.vpOnboarding.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                binding.tvSlideCounter.text = "Slide ${position + 1} / ${onboardingList.size}"
                val isLast = position == onboardingList.size - 1
                binding.btnSkip.visibility = if (isLast) View.INVISIBLE else View.VISIBLE
                binding.btnNext.text = when {
                    isLast && isLoggedIn -> "Kembali ke Profil"
                    isLast -> "Mulai Sekarang"
                    else -> "Lanjut"
                }
            }
        })

        binding.btnNext.setOnClickListener {
            if (binding.vpOnboarding.currentItem + 1 < onboardingList.size) {
                binding.vpOnboarding.currentItem += 1
            } else {
                selesaiOnboarding(isLoggedIn)
            }
        }

        binding.btnSkip.setOnClickListener {
            selesaiOnboarding(isLoggedIn)
        }
    }

    private fun selesaiOnboarding(isLoggedIn: Boolean) {
        getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("hasSeenOnboarding", true)
            .apply()

        if (isLoggedIn) {
            finish()
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}