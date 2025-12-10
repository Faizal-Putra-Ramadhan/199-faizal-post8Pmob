package com.faizalputraramadhan.post_pmob8_199_faizal

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.faizalputraramadhan.post_pmob8_199_faizal.databinding.AddTaskDialogBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference
) {

    fun show() {

        val binding = AddTaskDialogBinding.inflate(LayoutInflater.from(context))

        binding.tvDialogTitle.text = "Tambah Tugas Baru"

        binding.etDeadline.setOnClickListener {
            val c = Calendar.getInstance()
            val y = c.get(Calendar.YEAR)
            val m = c.get(Calendar.MONTH)
            val d = c.get(Calendar.DAY_OF_MONTH)

            DatePickerDialog(
                context,
                { _, year, month, day ->
                    val cal = Calendar.getInstance()
                    cal.set(year, month, day)
                    val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    binding.etDeadline.setText(format.format(cal.time))
                },
                y, m, d
            ).show()
        }

        val dialog = MaterialAlertDialogBuilder(context)
            .setView(binding.root)
            .setCancelable(false)
            .create()

        binding.btnSave.setOnClickListener {

            val title = binding.etTaskTitle.text.toString().trim()
            val desc = binding.etDescription.text.toString().trim()
            val deadline = binding.etDeadline.text.toString().trim()

            if (title.isEmpty()) {
                binding.etTaskTitle.error = "Judul wajib diisi!"
                return@setOnClickListener
            }

            val id = booksRef.push().key ?: return@setOnClickListener

            val task = TaskModel(id, title, deadline, desc)

            booksRef.child(id).setValue(task)
                .addOnSuccessListener {
                    Toast.makeText(context, "Data berhasil ditambah!", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
        }

        binding.btnCancel.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }
}
