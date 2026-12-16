package com.example.afn_momogi

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.afn_momogi.databinding.FragmentAdminQrisKasBinding
import com.example.afn_momogi.databinding.ItemPembayaranBinding
import com.example.afn_momogi.network.PembayaranItem
import com.example.afn_momogi.network.SupabaseClient
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.NumberFormat
import java.util.Locale

class AdminQrisKasFragment : Fragment() {

    private var _binding: FragmentAdminQrisKasBinding? = null
    private val binding get() = _binding!!
    private var qrisPhotoUri: Uri? = null

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
            if (res.resultCode == Activity.RESULT_OK) {
                qrisPhotoUri?.let { uri ->
                    binding.ivMerchantQris.setImageURI(uri)
                    binding.tvStatusQrisMerchant.text = "Diperbarui"
                    requireContext().getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE)
                        .edit().putString("admin_qris_uri", uri.toString()).apply()
                    Toast.makeText(requireContext(), "QRIS Panitia diperbarui via Kamera!", Toast.LENGTH_SHORT).show()
                }
            }
        }

    private val permLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) bukaKamera()
            else Toast.makeText(requireContext(), "Izin kamera diperlukan", Toast.LENGTH_SHORT).show()
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminQrisKasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val savedUri = requireContext().getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE)
            .getString("admin_qris_uri", null)
        if (!savedUri.isNullOrEmpty()) {
            binding.ivMerchantQris.setImageURI(Uri.parse(savedUri))
            binding.tvStatusQrisMerchant.text = "Diperbarui"
        } else {
            binding.ivMerchantQris.setImageBitmap(generateQr("GMS-MERCHANT-QRIS-PEKANBARU", 420))
        }

        binding.btnCaptureQris.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                bukaKamera()
            } else {
                permLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        binding.rvKasMasuk.layoutManager = LinearLayoutManager(requireContext())
        muatKasMasuk()
    }

    private fun bukaKamera() {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "QRIS_GMS_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/GmsQris")
        }
        qrisPhotoUri = requireContext().contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, qrisPhotoUri)
        }
        cameraLauncher.launch(intent)
    }

    private fun muatKasMasuk() {
        SupabaseClient.api.getPembayaran().enqueue(object : Callback<List<PembayaranItem>> {
            override fun onResponse(call: Call<List<PembayaranItem>>, response: Response<List<PembayaranItem>>) {
                if (_binding != null && response.isSuccessful) {
                    val paid = (response.body() ?: emptyList()).filter { it.status == "Lunas" }
                    val total = paid.sumOf { it.nominal }
                    val fmt = NumberFormat.getIntegerInstance(Locale("id", "ID")).format(total)
                    binding.tvTotalKasMasuk.text = "Rp $fmt"
                    binding.tvCountKasLunas.text = "${paid.size} Transaksi Lunas • Sinkron Supabase"
                    binding.rvKasMasuk.adapter = KasAdapter(paid)
                }
            }
            override fun onFailure(call: Call<List<PembayaranItem>>, t: Throwable) {}
        })
    }

    private fun generateQr(text: String, size: Int): Bitmap {
        val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size)
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        for (x in 0 until size) {
            for (y in 0 until size) bmp.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
        }
        return bmp
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    inner class KasAdapter(private val items: List<PembayaranItem>) :
        RecyclerView.Adapter<KasAdapter.VH>() {

        inner class VH(val b: ItemPembayaranBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemPembayaranBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val inv = items[position]
            val fmt = NumberFormat.getIntegerInstance(Locale("id", "ID")).format(inv.nominal)
            holder.b.tvInvJudul.text = inv.judul
            holder.b.tvInvTanggal.text = "#INV-${inv.id ?: "-"} • ${inv.tanggal}"
            holder.b.tvInvNominal.text = "+Rp $fmt"
            holder.b.tvInvNominal.setTextColor(0xFF16865A.toInt())
            holder.b.tvInvStatus.text = "Lunas"
            holder.b.tvInvStatus.setBackgroundResource(R.drawable.green_chip_bg)
            holder.b.tvInvStatus.setTextColor(0xFF16865A.toInt())
            holder.b.btnInvAksi.visibility = View.GONE
        }

        override fun getItemCount(): Int = items.size
    }
}