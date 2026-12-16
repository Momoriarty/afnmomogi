package com.example.afn_momogi

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.afn_momogi.databinding.ActivityBayarQrisBinding
import com.example.afn_momogi.network.PembayaranItem
import com.example.afn_momogi.network.SupabaseClient
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.NumberFormat
import java.util.Locale

class BayarQrisActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBayarQrisBinding
    private var idPembayaran: Long = -1L
    private var isLunas = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBayarQrisBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        idPembayaran = intent.getLongExtra("ID_PEMBAYARAN", -1L)
        val judul = intent.getStringExtra("JUDUL") ?: "Pendaftaran Turnamen GMS"
        val nominal = intent.getIntExtra("NOMINAL", 150000)
        isLunas = intent.getStringExtra("STATUS") == "Lunas"

        val fmt = NumberFormat.getIntegerInstance(Locale("id", "ID")).format(nominal)
        binding.tvRefInv.text = "Ringkasan Tagihan • #INV-${if (idPembayaran > 0) idPembayaran else 1}"
        binding.tvQrisJudul.text = judul
        binding.tvQrisNominal.text = "Rp $fmt"

        val qrContent = "GMS-PAY-${if (idPembayaran > 0) idPembayaran else 887}|$judul|RP$nominal"
        binding.tvQrRef.text = "Ref: GMS-PAY-${if (idPembayaran > 0) idPembayaran else 887}"
        binding.ivQrCode.setImageBitmap(generateQrBitmap(qrContent, 520))

        updateStatusUI()

        binding.btnBayarLunas.setOnClickListener {
            if (isLunas) {
                finish()
                return@setOnClickListener
            }

            if (idPembayaran <= 0) {
                isLunas = true
                updateStatusUI()
                Toast.makeText(this, "Pembayaran Lunas! Tim terdaftar otomatis.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            binding.btnBayarLunas.isEnabled = false
            binding.btnBayarLunas.text = "Memproses..."
            SupabaseClient.api.updatePembayaran("eq.$idPembayaran", mapOf("status" to "Lunas"))
                .enqueue(object : Callback<List<PembayaranItem>> {
                    override fun onResponse(call: Call<List<PembayaranItem>>, response: Response<List<PembayaranItem>>) {
                        binding.btnBayarLunas.isEnabled = true
                        if (response.isSuccessful) {
                            isLunas = true
                            updateStatusUI()
                            Toast.makeText(this@BayarQrisActivity, "Lunas! Tim langsung terdaftar otomatis.", Toast.LENGTH_LONG).show()
                        } else {
                            binding.btnBayarLunas.text = "Simulasi Bayar QRIS Lunas"
                            Toast.makeText(this@BayarQrisActivity, "Gagal update: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<List<PembayaranItem>>, t: Throwable) {
                        binding.btnBayarLunas.isEnabled = true
                        binding.btnBayarLunas.text = "Simulasi Bayar QRIS Lunas"
                        Toast.makeText(this@BayarQrisActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
        }
    }

    private fun updateStatusUI() {
        if (isLunas) {
            supportActionBar?.title = "Bukti Lunas & Terdaftar"
            binding.layoutBannerLunas.visibility = View.VISIBLE
            binding.tvQrLabel.text = "QR Bukti Pembayaran Sah"
            binding.tvQrBadge.text = "LUNAS"
            binding.tvQrBadge.setBackgroundResource(R.drawable.green_chip_bg)
            binding.tvQrBadge.setTextColor(0xFF16865A.toInt())
            binding.btnBayarLunas.text = "Selesai & Kembali"
            binding.btnBayarLunas.setBackgroundColor(0xFFC62828.toInt())
        } else {
            supportActionBar?.title = "Bayar QRIS Otomatis"
            binding.layoutBannerLunas.visibility = View.GONE
            binding.tvQrLabel.text = "Pindai QRIS Pembayaran"
            binding.tvQrBadge.text = "MENUNGGU"
            binding.btnBayarLunas.text = "Simulasi Bayar QRIS Lunas"
        }
    }

    private fun generateQrBitmap(content: String, size: Int): Bitmap {
        val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size)
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        for (x in 0 until size) {
            for (y in 0 until size) {
                bmp.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
            }
        }
        return bmp
    }
}