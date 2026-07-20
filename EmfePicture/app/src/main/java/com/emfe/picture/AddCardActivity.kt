package com.emfe.picture

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.io.File
import java.util.UUID

class AddCardActivity : AppCompatActivity() {

    private var selectedUri: Uri? = null
    private var selectedFileName: String = ""
    private var cameraPhotoUri: Uri? = null

    private lateinit var ivPreview: ImageView
    private lateinit var tvFileName: TextView
    private lateinit var progressBar: ProgressBar

    private val storage = FirebaseStorage.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // --- Selector de archivo/imagen desde el dispositivo ---
    private val pickFileLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedUri = uri
            selectedFileName = getFileNameFromUri(uri)
            showPreview(uri)
        }
    }

    // --- Resultado de la cámara ---
    private val takePhotoLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success && cameraPhotoUri != null) {
            selectedUri = cameraPhotoUri
            selectedFileName = "foto_${System.currentTimeMillis()}.jpg"
            showPreview(cameraPhotoUri!!)
        }
    }

    // --- Permiso de cámara ---
    private val requestCameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera() else Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_card)

        ivPreview = findViewById(R.id.ivPreview)
        tvFileName = findViewById(R.id.tvFileName)
        progressBar = findViewById(R.id.progressBar)

        findViewById<Button>(R.id.btnTakePhoto).setOnClickListener { checkCameraPermissionAndLaunch() }
        findViewById<Button>(R.id.btnPickFile).setOnClickListener { pickFileLauncher.launch("*/*") }
        findViewById<Button>(R.id.btnUpload).setOnClickListener { uploadSelected() }
        findViewById<Button>(R.id.btnDelete).setOnClickListener { clearSelection() }
        findViewById<Button>(R.id.btnBackFromAdd).setOnClickListener { finish() }
    }

    private fun checkCameraPermissionAndLaunch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            launchCamera()
        } else {
            requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchCamera() {
        val photoFile = File(cacheDir, "camera_${UUID.randomUUID()}.jpg")
        cameraPhotoUri = FileProvider.getUriForFile(
            this, "${packageName}.fileprovider", photoFile
        )
        takePhotoLauncher.launch(cameraPhotoUri)
    }

    private fun showPreview(uri: Uri) {
        Glide.with(this).load(uri).into(ivPreview)
        tvFileName.text = selectedFileName
    }

    private fun clearSelection() {
        selectedUri = null
        selectedFileName = ""
        ivPreview.setImageDrawable(null)
        tvFileName.text = "Ningún archivo seleccionado"
    }

    /**
     * Sube el archivo elegido a Firebase Storage y guarda su metadata en Firestore.
     * Ruta en Storage: cards/{uid}/{nombre-unico}
     */
    private fun uploadSelected() {
        val uri = selectedUri
        val uid = auth.currentUser?.uid
        if (uri == null) {
            Toast.makeText(this, "Primero selecciona una imagen o archivo", Toast.LENGTH_SHORT).show()
            return
        }
        if (uid == null) {
            Toast.makeText(this, "Sesión no válida, inicia sesión de nuevo", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = android.view.View.VISIBLE
        val storagePath = "cards/$uid/${UUID.randomUUID()}_$selectedFileName"
        val ref = storage.reference.child(storagePath)

        ref.putFile(uri)
            .addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { downloadUri ->
                    saveCardMetadata(uid, storagePath, downloadUri.toString())
                }
            }
            .addOnFailureListener {
                progressBar.visibility = android.view.View.GONE
                Toast.makeText(this, "Error al subir: ${it.localizedMessage}", Toast.LENGTH_LONG).show()
            }
    }

    private fun saveCardMetadata(uid: String, storagePath: String, downloadUrl: String) {
        db.collection("users").document(uid).get().addOnSuccessListener { userDoc ->
            val username = userDoc.getString("username") ?: "Usuario"
            val card = hashMapOf(
                "ownerUid" to uid,
                "ownerUsername" to username,
                "fileName" to selectedFileName,
                "fileUrl" to downloadUrl,
                "storagePath" to storagePath,
                "timestamp" to System.currentTimeMillis()
            )
            db.collection("cards").add(card)
                .addOnSuccessListener {
                    progressBar.visibility = android.view.View.GONE
                    Toast.makeText(this, "¡Subido correctamente!", Toast.LENGTH_SHORT).show()
                    clearSelection()
                }
                .addOnFailureListener {
                    progressBar.visibility = android.view.View.GONE
                    Toast.makeText(this, "Error guardando datos", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun getFileNameFromUri(uri: Uri): String {
        var name = "archivo"
        val cursor = contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            val idx = it.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
            if (idx != -1 && it.moveToFirst()) {
                name = it.getString(idx)
            }
        }
        return name
    }
}
