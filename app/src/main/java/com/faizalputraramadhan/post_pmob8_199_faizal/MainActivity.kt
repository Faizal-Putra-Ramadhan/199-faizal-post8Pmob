package com.faizalputraramadhan.post_pmob8_199_faizal

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.faizalputraramadhan.post_pmob8_199_faizal.AddBookDialog
import com.faizalputraramadhan.post_pmob8_199_faizal.BookAdapter
import com.faizalputraramadhan.post_pmob8_199_faizal.TaskModel
import com.faizalputraramadhan.post_pmob8_199_faizal.databinding.ActivityMainBinding
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: BookAdapter
    private val taskList = ArrayList<TaskModel>()

    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbRef = FirebaseDatabase.getInstance().getReference("tasks")

        adapter = BookAdapter(this, taskList) {
            loadData()
        }

        binding.rvBooks.layoutManager = LinearLayoutManager(this)
        binding.rvBooks.adapter = adapter

        loadData()

        binding.fabAddBooks.setOnClickListener {
            AddBookDialog(this, dbRef).show()
        }
    }

    private fun loadData() {
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                taskList.clear()

                for (data in snapshot.children) {
                    val task = data.getValue(TaskModel::class.java)
                    if (task != null) taskList.add(task)
                }

                taskList.sortWith(compareBy<TaskModel> { it.done })

                adapter.notifyDataSetChanged()
                checkEmptyState()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun checkEmptyState() {
        if (taskList.isEmpty()) {
            binding.emptyStateLayout.visibility = View.VISIBLE
            binding.rvBooks.visibility = View.GONE
        } else {
            binding.emptyStateLayout.visibility = View.GONE
            binding.rvBooks.visibility = View.VISIBLE
        }
    }
}