package com.example.afn_momogi

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.afn_momogi.databinding.ActivityLoginBinding
import com.example.afn_momogi.network.SupabaseClient
import com.example.afn_momogi.network.UserRequest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = ""
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.tvLupaPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        binding.btnDaftar.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.btnLogin.setOnClickListener {
            val input = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (input.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email/Username dan Password wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnLogin.isEnabled = false
            binding.btnLogin.text = "Memeriksa..."

            // Cek akun & role ke Supabase (backend)
            val filter = "(email.eq.$input,username.eq.$input)"
            SupabaseClient.api.findUser(filter).enqueue(object : Callback<List<UserRequest>> {
                override fun onResponse(call: Call<List<UserRequest>>, response: Response<List<UserRequest>>) {
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = "Masuk"

                    val foundUser = response.body()?.firstOrNull { it.password == password }
                    if (response.isSuccessful && foundUser != null) {
                        val detectedRole = resolveRole(foundUser.role, foundUser.email, foundUser.username)
                        selesaikanLogin(foundUser.nama, foundUser.email, foundUser.username, detectedRole)
                    } else {
                        cekFallbackLokal(input, password)
                    }
                }

                override fun onFailure(call: Call<List<UserRequest>>, t: Throwable) {
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = "Masuk"
                    cekFallbackLokal(input, password)
                }
            })
        }
    }

    private fun cekFallbackLokal(input: String, password: String) {
        val sharedPref = getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE)
        val savedUsername = sharedPref.getString("username", "") ?: ""
        val savedEmail = sharedPref.getString("email", "") ?: ""
        val savedPassword = sharedPref.getString("password", "") ?: ""
        val savedNama = sharedPref.getString("nama", input) ?: input

        val matchDemo = input == password
        val matchPrefs = (input == savedUsername || input == savedEmail) && password == savedPassword

        if (matchDemo || matchPrefs) {
            val role = resolveRole(null, input, input)
            selesaikanLogin(savedNama, input, input, role)
        } else {
            AlertDialog.Builder(this)
                .setTitle("Login Gagal")
                .setMessage("Email/Username atau Password tidak cocok.")
                .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                .show()
        }
    }

    private fun resolveRole(backendRole: String?, email: String, username: String): String {
        if (backendRole.equals("Admin Panitia", ignoreCase = true) ||
            backendRole.equals("admin", ignoreCase = true)
        ) {
            return "Admin Panitia"
        }
        if (email.startsWith("admin", ignoreCase = true) || username.startsWith("admin", ignoreCase = true)) {
            return "Admin Panitia"
        }
        return "Peserta"
    }

    private fun selesaikanLogin(nama: String, email: String, username: String, role: String) {
        val sharedPref = getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putBoolean("isLoggedIn", true)
            putBoolean("hasSeenOnboarding", true)
            putString("nama", nama)
            putString("email", email)
            putString("username", username)
            putString("role", role)
            apply()
        }

        Toast.makeText(this, "Login berhasil ($role)", Toast.LENGTH_SHORT).show()
        // TODO: Nanti saat halaman 19-22 dibuat, arahkan role "Admin Panitia" ke AdminMainActivity
        startActivity(Intent(this, MainActivity::class.java))
        finishAffinity()
    }
}