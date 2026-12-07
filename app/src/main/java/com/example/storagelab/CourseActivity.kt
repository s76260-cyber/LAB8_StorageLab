package com.example.storagelab

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab.databinding.ActivityCourseBinding
import com.example.storagelab.room.AppDb
import com.example.storagelab.room.Course
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class CourseActivity : AppCompatActivity() {
    private lateinit var b: ActivityCourseBinding
    private val dao by lazy { AppDb.get(this).courses() }
    private val creditFilter = MutableStateFlow<Int?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityCourseBinding.inflate(layoutInflater)
        setContentView(b.root)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                creditFilter
                    .flatMapLatest { if (it == null) dao.all() else dao.byCredit(it) }
                    .collect { list ->
                        b.tvList.text = if (list.isEmpty()) "(no courses)"
                        else list.joinToString("\n") { "${it.code} | ${it.title} | ${it.credit} cr" }
                    }
            }
        }
        b.etFilterCredit.doAfterTextChanged { creditFilter.value = it?.toString()?.toIntOrNull() }

        b.btnAdd.setOnClickListener {
            val code = b.etCode.text.toString().trim().uppercase()
            val title = b.etTitle.text.toString().trim()
            val credit = b.etCredit.text.toString().toIntOrNull()
            if (code.isBlank() || title.isBlank() || credit == null) return@setOnClickListener
            lifecycleScope.launch { dao.add(Course(code, title, credit)) }
        }
        b.btnDelete.setOnClickListener {
            val code = b.etCode.text.toString().trim().uppercase()
            if (code.isBlank()) return@setOnClickListener
            lifecycleScope.launch { dao.delete(Course(code, "", 0)) }
        }
    }
}