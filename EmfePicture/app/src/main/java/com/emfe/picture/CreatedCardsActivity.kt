package com.emfe.picture

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

class CreatedCardsActivity : AppCompatActivity() {

    private lateinit var adapter: CardAdapter
    private val cardList = mutableListOf<CardModel>()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_created_cards)

        val rv = findViewById<RecyclerView>(R.id.rvCards)
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)
        val btnDeleteSelected = findViewById<Button>(R.id.btnDeleteSelected)

        rv.layoutManager = LinearLayoutManager(this)
        adapter = CardAdapter(cardList, auth.currentUser?.uid) { selected ->
            btnDeleteSelected.isEnabled = selected.isNotEmpty()
        }
        rv.adapter = adapter

        findViewById<Button>(R.id.btnBackFromList).setOnClickListener { finish() }

        btnDeleteSelected.setOnClickListener {
            deleteSelected()
        }

        loadCards(tvEmpty)
    }

    private fun loadCards(tvEmpty: TextView) {
        db.collection("cards").orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { snapshot ->
                cardList.clear()
                for (doc in snapshot.documents) {
                    val card = CardModel(
                        id = doc.id,
                        ownerUid = doc.getString("ownerUid") ?: "",
                        ownerUsername = doc.getString("ownerUsername") ?: "",
                        fileName = doc.getString("fileName") ?: "",
                        fileUrl = doc.getString("fileUrl") ?: "",
                        storagePath = doc.getString("storagePath") ?: "",
                        timestamp = doc.getLong("timestamp") ?: 0L
                    )
                    cardList.add(card)
                }
                adapter.notifyDataSetChanged()
                tvEmpty.visibility = if (cardList.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al cargar tarjetas", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteSelected() {
        val selected = adapter.getSelectedCards()
        if (selected.isEmpty()) return

        for (card in selected) {
            // Borra el archivo del Storage
            storage.reference.child(card.storagePath).delete()
            // Borra el documento de Firestore
            db.collection("cards").document(card.id).delete()
            cardList.removeAll { it.id == card.id }
        }
        adapter.clearSelection()
        adapter.notifyDataSetChanged()
        Toast.makeText(this, "Tarjeta(s) eliminada(s)", Toast.LENGTH_SHORT).show()
    }
}
