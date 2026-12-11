package com.example.clase04

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.json.JSONArray
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread
import kotlin.math.roundToInt

class ContactosFragment : Fragment() {

    private var mapView: MapView? = null

    private data class PuntoDestino(
        val nombre: String,
        val paquete: String,
        val precio: Double,
        val lat: Double,
        val lon: Double
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val ctx = requireContext().applicationContext
        val config = Configuration.getInstance()
        config.load(ctx, ctx.getSharedPreferences("osmdroid_cache", Context.MODE_PRIVATE))
        config.userAgentValue = "DestinosPeru-LeonardoVann/1.0"
        config.osmdroidBasePath = File(ctx.cacheDir, "osmdroid_v2")
        config.osmdroidTileCache = File(ctx.cacheDir, "osmdroid_v2/tiles")
        return inflater.inflate(R.layout.fragment_contactos, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = FirebaseFirestore.getInstance()
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: "invitado"

        val puntos = listOf(
            PuntoDestino("Cajamarca", "3D/2N: Baños del Inca y Ventanillas de Otuzco", 420.0, -7.1638, -78.5003),
            PuntoDestino("Tingo María", "3D/2N: Cueva de las Lechuzas y Bella Durmiente", 450.0, -9.2956, -75.9986),
            PuntoDestino("Máncora", "4D/3N: Playa, sol y paseo en bote", 580.0, -4.1078, -81.0475),
            PuntoDestino("Cusco", "4D/3N: Ciudad Imperial y Valle Sagrado", 690.0, -13.5319, -71.9675),
            PuntoDestino("Arequipa", "3D/2N: Ciudad Blanca, Santa Catalina y Mirador", 480.0, -16.4090, -71.5375)
        )

        var seleccionado = puntos[3]

        val txtSeleccionado = view.findViewById<TextView>(R.id.txtDestinoSeleccionado)
        val txtPasajeros = view.findViewById<EditText>(R.id.txtPasajerosMapa)
        val btnReservar = view.findViewById<Button>(R.id.btnReservarDesdeMapa)

        fun actualizarEtiqueta(destino: PuntoDestino) {
            seleccionado = destino
            txtSeleccionado.text = "Destino: ${destino.nombre} — S/. ${String.format("%.2f", destino.precio)}"
        }

        actualizarEtiqueta(seleccionado)

        mapView = view.findViewById(R.id.mapDestinos)
        mapView?.let { mapa ->
            val topoSource = object : XYTileSource(
                "OpenTopoMap",
                0,
                17,
                256,
                ".png",
                arrayOf(
                    "https://a.tile.opentopomap.org/",
                    "https://b.tile.opentopomap.org/",
                    "https://c.tile.opentopomap.org/"
                )
            ) {
                override fun getTileURLString(pMapTileIndex: Long): String {
                    val z = MapTileIndex.getZoom(pMapTileIndex)
                    val x = MapTileIndex.getX(pMapTileIndex)
                    val y = MapTileIndex.getY(pMapTileIndex)
                    return "${baseUrl}$z/$x/$y$mImageFilenameEnding"
                }
            }

            mapa.setTileSource(topoSource)
            mapa.setMultiTouchControls(true)
            mapa.isClickable = true
            mapa.setBuiltInZoomControls(true)

            puntos.forEach { destino ->
                val marcador = Marker(mapa)
                marcador.position = GeoPoint(destino.lat, destino.lon)
                marcador.title = "${destino.nombre} — S/. ${String.format("%.2f", destino.precio)}"
                marcador.snippet = destino.paquete
                marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                marcador.setOnMarkerClickListener { m, map ->
                    actualizarEtiqueta(destino)
                    m.showInfoWindow()
                    map.controller.animateTo(m.position)
                    true
                }
                mapa.overlays.add(marcador)
            }

            mapa.controller.setZoom(5.5)
            mapa.controller.setCenter(GeoPoint(-9.1900, -75.0152))
            mapa.invalidate()
        }

        btnReservar.setOnClickListener {
            val pasajeros = txtPasajeros.text.toString().trim().toIntOrNull() ?: 1
            if (pasajeros < 1) {
                txtPasajeros.error = "Mínimo 1 pasajero"
                txtPasajeros.requestFocus()
                return@setOnClickListener
            }

            val reserva = hashMapOf(
                "uid" to uid,
                "destino" to seleccionado.nombre,
                "paquete" to seleccionado.paquete,
                "precio" to seleccionado.precio,
                "pasajeros" to pasajeros,
                "origen" to "Mapa"
            )

            db.collection("reservas")
                .add(reserva)
                .addOnSuccessListener {
                    Toast.makeText(
                        requireContext(),
                        "Reserva registrada: ${seleccionado.nombre} ($pasajeros pas.)",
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

        cargarClimaDestinos(view, puntos)
    }

    private fun cargarClimaDestinos(view: View, puntos: List<PuntoDestino>) {
        val tempViews = listOf(
            view.findViewById<TextView>(R.id.txtTempCajamarca),
            view.findViewById<TextView>(R.id.txtTempTingoMaria),
            view.findViewById<TextView>(R.id.txtTempMancora),
            view.findViewById<TextView>(R.id.txtTempCusco),
            view.findViewById<TextView>(R.id.txtTempArequipa)
        )
        val descViews = listOf(
            view.findViewById<TextView>(R.id.txtDescCajamarca),
            view.findViewById<TextView>(R.id.txtDescTingoMaria),
            view.findViewById<TextView>(R.id.txtDescMancora),
            view.findViewById<TextView>(R.id.txtDescCusco),
            view.findViewById<TextView>(R.id.txtDescArequipa)
        )

        val lats = puntos.joinToString(",") { it.lat.toString() }
        val lons = puntos.joinToString(",") { it.lon.toString() }
        val endpoint = "https://api.open-meteo.com/v1/forecast?latitude=$lats&longitude=$lons&current_weather=true"

        thread {
            try {
                val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 5000
                    readTimeout = 5000
                }
                if (conn.responseCode == 200) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val resultados = JSONArray(body)

                    activity?.runOnUiThread {
                        if (!isAdded) return@runOnUiThread
                        for (i in 0 until minOf(resultados.length(), 5)) {
                            val current = resultados.getJSONObject(i).getJSONObject("current_weather")
                            val temp = current.getDouble("temperature").roundToInt()
                            val code = current.getInt("weathercode")
                            val (icono, textoClima) = interpretarClima(code)

                            tempViews[i].text = "$icono ${temp}°C"
                            descViews[i].text = textoClima
                        }
                    }
                }
            } catch (_: Exception) {
                // Mantiene los valores referenciales de la tarjeta si el emulador está sin red
            }
        }
    }

    private fun interpretarClima(code: Int): Pair<String, String> {
        return when (code) {
            0 -> "☀️" to "Despejado"
            1, 2 -> "🌤️" to "Parcialmente nublado"
            3 -> "☁️" to "Nublado"
            45, 48 -> "🌫️" to "Neblina"
            51, 53, 55, 61, 63, 65, 80, 81, 82 -> "🌧️" to "Lluvia ligera"
            95, 96, 99 -> "⛈️" to "Tormenta"
            else -> "⛅" to "Templado"
        }
    }

    override fun onResume() {
        super.onResume()
        mapView?.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView?.onPause()
    }
}