package com.example.clase04

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.graphics.drawable.DrawerArrowDrawable
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import com.example.clase04.databinding.ActivityMainBinding
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        val headerView = binding.navigationView.getHeaderView(0)
        val txtUsuario = headerView.findViewById<TextView>(R.id.txtUsuario)

        val auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser?.uid

        if (uid != null) {
            FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(uid)
                .get()
                .addOnSuccessListener { documento ->
                    val nombre = documento.getString("nombre")
                    txtUsuario.text = if (!nombre.isNullOrBlank()) {
                        nombre
                    } else {
                        auth.currentUser?.email ?: "Viajero"
                    }
                }
        }

        val toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.nav_open,
            R.string.nav_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        val hamburgerIcon = object : DrawerArrowDrawable(this) {
            init {
                color = Color.WHITE
                barThickness = 9f
                barLength = 46f
                gapSize = 11f
            }
        }
        binding.toolbar.navigationIcon = hamburgerIcon

        binding.navigationView.setNavigationItemSelectedListener(this)

        if (savedInstanceState == null) {
            replaceFragment(InicioFragment())
            binding.navigationView.setCheckedItem(R.id.nav_inicio)
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_inicio -> replaceFragment(InicioFragment())
            R.id.nav_home -> replaceFragment(HomeFragment())
            R.id.nav_reservas -> replaceFragment(NosotrosFragment())
            R.id.nav_mapa -> replaceFragment(ContactosFragment())
            R.id.nav_logout -> {
                FirebaseAuth.getInstance().signOut()
                val ventana = Intent(this, LoginActivity::class.java)
                startActivity(ventana)
                finish()
            }
        }
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}