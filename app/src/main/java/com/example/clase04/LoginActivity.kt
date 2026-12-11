package com.example.clase04

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        val correo = findViewById<EditText>(R.id.txtCorreo)
        val password = findViewById<EditText>(R.id.txtPassword)
        val ingresar = findViewById<Button>(R.id.cmdIngresar)
        val registrar = findViewById<TextView>(R.id.txtRegistrarte)

        val auth = FirebaseAuth.getInstance()

        if (auth.currentUser != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        registrar.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }

        ingresar.setOnClickListener {
            val email = correo.text.toString().trim()
            val clave = password.text.toString().trim()

            if (email.isEmpty()) {
                correo.error = "Ingrese su correo"
                correo.requestFocus()
                return@setOnClickListener
            }
            if (clave.isEmpty()) {
                password.error = "Ingrese su contraseña"
                password.requestFocus()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, clave)
                .addOnSuccessListener {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error al ingresar: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}