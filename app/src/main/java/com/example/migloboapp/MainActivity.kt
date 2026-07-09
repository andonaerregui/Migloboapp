package com.example.migloboapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Configuramos el botón de Invitar (Va al Registro)
        val btnInvitar = findViewById<Button>(R.id.btnInvitar)
        btnInvitar.setOnClickListener {
            val intent = Intent(this, RegistroActivity::class.java)
            startActivity(intent)
        }

        // 2. Configuramos el botón de Ver Evento (Va directo a la lista)
        val btnVerEvento = findViewById<Button>(R.id.btnVerEvento)
        btnVerEvento.setOnClickListener {
            val intent = Intent(this, ListaEventosActivity::class.java)
            startActivity(intent)
        }

        android.util.Log.d("MI_GLOBO_TEST", "¡MainActivity configurada con éxito!")
    }
}