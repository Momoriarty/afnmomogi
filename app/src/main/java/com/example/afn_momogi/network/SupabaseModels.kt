package com.example.afn_momogi.network

import com.google.gson.annotations.SerializedName

data class UserRequest(
    val id: Long? = null,
    val nama: String,
    val email: String,
    val tanggal_lahir: String,
    val jenis_kelamin: String,
    val username: String,
    val password: String,
    val role: String? = null
)

data class TimItem(
    val id: Long? = null,
    val nama_tim: String,
    @SerializedName("nama_kapten")
    val namaPeserta: String,
    val no_wa: String,
    val turnamen: String? = "Melayu Champions League"
)

data class PembayaranItem(
    val id: Long? = null,
    val judul: String,
    val nominal: Int,
    val status: String = "Menunggu",
    val tanggal: String = "16 Des 2026"
)