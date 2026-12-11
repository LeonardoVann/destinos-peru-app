package com.example.clase04

data class Destino(
    val id: String = "",
    val nombre: String = "",
    val descripcion: String = "",
    val precio: Double = 0.0,
    val imagenResId: Int = 0,
    val latitud: Double = 0.0,
    val longitud: Double = 0.0
)