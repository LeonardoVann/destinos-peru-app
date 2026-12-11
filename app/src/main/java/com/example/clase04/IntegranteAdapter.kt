package com.example.clase04

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

class IntegranteAdapter(
    private val lista: List<Integramte>
) : RecyclerView.Adapter<IntegranteAdapter.IntegranteViewHolder>() {

    class IntegranteViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val txtNombre: TextView =
            itemView.findViewById(R.id.txtNombre)

        val txtCargo: TextView =
            itemView.findViewById(R.id.txtCargo)

        val ImgIntegrante: ImageView =
            itemView.findViewById(R.id.imgIntegrante)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): IntegranteViewHolder {

        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_integrante, parent, false)

        return IntegranteViewHolder(vista)
    }

    override fun onBindViewHolder(
        holder: IntegranteViewHolder,
        position: Int
    ) {
        val integrante = lista[position]

        holder.txtNombre.text = integrante.nombre
        holder.txtCargo.text = integrante.cargo
        holder.ImgIntegrante.setImageResource(integrante.Imagen)
    }

    override fun getItemCount(): Int {
        return lista.size
    }
}