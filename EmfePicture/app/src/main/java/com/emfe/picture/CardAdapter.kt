package com.emfe.picture

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

/**
 * Muestra todas las tarjetas (de todos los usuarios).
 * El checkbox de selección solo aparece habilitado si la tarjeta
 * pertenece al usuario actual (currentUid), cumpliendo la regla:
 * "todos pueden ver, solo el dueño puede editar/eliminar".
 */
class CardAdapter(
    private val cards: MutableList<CardModel>,
    private val currentUid: String?,
    private val onSelectionChanged: (Set<String>) -> Unit
) : RecyclerView.Adapter<CardAdapter.CardViewHolder>() {

    private val selectedIds = mutableSetOf<String>()

    inner class CardViewHolder(view: android.view.View) : RecyclerView.ViewHolder(view) {
        val ivImage: ImageView = view.findViewById(R.id.ivCardImage)
        val tvOwner: TextView = view.findViewById(R.id.tvCardOwner)
        val tvFileName: TextView = view.findViewById(R.id.tvCardFileName)
        val cbSelect: CheckBox = view.findViewById(R.id.cbSelect)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_card, parent, false)
        return CardViewHolder(view)
    }

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        val card = cards[position]
        Glide.with(holder.itemView).load(card.fileUrl).into(holder.ivImage)
        holder.tvOwner.text = "Subido por: ${card.ownerUsername}"
        holder.tvFileName.text = card.fileName

        val isOwner = card.ownerUid == currentUid
        holder.cbSelect.visibility = if (isOwner) android.view.View.VISIBLE else android.view.View.GONE
        holder.cbSelect.setOnCheckedChangeListener(null)
        holder.cbSelect.isChecked = selectedIds.contains(card.id)
        holder.cbSelect.setOnCheckedChangeListener { _, checked ->
            if (checked) selectedIds.add(card.id) else selectedIds.remove(card.id)
            onSelectionChanged(selectedIds)
        }
    }

    override fun getItemCount() = cards.size

    fun getSelectedCards(): List<CardModel> = cards.filter { selectedIds.contains(it.id) }

    fun clearSelection() {
        selectedIds.clear()
        notifyDataSetChanged()
    }
}
