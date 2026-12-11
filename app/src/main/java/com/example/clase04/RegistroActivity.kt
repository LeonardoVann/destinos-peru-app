package com.example.clase04

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegistroActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)
        val nombre = findViewById<EditText>(R.id.txtNombres)
        val correo = findViewById<EditText>(R.id.txtCorreo)
        val password = findViewById<EditText>(R.id.txtPassword)
        val confirmar = findViewById<EditText>(R.id.txtConfirmarPassword)
        val registrar = findViewById<Button>(R.id.cmdRegistrar)
        val volver = findViewById<TextView>(R.id.txtVolver)

        val auth= FirebaseAuth.getInstance()
        volver.setOnClickListener {
            finish()
        }

        registrar.setOnClickListener {
            val email=correo.text.toString().trim()
            val clave=password.text.toString().trim()
            val confirmarClave =confirmar.text.toString().trim()

            if (nombre.text.toString().trim().isEmpty()){
                nombre.error="Ingrese su nombre"
                nombre.requestFocus()
                return@setOnClickListener
            }

            if (email.isEmpty()){
                correo.error="Ingrese su correo"
                correo.requestFocus()
                return@setOnClickListener
            }
            if (clave.isEmpty()){
                password.error="Ingrese su contraseña"
                password.requestFocus()
                return@setOnClickListener
            }
            if (confirmarClave.isEmpty()){
                confirmar.error="Confirme su contraseña"
                confirmar.requestFocus()
                return@setOnClickListener
            }
            if (clave != confirmarClave){
                confirmar.error="Las contraseñas no coinciden"
                confirmar.requestFocus()
                return@setOnClickListener
            }
            auth.createUserWithEmailAndPassword(email, clave).
            addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    //Para que aparesca nuestro nombre
                    val uid=auth.currentUser?.uid

                    val datos = hashMapOf(
                        "nombre" to nombre.text.toString().trim(),
                        "correo" to email
                    )
                    if (uid !=null) {
                        FirebaseFirestore.getInstance()
                            .collection("usuarios")
                            .document(uid)
                            .set(datos)
                    }
                    //Fin para que aapresca nuestro nombre
                    Toast.makeText(
                        this,
                        "Usuario registrado correctamente",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                } else {
                    Toast.makeText(
                        this,
                        "Error: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                            ).show()
                }
            }
        }
    }
}