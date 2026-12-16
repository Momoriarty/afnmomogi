package com.example.afn_momogi

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.afn_momogi.databinding.ActivityNotifikasiBinding
import com.example.afn_momogi.databinding.ItemNotifikasiBinding
import com.google.android.material.tabs.TabLayout

class NotifikasiActivity : AppCompatActivity() {

    data class NotifItem(
        val id: Int,
        val title: String,
        val desc: String,
        val time: String,
        var unread: Boolean
    )

    private lateinit var binding: ActivityNotifikasiBinding
    private var showUnreadOnly = false

    private val notifs = mutableListOf(
        NotifItem(1, "Pembayaran Lunas & Tim Terdaftar", "Tagihan #INV-002 senilai Rp150.000 lunas, tim otomatis terdaftar.", "10 mnt lalu", true),
        NotifItem(2, "Jadwal Laga Mendatang", "Garuda Muda FC vs Vamos Riau besok pukul 19.30 WIB.", "1 jam lalu", true),
        NotifItem(3, "Pendaftaran Berhasil", "Slot Melayu Champions League aktif setelah pelunasan QRIS.", "Kemarin", false),
        NotifItem(4, "Technical Meeting Panitia", "Wajib dihadiri perwakilan peserta di Aula PCR.", "2 hari lalu", false)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotifikasiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.rvNotifikasi.layoutManager = LinearLayoutManager(this)
        refreshList()

        binding.tabNotif.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                showUnreadOnly = tab?.position == 1
                refreshList()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun refreshList() {
        val unreadCount = notifs.count { it.unread }
        binding.tabNotif.getTabAt(0)?.text = "Semua (${notifs.size})"
        binding.tabNotif.getTabAt(1)?.text = "Belum Dibaca ($unreadCount)"

        val list = if (showUnreadOnly) notifs.filter { it.unread } else notifs
        binding.rvNotifikasi.adapter = NotifAdapter(list)
    }

    inner class NotifAdapter(private val items: List<NotifItem>) :
        RecyclerView.Adapter<NotifAdapter.VH>() {

        inner class VH(val b: ItemNotifikasiBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemNotifikasiBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.b.tvNotifTitle.text = item.title
            holder.b.tvNotifDesc.text = item.desc
            holder.b.tvNotifTime.text = item.time

            if (item.unread) {
                holder.b.cardNotif.setCardBackgroundColor(0xFFFFF8F8.toInt())
                holder.b.cardNotif.strokeColor = 0xFFF5C2C2.toInt()
                holder.b.tvNotifTitle.setTextColor(0xFFC62828.toInt())
            } else {
                holder.b.cardNotif.setCardBackgroundColor(0xFFFFFFFF.toInt())
                holder.b.cardNotif.strokeColor = 0xFFE4E6EA.toInt()
                holder.b.tvNotifTitle.setTextColor(0xFF17181B.toInt())
            }

            holder.b.root.setOnClickListener {
                item.unread = false
                Toast.makeText(this@NotifikasiActivity, item.title, Toast.LENGTH_SHORT).show()
                refreshList()
            }
        }

        override fun getItemCount(): Int = items.size
    }
}