package com.example.migloboapp

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.migloboapp.databinding.ActivityRegistroBinding

class RegistroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistroBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Configurar el Spinner de Países
        val listaPaises = arrayOf("Argentina", "Uruguay", "Chile", "Bolivia", "Brasil", "España")
        val adapterPaises = ArrayAdapter(this, android.R.layout.simple_spinner_item, listaPaises)
        adapterPaises.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerPais.adapter = adapterPaises

        // 2. Configurar el Spinner de Idiomas
        val listaIdiomas = arrayOf("Español", "Portugués", "Inglés", "Francés")
        val adapterIdiomas = ArrayAdapter(this, android.R.layout.simple_spinner_item, listaIdiomas)
        adapterIdiomas.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerIdioma.adapter = adapterIdiomas

        // 3. Acción del botón Registrar
        binding.btnFinalizarRegistro.setOnClickListener {
            val nombre = binding.etNombre.text.toString().trim()
            val correo = binding.etCorreo.text.toString().trim()

            // Validamos que no dejen campos vacíos
            if (nombre.isEmpty() || correo.isEmpty()) {
                Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Validamos que el correo sea un formato válido (tenga @ y dominio)
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                Toast.makeText(this, "Por favor, ingresa un correo electrónico válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Confirmación en pantalla
            Toast.makeText(this, "¡Registro Exitoso para $nombre!", Toast.LENGTH_LONG).show()

// Vamos DIRECTO a la carga del evento
            val irACargaEvento = Intent(this, CargarActivity::class.java)
            startActivity(irACargaEvento)

// Comenta o borra el finish() un segundo para probar el comportamiento:
  finish()
        }
    }
}