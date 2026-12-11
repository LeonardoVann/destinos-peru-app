package com.example.clase04

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DestinoAdapter(
    private val destinos: List<Destino>,
    private val onReservarClick: (Destino) -> Unit
) : RecyclerView.Adapter<DestinoAdapter.DestinoViewHolder>() {

    class DestinoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgDestino: ImageView = itemView.findViewById(R.id.imgDestino)
        val txtNombre: TextView = itemView.findViewById(R.id.txtNombreDestino)
        val txtPaquete: TextView = itemView.findViewById(R.id.txtPaqueteDestino)
        val txtPrecio: TextView = itemView.findViewById(R.id.txtPrecioDestino)
        val btnReservar: Button = itemView.findViewById(R.id.btnReservarDestino)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DestinoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_destinos, parent, false)
        return DestinoViewHolder(view)
    }

    override fun onBindViewHolder(holder: DestinoViewHolder, position: Int) {
        val destino = destinos[position]
        holder.imgDestino.setImageResource(destino.imagenResId)
        holder.txtNombre.text = destino.nombre
        holder.txtPaquete.text = destino.descripcion
        holder.txtPrecio.text = "S/. ${String.format("%.2f", destino.precio)}"
        holder.btnReservar.setOnClickListener { onReservarClick(destino) }
    }

    override fun getItemCount(): Int = destinos.size
}