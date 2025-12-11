package com.example.daftar_mahasiswa

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.daftar_mahasiswa.db.AppDatabase
import com.example.daftar_mahasiswa.db.Student
import com.example.daftar_mahasiswa.view.StudentAdapter
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var studentAdapter: StudentAdapter
    private var studentToUpdate: Student? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Inisialisasi Database
        db = AppDatabase.getDatabase(this)

        // 4. Inisialisasi Views
        val btnSave = findViewById<Button>(R.id.btnSave)
        val etNama = findViewById<EditText>(R.id.etNama)
        val etNim = findViewById<EditText>(R.id.etNim)
        val rvStudents = findViewById<RecyclerView>(R.id.rvStudents)

        // 2. Setup RecyclerView & Adapter
        studentAdapter = StudentAdapter(
            arrayListOf(),
            onDeleteClick = { student ->
                // Aksi ketika tombol hapus diklik
                lifecycleScope.launch {
                    db.studentDao().deleteStudent(student)
                    loadData() // Refresh list setelah hapus
                }
            },
            onItemClick = { student ->
                // Aksi ketika item diklik untuk edit
                studentToUpdate = student
                etNama.setText(student.nama)
                etNim.setText(student.nim)
                btnSave.text = "Update"
            }
        )
        rvStudents.layoutManager = LinearLayoutManager(this)
        rvStudents.adapter = studentAdapter

        // 3. Load Data Awal
        loadData()

        btnSave.setOnClickListener {
            val nama = etNama.text.toString()
            val nim = etNim.text.toString()

            if (nama.isNotEmpty() && nim.isNotEmpty()) {
                lifecycleScope.launch {
                    if (studentToUpdate == null) {
                        // Mode Simpan Baru
                        val newStudent = Student(nama = nama, nim = nim)
                        db.studentDao().insertStudent(newStudent)
                    } else {
                        // Mode Update
                        val updatedStudent = studentToUpdate!!.copy(nama = nama, nim = nim)
                        db.studentDao().updateStudent(updatedStudent)
                        studentToUpdate = null
                        btnSave.text = "Simpan"
                    }
                    
                    loadData() // Refresh list
                    etNama.text.clear()
                    etNim.text.clear()
                }
            }
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            val students = db.studentDao().getAllStudents()
            studentAdapter.setData(students) // Pastikan ada fungsi setData di Adapter
        }
    }
}
