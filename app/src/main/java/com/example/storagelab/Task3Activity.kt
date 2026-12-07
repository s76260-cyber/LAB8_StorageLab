package com.example.storagelab

import android.Manifest
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.storagelab.databinding.ActivityTask3Binding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class Task3Activity : AppCompatActivity() {
    private lateinit var b: ActivityTask3Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    // RUN Step 1: Photo Picker
    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            b.ivPreview.setImageURI(uri)
            show("Picked: $uri")
        } else {
            show("No image picked")
        }
    }

    // RUN Step 2: SAF
    private val createDoc = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        uri?.let {
            contentResolver.openOutputStream(it)?.use { os ->
                os.write("Receipt #001\nTotal: RM25.00\n".toByteArray())
            }
            show("Saved: $it")
        }
    }
    private val openDoc = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val text = contentResolver.openInputStream(it)?.bufferedReader()?.use { r -> r.readText() }
            show(text ?: "Could not be read")
        }
    }

    // INVESTIGATE Step 5: permission
    private val askPerm = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        show("READ_MEDIA_IMAGES granted = $granted")
        listImages()
    }

    // MAKE
    private var lastCopySummary: String? = null

    private val pickForCopy = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) {
            show("No image picked")
        } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            show("Requires Android 10 or higher")
        } else {
            val name = b.etCopyName.text.toString().trim()
                .ifBlank { "copy_${System.currentTimeMillis()}" }
            lifecycleScope.launch {
                val result = withContext(Dispatchers.IO) { copyImageToGallery(uri, name) }
                show(result)
            }
        }
    }
    private val exportSummary = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        val summary = lastCopySummary
        if (uri != null && summary != null) {
            contentResolver.openOutputStream(uri)?.use { it.write(summary.toByteArray()) }
            show("Summary exported: $uri")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask3Binding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnPick.setOnClickListener {
            // MODIFY A: try VideoOnly or ImageAndVideo
            pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        // MODIFY B: change to "application/json" and "data.json"
        b.btnSaveDoc.setOnClickListener { createDoc.launch("receipt.txt") }
        b.btnOpenDoc.setOnClickListener { openDoc.launch(arrayOf("text/plain")) }
        b.btnSaveMedia.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) saveBitmapToPictures()
            else show("Requires Android 10 or higher")
        }
        b.btnQueryMedia.setOnClickListener { listImages() }
        b.btnPermission.setOnClickListener { askPerm.launch(Manifest.permission.READ_MEDIA_IMAGES) }
        b.btnCopyToGallery.setOnClickListener {
            pickForCopy.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        b.btnExportSummary.setOnClickListener {
            if (lastCopySummary == null) show("Copy an image first")
            else exportSummary.launch("copy_summary.txt")
        }
        b.btnClear.setOnClickListener { b.tvOutput.text = "" }
    }

    // RUN Step 3: MediaStore
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveBitmapToPictures() {
        val bmp = Bitmap.createBitmap(400, 400, Bitmap.Config.ARGB_8888)
        Canvas(bmp).drawColor(Color.CYAN)
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "task3_${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            // MODIFY C: try Environment.DIRECTORY_DOWNLOADS
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/StorageLab")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri = try {
            contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        } catch (e: IllegalArgumentException) {
            show("Insert failed: ${e.message}")
            return
        }
        if (uri == null) { show("Failed to create MediaStore entry"); return }
        contentResolver.openOutputStream(uri)?.use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        contentResolver.update(uri, values, null, null)
        show("Saved: $uri")
    }

    // INVESTIGATE Step 4
    private fun listImages() {
        val proj = arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DISPLAY_NAME)
        contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj, null, null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { c ->
            show("Visible images: ${c.count}")
            val nameIdx = c.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            var n = 0
            while (c.moveToNext() && n < 5) { show(" - ${c.getString(nameIdx)}"); n++ }
        }
    }

    // MAKE helper
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun copyImageToGallery(source: Uri, baseName: String): String {
        val mime = contentResolver.getType(source) ?: "image/jpeg"
        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime) ?: "jpg"
        val fileName = "$baseName.$ext"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, mime)
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/StorageLab")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val dest = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return "Failed to create MediaStore entry"
        var bytes = 0L
        contentResolver.openOutputStream(dest)?.use { out ->
            contentResolver.openInputStream(source)?.use { input -> bytes = input.copyTo(out) }
        }
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        contentResolver.update(dest, values, null, null)
        lastCopySummary = "Name: $fileName\nSize: $bytes bytes\n"
        return "Copied $fileName ($bytes bytes)"
    }
}