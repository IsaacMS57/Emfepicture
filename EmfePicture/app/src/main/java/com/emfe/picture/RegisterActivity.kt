package com.emfe.picture

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val etUsername = findViewById<EditText>(R.id.etNewUsername)
        val etPassword = findViewById<EditText>(R.id.etNewPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val tvGoToLogin = findViewById<TextView>(R.id.tvGoToLogin)
        val tvError = findViewById<TextView>(R.id.tvErrorRegister)

        btnRegister.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty() || password.length < 6) {
                tvError.text = "Usuario requerido. Contraseña mínimo 6 caracteres"
                return@setOnClickListener
            }

            val fakeEmail = "$username@emfepicture.app"
            auth.createUserWithEmailAndPassword(fakeEmail, password)
                .addOnSuccessListener { result ->
                    val uid = result.user?.uid ?: return@addOnSuccessListener
                    // Guardamos el username y password en Firestore para mostrarlos en "Perfil".
                    // NOTA DE SEGURIDAD: guardar la contraseña en texto plano NO es una
                    // buena práctica en apps reales. Se hace aquí solo porque el
                    // requerimiento pide mostrarla en la pantalla de Perfil.
                    val userData = hashMapOf(
                        "username" to username,
                        "password" to password
                    )
                    db.collection("users").document(uid).set(userData)
                        .addOnSuccessListener {
                            startActivity(Intent(this, MainMenuActivity::class.java))
                            finish()
                        }
                }
                .addOnFailureListener {
                    tvError.text = it.localizedMessage ?: "No se pudo crear la cuenta"
                }
        }

        tvGoToLogin.setOnClickListener { finish() }
    }
}
