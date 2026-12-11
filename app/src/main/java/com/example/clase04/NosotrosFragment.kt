package com.example.clase04

import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class Reserva(
    val id: String = "",
    val destino: String = "",
    val paquete: String = "",
    val precio: Double = 0.0,
    val pasajeros: Int = 1
)

class ReservaAdapter(
    private val reservas: List<Reserva>,
    private val onEditar: (Reserva) -> Unit,
    private val onEliminar: (Reserva) -> Unit
) : RecyclerView.Adapter<ReservaAdapter.ReservaViewHolder>() {

    class ReservaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtDestino: TextView = itemView.findViewById(R.id.txtReservaDestino)
        val txtPaquete: TextView = itemView.findViewById(R.id.txtReservaPaquete)
        val txtDetalle: TextView = itemView.findViewById(R.id.txtReservaDetalle)
        val btnEditar: Button = itemView.findViewById(R.id.btnEditarReserva)
        val btnEliminar: Button = itemView.findViewById(R.id.btnEliminarReserva)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReservaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_reserva, parent, false)
        return ReservaViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReservaViewHolder, position: Int) {
        val reserva = reservas[position]
        val total = reserva.precio * reserva.pasajeros
        holder.txtDestino.text = reserva.destino
        holder.txtPaquete.text = reserva.paquete
        holder.txtDetalle.text = "Pasajeros: ${reserva.pasajeros} | Total: S/. ${String.format("%.2f", total)}"
        holder.btnEditar.setOnClickListener { onEditar(reserva) }
        holder.btnEliminar.setOnClickListener { onEliminar(reserva) }
    }

    override fun getItemCount(): Int = reservas.size
}

class NosotrosFragment : Fragment() {

    private val db = FirebaseFirestore.getInstance()
    private val listaReservas = mutableListOf<Reserva>()
    private lateinit var adapter: ReservaAdapter
    private lateinit var txtEstado: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_nosotros, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        txtEstado = view.findViewById(R.id.txtEstadoReservas)
        val rvReservas = view.findViewById<RecyclerView>(R.id.rvMisReservas)
        rvReservas.layoutManager = LinearLayoutManager(requireContext())

        adapter = ReservaAdapter(
            reservas = listaReservas,
            onEditar = { reserva -> mostrarDialogoEditar(reserva) },
            onEliminar = { reserva -> eliminarReserva(reserva) }
        )
        rvReservas.adapter = adapter

        cargarReservas()
    }

    private fun cargarReservas() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: "invitado"

        db.collection("reservas")
            .whereEqualTo("uid", uid)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    txtEstado.text = "Error al cargar: ${error.message}"
                    return@addSnapshotListener
                }

                listaReservas.clear()
                snapshots?.documents?.forEach { doc ->
                    val reserva = Reserva(
                        id = doc.id,
                        destino = doc.getString("destino") ?: "Destino",
                        paquete = doc.getString("paquete") ?: "",
                        precio = doc.getDouble("precio") ?: 0.0,
                        pasajeros = (doc.getLong("pasajeros") ?: 1L).toInt()
                    )
                    listaReservas.add(reserva)
                }

                adapter.notifyDataSetChanged()
                txtEstado.text = if (listaReservas.isEmpty()) {
                    "Aún no tienes reservas. Elige un destino en Inicio."
                } else {
                    "Tienes ${listaReservas.size} reserva(s) activa(s):"
                }
            }
    }

    private fun mostrarDialogoEditar(reserva: Reserva) {
        val input = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(reserva.pasajeros.toString())
            hint = "Cantidad de pasajeros"
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Editar reserva: ${reserva.destino}")
            .setMessage("Ingresa la cantidad de pasajeros:")
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                val nuevosPasajeros = input.text.toString().toIntOrNull() ?: 1
                if (nuevosPasajeros < 1) {
                    Toast.makeText(requireContext(), "Mínimo 1 pasajero", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                db.collection("reservas").document(reserva.id)
                    .update("pasajeros", nuevosPasajeros)
                    .addOnSuccessListener {
                        Toast.makeText(requireContext(), "Reserva actualizada", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarReserva(reserva: Reserva) {
        AlertDialog.Builder(requireContext())
            .setTitle("Cancelar reserva")
            .setMessage("¿Seguro que deseas eliminar tu reserva a ${reserva.destino}?")
            .setPositiveButton("Sí, eliminar") { _, _ ->
                db.collection("reservas").document(reserva.id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(requireContext(), "Reserva eliminada", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    }
            }
            .setNegativeButton("No", null)
            .show()
    }
}