package com.example.storagelab

import android.os.Bundle
import android.os.Environment
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask2Binding
import java.io.File
import java.io.FileNotFoundException
import java.util.Scanner

class Task2Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask2Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask2Binding.inflate(layoutInflater)
        setContentView(b.root)

        // RUN Step 2: write
        b.btnWrite.setOnClickListener {
            val text = b.etInput.text.toString()
            openFileOutput("note.txt", MODE_PRIVATE).use { it.write(text.toByteArray()) }
            show("Written: $text")
        }

        // RUN Step 3: read
        b.btnRead.setOnClickListener {
            try {
                val text = openFileInput("note.txt").bufferedReader().use { it.readText() }
                show("Read: $text")
            } catch (e: FileNotFoundException) {
                show("note.txt does not exist yet")
            }
        }

        // INVESTIGATE Step 5: locations
        b.btnInfo.setOnClickListener {
            val f = File(filesDir, "note.txt")
            show("filesDir = ${filesDir.absolutePath}")
            show("cacheDir = ${cacheDir.absolutePath}")
            show("exists = ${f.exists()}")
            show("length = ${f.length()} bytes")
        }

        // INVESTIGATE Step 6: cache + external
        b.btnCache.setOnClickListener {
            File(cacheDir, "temp.txt").writeText("temporary data")
            show("Written to cacheDir")
        }
        b.btnExternal.setOnClickListener {
            if (Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED) {
                val dir = getExternalFilesDir(null)
                File(dir, "ext.txt").writeText("external app-specific data")
                show("Written to: ${dir?.absolutePath}")
            } else {
                show("External storage is not available")
            }
        }

        // MODIFY A: append
        b.btnAppend.setOnClickListener {
            val text = b.etInput.text.toString()
            openFileOutput("note.txt", MODE_APPEND).use {
                it.write(("${System.currentTimeMillis()}: $text\n").toByteArray())
            }
            show("Appended: $text")
        }

        // MODIFY B: read line by line
        b.btnReadLines.setOnClickListener {
            try {
                openFileInput("note.txt").bufferedReader().use { br ->
                    var n = 1
                    br.forEachLine { show("${n++}. $it") }
                }
            } catch (e: FileNotFoundException) {
                show("note.txt does not exist yet")
            }
        }

        // MODIFY C: res/raw
        b.btnRaw.setOnClickListener {
            Scanner(resources.openRawResource(R.raw.sample)).use { sc ->
                while (sc.hasNextLine()) show(sc.nextLine())
            }
        }

        // MAKE: Mini Note Manager
        b.btnSaveNamed.setOnClickListener {
            val name = b.etFileName.text.toString().trim()
            when {
                name.isBlank() -> show("Please enter a file name")
                name.contains("/") -> show("A file name cannot contain /")
                else -> {
                    openFileOutput(name, MODE_PRIVATE).use {
                        it.write(b.etInput.text.toString().toByteArray())
                    }
                    show("Saved $name")
                }
            }
        }
        b.btnListFiles.setOnClickListener {
            val files: Array<String> = fileList()
            show("--- ${files.size} file(s) ---")
            files.forEach { show(" - $it") }
        }
        b.btnDeleteFile.setOnClickListener {
            val name = b.etFileName.text.toString().trim()
            if (name.isBlank()) {
                show("Please enter a file name")
            } else {
                val ok: Boolean = deleteFile(name)
                show(if (ok) "Deleted $name" else "Could not delete $name")
            }
        }
        b.btnClear.setOnClickListener { b.tvOutput.text = "" }
    }
}