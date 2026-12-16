package com.example.afn_momogi

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.afn_momogi.databinding.FragmentAdminSkorCatatanBinding
import com.example.afn_momogi.databinding.ItemWasitNoteBinding

class AdminSkorCatatanFragment : Fragment() {

    private var _binding: FragmentAdminSkorCatatanBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: WasitDbHelper
    private var scoreA = 3
    private var scoreB = 2

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminSkorCatatanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = WasitDbHelper(requireContext())
        val sp = requireContext().getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE)
        scoreA = sp.getInt("score_a", 3)
        scoreB = sp.getInt("score_b", 2)
        renderSkor()

        binding.btnMinA.setOnClickListener { if (scoreA > 0) scoreA--; renderSkor() }
        binding.btnPlusA.setOnClickListener { scoreA++; renderSkor() }
        binding.btnMinB.setOnClickListener { if (scoreB > 0) scoreB--; renderSkor() }
        binding.btnPlusB.setOnClickListener { scoreB++; renderSkor() }

        binding.btnUpdateSkor.setOnClickListener {
            sp.edit().putInt("score_a", scoreA).putInt("score_b", scoreB).apply()
            Toast.makeText(requireContext(), "Skor $scoreA - $scoreB disimpan!", Toast.LENGTH_SHORT).show()
        }

        binding.btnTambahNote.setOnClickListener { dialogTambahNote() }

        binding.rvWasitNotes.layoutManager = LinearLayoutManager(requireContext())
        muatNotes()
    }

    private fun renderSkor() {
        binding.tvScoreA.text = scoreA.toString()
        binding.tvScoreB.text = scoreB.toString()
    }

    private fun muatNotes() {
        val list = dbHelper.getAllNotes()
        binding.rvWasitNotes.adapter = NoteAdapter(list)
    }

    private fun dialogTambahNote() {
        val box = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 0)
        }
        val etJudul = EditText(requireContext()).apply { hint = "Judul Catatan (misal: Gol Penalti #10)" }
        val etDesc = EditText(requireContext()).apply { hint = "Keterangan & menit kejadian" }
        box.addView(etJudul); box.addView(etDesc)

        AlertDialog.Builder(requireContext())
            .setTitle("Tambah Catatan Wasit")
            .setView(box)
            .setPositiveButton("Simpan") { _, _ ->
                val t = etJudul.text.toString().trim().ifEmpty { "Catatan Pertandingan" }
                val d = etDesc.text.toString().trim().ifEmpty { "Menit 35 • Kejadian lapangan" }
                dbHelper.insertNote(t, d)
                muatNotes()
                Toast.makeText(requireContext(), "Catatan disimpan ke SQLite!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    inner class NoteAdapter(private val items: List<WasitNote>) :
        RecyclerView.Adapter<NoteAdapter.VH>() {

        inner class VH(val b: ItemWasitNoteBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemWasitNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val nt = items[position]
            holder.b.tvNoteTitle.text = nt.title
            holder.b.tvNoteDesc.text = nt.desc
            holder.b.btnDeleteNote.setOnClickListener {
                dbHelper.deleteNote(nt.id)
                muatNotes()
                Toast.makeText(requireContext(), "Catatan dihapus!", Toast.LENGTH_SHORT).show()
            }
        }

        override fun getItemCount(): Int = items.size
    }
}