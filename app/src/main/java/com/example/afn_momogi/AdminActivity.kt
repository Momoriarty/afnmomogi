package com.example.afn_momogi

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.afn_momogi.databinding.ActivityAdminBinding

class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            gantiFragment(AdminDashboardFragment())
        }

        binding.bottomNavAdmin.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_admin_dashboard -> { gantiFragment(AdminDashboardFragment()); true }
                R.id.nav_admin_kelola -> { gantiFragment(AdminKelolaFragment()); true }
                R.id.nav_admin_qris -> { gantiFragment(AdminQrisKasFragment()); true }
                R.id.nav_admin_laporan -> { gantiFragment(AdminSkorCatatanFragment()); true }
                else -> false
            }
        }
    }

    fun pindahTab(menuId: Int) {
        binding.bottomNavAdmin.selectedItemId = menuId
    }

    private fun gantiFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.adminFragmentContainer.id, fragment)
            .commit()
    }
}