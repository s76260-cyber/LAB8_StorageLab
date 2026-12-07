package com.example.storagelab

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab.databinding.ActivityTask10Binding
import com.example.storagelab.room.AppDb
import com.example.storagelab.room.Student
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class Task10Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask10Binding
    private val dao by lazy { AppDb.get(this).students() }
    private val searchTerm = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask10Binding.inflate(layoutInflater)
        setContentView(b.root)

        // List updates by itself (Flow). Empty search = all students.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                searchTerm.flatMapLatest { dao.search(it) }.collect { list ->
                    b.tvOutput.text = list.joinToString("\n") { "${it.id} | ${it.name} | ${it.email}" }
                }
            }
        }
        b.etSearch.doAfterTextChanged { searchTerm.value = it?.toString().orEmpty() }

        b.btnInsert.setOnClickListener {
            lifecycleScope.launch {
                dao.insert(Student(name = b.etName.text.toString(), email = b.etEmail.text.toString()))
            }
        }
        b.btnUpdate.setOnClickListener {
            val id = b.etId.text.toString().toIntOrNull() ?: return@setOnClickListener
            lifecycleScope.launch {
                dao.update(Student(id, b.etName.text.toString(), b.etEmail.text.toString()))
            }
        }
        b.btnDelete.setOnClickListener {
            val id = b.etId.text.toString().toIntOrNull() ?: return@setOnClickListener
            lifecycleScope.launch { dao.delete(Student(id, "", "")) }
        }

        // INVESTIGATE 3
        b.btnCountMain.setOnClickListener {
            try {
                Toast.makeText(this, "${dao.countNow()}", Toast.LENGTH_SHORT).show()
            } catch (e: IllegalStateException) {
                b.tvStatus.text = "IllegalStateException: ${e.message}"
            }
        }
        b.btnCountSafe.setOnClickListener {
            lifecycleScope.launch {
                Toast.makeText(this@Task10Activity, "${dao.countSafe()} students", Toast.LENGTH_SHORT).show()
            }
        }
    }
}