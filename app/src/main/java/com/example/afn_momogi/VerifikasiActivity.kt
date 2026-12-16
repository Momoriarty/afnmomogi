package com.example.afn_momogi

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.afn_momogi.databinding.ActivityVerifikasiBinding
import com.example.afn_momogi.network.SupabaseClient
import com.example.afn_momogi.network.UserRequest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class VerifikasiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVerifikasiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityVerifikasiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val sharedPref = getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE)
        val nama = sharedPref.getString("nama", "") ?: ""
        val email = sharedPref.getString("email", "") ?: ""
        val tanggalLahir = sharedPref.getString("tanggalLahir", "") ?: ""
        val jenisKelamin = sharedPref.getString("jenisKelamin", "") ?: ""
        val username = sharedPref.getString("username", "") ?: ""
        val password = sharedPref.getString("password", "") ?: ""
        val confirmPassword = sharedPref.getString("confirmPassword", "") ?: ""

        binding.tvNama.text = "Nama Lengkap: $nama"
        binding.tvEmail.text = "Email: $email"
        binding.tvTanggalLahir.text = "Tanggal Lahir: $tanggalLahir"
        binding.tvJenisKelamin.text = "Jenis Kelamin: $jenisKelamin"
        binding.tvUsername.text = "Username: $username"
        binding.tvPassword.text = "Password: ${"*".repeat(password.length.coerceAtLeast(6))}"
        binding.tvConfirmPassword.text = "Konfirmasi: Cocok"
        binding.tvRole.text = "Role Akun: Peserta (Otomatis)"

        binding.btnKembali.setOnClickListener { finish() }

        binding.btnSubmit.setOnClickListener {
            if (nama.isEmpty() || email.isEmpty() || tanggalLahir.isEmpty() ||
                jenisKelamin.isEmpty() || username.isEmpty() || password.isEmpty()
            ) {
                Toast.makeText(this, "Data tidak boleh ada yang kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnSubmit.isEnabled = false
            binding.btnSubmit.text = "Menyimpan..."

            val user = UserRequest(
                nama = nama,
                email = email,
                tanggal_lahir = tanggalLahir,
                jenis_kelamin = jenisKelamin,
                username = username,
                password = password
            )

            SupabaseClient.api.registerUser(user).enqueue(object : Callback<List<UserRequest>> {
                override fun onResponse(call: Call<List<UserRequest>>, response: Response<List<UserRequest>>) {
                    binding.btnSubmit.isEnabled = true
                    binding.btnSubmit.text = "Submit ke Supabase"

                    if (response.isSuccessful) {
                        sharedPref.edit()
                            .putBoolean("isLoggedIn", true)
                            .putBoolean("hasSeenOnboarding", true)
                            .putString("role", "Peserta")
                            .apply()
                        Toast.makeText(this@VerifikasiActivity, "Registrasi Peserta berhasil ke Supabase!", Toast.LENGTH_LONG).show()
                        startActivity(Intent(this@VerifikasiActivity, MainActivity::class.java))
                        finishAffinity()
                    } else {
                        Toast.makeText(this@VerifikasiActivity, "Gagal Supabase: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<List<UserRequest>>, t: Throwable) {
                    binding.btnSubmit.isEnabled = true
                    binding.btnSubmit.text = "Submit ke Supabase"
                    Toast.makeText(this@VerifikasiActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }
}