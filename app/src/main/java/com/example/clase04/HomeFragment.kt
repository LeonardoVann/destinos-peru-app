package com.example.clase04

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvDestinos = view.findViewById<RecyclerView>(R.id.rvDestinos)
        rvDestinos.layoutManager = LinearLayoutManager(requireContext())

        val destinos = listOf(
            Destino(
                "1",
                "Cajamarca",
                "3D/2N: Baños del Inca y Ventanillas de Otuzco",
                420.0,
                R.drawable.cajamarca,
                -7.1638,
                -78.5003
            ),
            Destino(
                "2",
                "Tingo María",
                "3D/2N: Cueva de las Lechuzas y Bella Durmiente",
                450.0,
                R.drawable.tingo_maria,
                -9.2956,
                -75.9986
            ),
            Destino(
                "3",
                "Máncora",
                "4D/3N: Playa, sol y paseo en bote",
                580.0,
                R.drawable.mancora,
                -4.1078,
                -81.0475
            ),
            Destino(
                "4",
                "Cusco",
                "4D/3N: Ciudad Imperial y Valle Sagrado",
                690.0,
                R.drawable.cusco,
                -13.5319,
                -71.9675
            ),
            Destino(
                "5",
                "Arequipa",
                "3D/2N: Ciudad Blanca, Santa Catalina y Mirador",
                480.0,
                R.drawable.arequipa,
                -16.4090,
                -71.5375
            )
        )

        val db = FirebaseFirestore.getInstance()
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: "invitado"

        rvDestinos.adapter = DestinoAdapter(destinos) { destino ->
            val reserva = hashMapOf(
                "uid" to uid,
                "destino" to destino.nombre,
                "paquete" to destino.descripcion,
                "precio" to destino.precio
            )
            db.collection("reservas")
                .add(reserva)
                .addOnSuccessListener {
                    Toast.makeText(
                        requireContext(),
                        "Reserva guardada: ${destino.nombre}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(
                        requireContext(),
                        "Error al reservar: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }
}