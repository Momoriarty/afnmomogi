package com.example.afn_momogi

import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.afn_momogi.databinding.ActivityForgotPasswordBinding
import com.example.afn_momogi.network.SupabaseClient
import com.example.afn_momogi.network.UserRequest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding
    private var timer: CountDownTimer? = null
    private var canResend = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        setupOtpAutoMove(binding.etOtp1, binding.etOtp2)
        setupOtpAutoMove(binding.etOtp2, binding.etOtp3)
        setupOtpAutoMove(binding.etOtp3, binding.etOtp4)
        startCountdown()

        binding.tvResendOtp.setOnClickListener {
            if (!canResend) return@setOnClickListener
            Toast.makeText(this, "Kode OTP baru (4829) dikirim ke WhatsApp!", Toast.LENGTH_SHORT).show()
            startCountdown()
        }

        binding.btnVerifyReset.setOnClickListener {
            val email = binding.etEmailReset.text.toString().trim()
            val otp = "${binding.etOtp1.text}${binding.etOtp2.text}${binding.etOtp3.text}${binding.etOtp4.text}"
            val newPass = binding.etNewPassword.text.toString().trim()

            if (email.isEmpty() || otp.length < 4 || newPass.isEmpty()) {
                Toast.makeText(this, "Lengkapi email, 4 digit OTP, dan password baru!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (otp != "4829") {
                Toast.makeText(this, "Kode OTP salah! Masukkan kode simulasi: 4829", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnVerifyReset.isEnabled = false
            SupabaseClient.api.updateUserByEmail("eq.$email", mapOf("password" to newPass))
                .enqueue(object : Callback<List<UserRequest>> {
                    override fun onResponse(call: Call<List<UserRequest>>, response: Response<List<UserRequest>>) {
                        binding.btnVerifyReset.isEnabled = true
                        val updatedRows = response.body()
                        val localEmail = getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE).getString("email", "")
                        if (response.isSuccessful && !updatedRows.isNullOrEmpty()) {
                            simpanDanKembali(email, newPass)
                        } else if (localEmail.equals(email, ignoreCase = true)) {
                            simpanDanKembali(email, newPass)
                        } else {
                            Toast.makeText(this@ForgotPasswordActivity, "Email belum terdaftar! Silakan daftar akun dulu.", Toast.LENGTH_LONG).show()
                        }
                    }

                    override fun onFailure(call: Call<List<UserRequest>>, t: Throwable) {
                        binding.btnVerifyReset.isEnabled = true
                        val localEmail = getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE).getString("email", "")
                        if (localEmail.equals(email, ignoreCase = true)) {
                            simpanDanKembali(email, newPass)
                        } else {
                            Toast.makeText(this@ForgotPasswordActivity, "Gagal cek akun: ${t.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                })
        }
    }

    private fun simpanDanKembali(email: String, newPass: String) {
        val sharedPref = getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE)
        if (sharedPref.getString("email", "") == email) {
            sharedPref.edit().putString("password", newPass).apply()
        }
        Toast.makeText(this, "OTP terverifikasi! Silakan login dengan password baru.", Toast.LENGTH_LONG).show()
        finish()
    }

    private fun setupOtpAutoMove(current: EditText, next: EditText) {
        current.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s?.length == 1) next.requestFocus()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun startCountdown() {
        canResend = false
        timer?.cancel()
        timer = object : CountDownTimer(45000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val sec = millisUntilFinished / 1000
                binding.tvResendOtp.text = String.format("Kirim ulang kode dalam 00:%02d", sec)
            }

            override fun onFinish() {
                canResend = true
                binding.tvResendOtp.text = "Kirim Ulang Kode OTP"
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }
}