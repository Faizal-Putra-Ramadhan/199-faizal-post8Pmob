package com.faizalputraramadhan.post_pmob8_199_faizal

import android.app.DatePickerDialog
import android.content.Context
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.faizalputraramadhan.post_pmob8_199_faizal.databinding.AddTaskDialogBinding
import com.faizalputraramadhan.post_pmob8_199_faizal.databinding.ItemTaskBinding
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class BookAdapter(
    private val context: Context,
    private val listTask: ArrayList<TaskModel>,
    private val onUpdate: () -> Unit
) : RecyclerView.Adapter<BookAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemTaskBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val task = listTask[position]

        holder.binding.checkboxDone.setOnCheckedChangeListener(null)

        holder.binding.tvTitle.text = task.title
        holder.binding.tvDescription.text = task.description
        holder.binding.tvDeadline.text = task.deadline
        holder.binding.checkboxDone.isChecked = task.done

        applyTaskUI(holder, task.done)

        holder.binding.checkboxDone.setOnCheckedChangeListener { _, isChecked ->

            FirebaseDatabase.getInstance().getReference("tasks")
                .child(task.id)
                .child("done")
                .setValue(isChecked)

            onUpdate()
        }

        holder.binding.btnEdit.setOnClickListener { showEditDialog(task) }

        holder.binding.btnDelete.setOnClickListener {
            FirebaseDatabase.getInstance().getReference("tasks")
                .child(task.id)
                .removeValue()
                .addOnSuccessListener {
                    Toast.makeText(context, "Task dihapus", Toast.LENGTH_SHORT).show()
                    onUpdate()
                }
        }
    }

    override fun getItemCount(): Int = listTask.size


    private fun applyTaskUI(holder: ViewHolder, done: Boolean) {
        if (done) {
            holder.binding.tvTitle.paintFlags =
                holder.binding.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

            holder.binding.tvDescription.paintFlags =
                holder.binding.tvDescription.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

            holder.binding.tvDeadline.paintFlags =
                holder.binding.tvDeadline.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

            holder.binding.root.alpha = 0.5f

        } else {
            holder.binding.tvTitle.paintFlags = 0
            holder.binding.tvDescription.paintFlags = 0
            holder.binding.tvDeadline.paintFlags = 0
            holder.binding.root.alpha = 1f
        }
    }

    private fun showEditDialog(task: TaskModel) {

        val binding = AddTaskDialogBinding.inflate(LayoutInflater.from(context))

        binding.tvDialogTitle.text = "Edit Tugas"
        binding.etTaskTitle.setText(task.title)
        binding.etDescription.setText(task.description)
        binding.etDeadline.setText(task.deadline)


        binding.etDeadline.setOnClickListener {
            val c = Calendar.getInstance()

            DatePickerDialog(
                context,
                { _, y, m, d ->
                    val cal = Calendar.getInstance()
                    cal.set(y, m, d)
                    val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    binding.etDeadline.setText(format.format(cal.time))
                },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        val dialog = AlertDialog.Builder(context)
            .setView(binding.root)
            .create()

        binding.btnSave.setOnClickListener {

            val newTitle = binding.etTaskTitle.text.toString()
            val newDeadline = binding.etDeadline.text.toString()
            val newDesc = binding.etDescription.text.toString()

            val updated = TaskModel(task.id, newTitle, newDeadline, newDesc, task.done)

            FirebaseDatabase.getInstance().getReference("tasks")
                .child(task.id)
                .setValue(updated)
                .addOnSuccessListener {
                    Toast.makeText(context, "Task diperbarui", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                    onUpdate()
                }
        }

        binding.btnCancel.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }
}
