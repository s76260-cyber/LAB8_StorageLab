package com.example.storagelab.notes

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab.AppSettingsActivity
import com.example.storagelab.Keys
import com.example.storagelab.R
import com.example.storagelab.dataStore
import com.example.storagelab.databinding.ActivityCampusNotesBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class CampusNotesActivity : AppCompatActivity() {
    private lateinit var b: ActivityCampusNotesBinding
    private val dao by lazy { NotesDb.get(this).notes() }
    private val searchTerm = MutableStateFlow("")
    private var notes: List<Note> = emptyList()
    private var editing: Note? = null
    private var pendingAttachment: String? = null

    // M3: Photo Picker -> private copy (on IO)
    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch {
            val path = withContext(Dispatchers.IO) { copyToPrivate(uri) }
            pendingAttachment = path
            showPreview(path)
        }
    }

    // M3: export via SAF
    private val exportDoc = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri ->
        val note = editing
        if (uri == null || note == null) return@registerForActivityResult
        lifecycleScope.launch(Dispatchers.IO) {
            contentResolver.openOutputStream(uri)?.use {
                it.write("${note.title}\n\n${note.body}\n".toByteArray())
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityCampusNotesBinding.inflate(layoutInflater)
        setContentView(b.root)

        // M2: DataStore display name (dark mode is restored in MainActivity)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dataStore.data.collect { p ->
                    val name = p[Keys.NAME].orEmpty().ifBlank { getString(R.string.default_student_name) }
                    b.tvGreeting.text = getString(R.string.greeting_format, name)
                }
            }
        }
        b.btnSettings.setOnClickListener { startActivity(Intent(this, AppSettingsActivity::class.java)) }

        // M1: live list + search
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                searchTerm.flatMapLatest { dao.searchByTitle(it) }.collect { list ->
                    notes = list
                    val rows = if (list.isEmpty()) {
                        listOf(getString(R.string.no_notes))
                    } else {
                        list.map { note -> note.title + if (note.attachmentPath != null) " [img]" else "" }
                    }
                    b.lvNotes.adapter = ArrayAdapter(
                        this@CampusNotesActivity,
                        android.R.layout.simple_list_item_1,
                        rows,
                    )
                }
            }
        }
        b.etSearch.doAfterTextChanged { searchTerm.value = it?.toString().orEmpty() }
        b.lvNotes.setOnItemClickListener { _, _, pos, _ -> notes.getOrNull(pos)?.let { loadIntoForm(it) } }

        b.btnPickImage.setOnClickListener {
            pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        b.btnSave.setOnClickListener { saveNote() }
        b.btnNew.setOnClickListener { clearForm() }
        b.btnDelete.setOnClickListener { confirmDelete() }
        b.btnExport.setOnClickListener {
            val note = editing
            if (note == null) {
                b.tvStatus.text = getString(R.string.open_note_first)
            } else {
                exportDoc.launch("${note.title}.txt")
            }
        }
    }

    private fun saveNote() {
        val title = b.etTitle.text.toString().trim()
        if (title.isBlank()) {
            b.tvStatus.text = getString(R.string.title_cannot_be_blank)
            return
        }
        val body = b.etBody.text.toString().trim()
        val current = editing
        val attachment = pendingAttachment
        lifecycleScope.launch {
            if (current == null) {
                val n = Note(
                    title = title,
                    body = body,
                    createdAt = System.currentTimeMillis(),
                    attachmentPath = attachment,
                )
                editing = n.copy(id = dao.insert(n))
                b.tvStatus.text = getString(R.string.note_added)
            } else {
                val updated = current.copy(title = title, body = body, attachmentPath = attachment)
                dao.update(updated)
                val old = current.attachmentPath
                if (old != null && old != attachment) {
                    withContext(Dispatchers.IO) { File(old).delete() }
                }
                editing = updated
                b.tvStatus.text = getString(R.string.note_updated)
            }
        }
    }

    private fun confirmDelete() {
        val note = editing ?: run {
            b.tvStatus.text = getString(R.string.open_note_first)
            return
        }
        AlertDialog.Builder(this)
            .setMessage(getString(R.string.delete_confirm_format, note.title))
            .setPositiveButton(R.string.delete) { _, _ ->
                lifecycleScope.launch {
                    dao.delete(note)
                    withContext(Dispatchers.IO) { note.attachmentPath?.let { File(it).delete() } }
                    clearForm()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun loadIntoForm(note: Note) {
        editing = note
        pendingAttachment = note.attachmentPath
        b.etTitle.setText(note.title)
        b.etBody.setText(note.body)
        val p = note.attachmentPath
        if (p != null) {
            lifecycleScope.launch { showPreview(p) }
        } else {
            b.ivAttachment.setImageDrawable(null)
        }
    }

    private fun clearForm() {
        editing = null
        pendingAttachment = null
        b.etTitle.setText("")
        b.etBody.setText("")
        b.ivAttachment.setImageDrawable(null)
    }

    // Starter from the manual
    private fun copyToPrivate(uri: Uri): String {
        val dir = File(filesDir, "attachments").apply { mkdirs() }
        val out = File(dir, "img_${System.currentTimeMillis()}.jpg")
        contentResolver.openInputStream(uri)?.use { input ->
            out.outputStream().use { output -> input.copyTo(output) }
        }
        return out.absolutePath
    }

    // Temporary preview goes in cacheDir
    private suspend fun showPreview(path: String) {
        val bmp = withContext(Dispatchers.IO) {
            val small = BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = 4 })
            small?.also { bm ->
                File(cacheDir, "preview.jpg").outputStream().use { bm.compress(Bitmap.CompressFormat.JPEG, 80, it) }
            }
        }
        bmp?.let { b.ivAttachment.setImageBitmap(it) }
    }
}
