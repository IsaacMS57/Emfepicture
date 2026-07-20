package com.emfe.picture

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileActivity : AppCompatActivity() {

    private var realPassword: String = ""
    private var passwordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()
        val uid = auth.currentUser?.uid

        val tvUsername = findViewById<TextView>(R.id.tvProfileUsername)
        val tvPassword = findViewById<TextView>(R.id.tvProfilePassword)
        val tvToggle = findViewById<TextView>(R.id.tvTogglePassword)

        if (uid != null) {
            db.collection("users").document(uid).get().addOnSuccessListener { doc ->
                tvUsername.text = doc.getString("username") ?: ""
                realPassword = doc.getString("password") ?: ""
                tvPassword.text = "•".repeat(realPassword.length.coerceAtLeast(6))
            }
        }

        tvToggle.setOnClickListener {
            passwordVisible = !passwordVisible
            if (passwordVisible) {
                tvPassword.text = realPassword
                tvToggle.text = " (ocultar)"
            } else {
                tvPassword.text = "•".repeat(realPassword.length.coerceAtLeast(6))
                tvToggle.text = " (mostrar)"
            }
        }

        findViewById<Button>(R.id.btnLogoutProfile).setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        findViewById<Button>(R.id.btnBackFromProfile).setOnClickListener { finish() }
    }
}
