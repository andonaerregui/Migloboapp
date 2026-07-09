package com.example.migloboapp

import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.migloboapp.databinding.ActivityCargarBinding
import com.google.firebase.Firebase
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.database
import java.util.Calendar

class CargarActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCargarBinding

    private var fechaGuardada: String = ""

    // Referencia a la base de datos de texto
    private lateinit var databaseRef: DatabaseReference
    private var firebaseInicializadoCorrectamente = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCargarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ Inicialización forzada por URL para evitar que la app quede colgada
        try {
            // Usamos la URL exacta de tu nuevo proyecto limpio "fiestas-y-d14a8"
            val urlDatabase = "https://fiestas-y-d14a8-default-rtdb.firebaseio.com/"

            databaseRef = Firebase.database(urlDatabase).reference.child("eventos")
            firebaseInicializadoCorrectamente = true
            android.util.Log.d("MI_GLOBO_FIREBASE", "¡Database de texto conectada con éxito mediante URL directa!")
        } catch (e: Exception) {
            firebaseInicializadoCorrectamente = false
            android.util.Log.e("MI_GLOBO_FIREBASE", "ERROR AL INICIALIZAR DATABASE: ${e.message}")
            Toast.makeText(this, "Error de configuración de la nube: ${e.message}", Toast.LENGTH_LONG).show()
        }

        // Botón Seleccionar Fecha
        binding.btnSeleccionarFecha.setOnClickListener {
            val calendario = Calendar.getInstance()
            val año = calendario.get(Calendar.YEAR)
            val mes = calendario.get(Calendar.MONTH)
            val dia = calendario.get(Calendar.DAY_OF_MONTH)

            val datePicker = DatePickerDialog(this, { _, añoSeleccionado, mesSeleccionado, diaSeleccionado ->
                fechaGuardada = "$diaSeleccionado/${mesSeleccionado + 1}/$añoSeleccionado"
                binding.tvFechaSeleccionada.text = "Fecha: $fechaGuardada"
            }, año, mes, dia)

            datePicker.show()
        }

        // Botón Guardar Evento (Flujo único, directo y rápido)
        binding.btnGuardarEvento.setOnClickListener {
            // 🛑 Bloqueo preventivo si la base de datos no está lista
            if (!firebaseInicializadoCorrectamente) {
                Toast.makeText(this, "No se puede guardar: Base de datos no configurada", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val nombreEvento = binding.etNombreEvento.text.toString().trim()
            val linkMaps = binding.etLinkMaps.text.toString().trim()
            val detallesEvento = binding.etDetallesEvento.text.toString().trim()

            // Capturamos el link de la foto que pegó el usuario (si no pegó nada, queda vacío "")
            val linkFotoInternet = binding.etLinkFoto.text.toString().trim()

            val paisDetectado = java.util.Locale.getDefault().country
// Si el celular está en AR, US o ES, lo unificamos en "AR". Si es otro país (ej. "BR"), guarda el suyo.
            val paisUsuario = when (paisDetectado) {
                "AR", "US", "ES" -> "AR"
                else -> paisDetectado
            }

            // Validaciones de los campos obligatorios
            if (nombreEvento.isEmpty() || linkMaps.isEmpty() || fechaGuardada.isEmpty()) {
                Toast.makeText(this, "Por favor, completa los campos obligatorios y la fecha", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Cartel de progreso
            val progreso = ProgressDialog(this).apply {
                setTitle("Guardando evento")
                setMessage("Subiendo los datos a la nube comunitaria...")
                setCancelable(false)
            }
            progreso.show()

            try {
                // Generamos el ID único para el evento en Firebase
                val eventoId = databaseRef.push().key ?: run {
                    progreso.dismiss()
                    Toast.makeText(this, "Error al generar ID en la base de datos", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Creamos el modelo metiendo el link de internet directamente (venga con texto o vacío)
                val nuevoEvento = EventoModel(
                    eventoId,
                    nombreEvento,
                    fechaGuardada,
                    linkMaps,
                    detallesEvento,
                    paisUsuario,
                    linkFotoInternet
                )

                // Subimos directo a Realtime Database sin pasar por Storage
                databaseRef.child(eventoId).setValue(nuevoEvento)
                    .addOnSuccessListener {
                        progreso.dismiss()
                        Toast.makeText(this@CargarActivity, "¡Evento publicado con éxito!", Toast.LENGTH_SHORT).show()
                        irAListaDeEventos()
                    }
                    .addOnFailureListener { errorFirebase ->
                        progreso.dismiss()
                        Toast.makeText(this@CargarActivity, "Error al publicar: ${errorFirebase.message}", Toast.LENGTH_LONG).show()
                    }

            } catch (e: Exception) {
                progreso.dismiss()
                android.util.Log.e("MI_GLOBO_ERROR", "Error general: ${e.message}")
                Toast.makeText(this, "Excepción: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    } // Cierre del onCreate

    private fun irAListaDeEventos() {
        val intent = Intent(this@CargarActivity, ListaEventosActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}