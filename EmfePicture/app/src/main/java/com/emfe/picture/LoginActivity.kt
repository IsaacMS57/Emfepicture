package com.emfe.picture

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

/**
 * Pantalla de inicio de sesión.
 * Firebase Auth trabaja con "email", así que internamente convertimos
 * el "Usuario" que escribe la persona en un correo falso:
 *   usuario123  ->  usuario123@emfepicture.app
 * Esto nos permite pedirle solo "Usuario" y "Contraseña" como pediste,
 * sin mostrarle nunca la palabra "correo".
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        auth = FirebaseAuth.getInstance()

        val etUsername = findViewById<android.widget.EditText>(R.id.etUsername)
        val etPassword = findViewById<android.widget.EditText>(R.id.etPassword)
        val btnLogin = findViewById<android.widget.Button>(R.id.btnLogin)
        val tvGoToRegister = findViewById<android.widget.TextView>(R.id.tvGoToRegister)
        val tvError = findViewById<android.widget.TextView>(R.id.tvError)

        // Si ya había una sesión activa, saltamos directo al menú
        if (auth.currentUser != null) {
            goToMenu()
        }

        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                tvError.text = "Escribe usuario y contraseña"
                return@setOnClickListener
            }

            val fakeEmail = "$username@emfepicture.app"
            auth.signInWithEmailAndPassword(fakeEmail, password)
                .addOnSuccessListener { goToMenu() }
                .addOnFailureListener {
                    tvError.text = "Usuario o contraseña incorrectos"
                }
        }

        tvGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun goToMenu() {
        startActivity(Intent(this, MainMenuActivity::class.java))
        finish()
    }
}
