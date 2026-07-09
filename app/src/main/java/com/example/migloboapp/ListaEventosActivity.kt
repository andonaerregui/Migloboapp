package com.example.migloboapp

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.migloboapp.databinding.ActivityListaEventosBinding
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database

class ListaEventosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListaEventosBinding

    // ✅ URL explícita de tu nuevo Firebase
    private val urlDatabase = "https://fiestas-y-d14a8-default-rtdb.firebaseio.com/"
    private val databaseRef = Firebase.database(urlDatabase).reference.child("eventos")

    private val listaFiltradaEventos = ArrayList<String>()
    private lateinit var adapter: EventosAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListaEventosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configurar RecyclerView
        binding.rvEventos.layoutManager = LinearLayoutManager(this)
        adapter = EventosAdapter(listaFiltradaEventos)
        binding.rvEventos.adapter = adapter

        // 🌍 Detectamos país local
        val paisDetectado = java.util.Locale.getDefault().country
        val paisLocal = when (paisDetectado) {
            "AR", "US", "ES" -> "AR"
            else -> paisDetectado
        }
        binding.txtTituloLista.text = "Buscando eventos comunitarios..."

        // 🔥 Escuchador en vivo de Firebase con las etiquetas exactas de la nube
        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listaFiltradaEventos.clear()

                for (data in snapshot.children) {
                    val nombre = data.child("nombre").getValue(String::class.java) ?: ""
                    val fecha = data.child("fecha").getValue(String::class.java) ?: ""
                    val maps = data.child("linkMaps").getValue(String::class.java) ?: ""
                    val detalles = data.child("detalles").getValue(String::class.java) ?: ""
                    val paisOrigen = data.child("pais").getValue(String::class.java) ?: ""
                    val urlFoto = data.child("linkFoto").getValue(String::class.java) ?: ""

                    if (paisOrigen == paisLocal && nombre.isNotEmpty()) {
                        val titulo = "🎉 $nombre"
                        var infoOculta = "🗓️ Fecha: $fecha"
                        if (detalles.isNotEmpty()) infoOculta += "\nℹ️ $detalles"
                        if (maps.isNotEmpty()) infoOculta += "\n📍 Maps: $maps"

                        // Guardamos el paquete completo separado por ||
                        val eventoFormateado = "$titulo||$infoOculta||$urlFoto"
                        listaFiltradaEventos.add(0, eventoFormateado)
                    }
                }

                adapter.notifyDataSetChanged()

                if (listaFiltradaEventos.isEmpty()) {
                    binding.txtTituloLista.text = "No hay eventos en tu país todavía"
                } else {
                    binding.txtTituloLista.text = "Fiestas en tu Región (${listaFiltradaEventos.size})"
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@ListaEventosActivity, "Error al conectar con la nube", Toast.LENGTH_SHORT).show()
            }
        })

        binding.btnIrACargar.setOnClickListener {
            val intent = Intent(this@ListaEventosActivity, CargarActivity::class.java)
            startActivity(intent)
        }
    }
}

// 💥 EL ADAPTADOR CON VENTANA EMERGENTE INTEGRADA (¡BOTÓN DE IMAGEN ACTUALIZADO!)
class EventosAdapter(private val listaEventos: List<String>) :
    RecyclerView.Adapter<EventosAdapter.EventoViewHolder>() {

    class EventoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitulo: TextView = view.findViewById(R.id.tvTituloEvento)
        val tvDetalles: TextView = view.findViewById(R.id.tvDetallesEvento)
        val ivBanner: ImageView = view.findViewById(R.id.ivBannerEvento)
        val btnComoLlegar: Button = view.findViewById(R.id.btnComoLlegar)
        // ✅ Declaramos el nuevo botón de la imagen que sumamos al item_evento.xml
        val btnVerImagen: Button = view.findViewById(R.id.btnVerImagen)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_evento, parent, false)
        return EventoViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventoViewHolder, position: Int) {
        val datosCompletos = listaEventos[position]
        val partes = datosCompletos.split("||")

        val titulo = partes.getOrNull(0) ?: "Fiesta Comunitaria"
        val detallesYMapas = partes.getOrNull(1) ?: ""
        val urlFoto = partes.getOrNull(2) ?: ""

        holder.tvTitulo.text = titulo

        var textoParaMostrar = ""
        var linkMapsExtraido = ""

        val lineas = detallesYMapas.split("\n")
        for (linea in lineas) {
            if (linea.startsWith("📍 Maps: ")) {
                linkMapsExtraido = linea.replace("📍 Maps: ", "").trim()
            } else {
                textoParaMostrar += linea + "\n"
            }
        }

        holder.tvDetalles.text = textoParaMostrar.trim()

        // 📍 Botón "Cómo llegar" directo
        if (linkMapsExtraido.isNotEmpty()) {
            holder.btnComoLlegar.visibility = View.VISIBLE
            holder.btnComoLlegar.setOnClickListener {
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(linkMapsExtraido))
                    holder.itemView.context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(holder.itemView.context, "Enlace de mapas no válido", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            holder.btnComoLlegar.visibility = View.GONE
        }

        // 🖼️ NUEVO: Lógica para el botón "Ver Imagen" en la tarjeta
        if (urlFoto.isNotEmpty()) {
            holder.btnVerImagen.visibility = View.VISIBLE
            holder.btnVerImagen.setOnClickListener {
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(urlFoto))
                    holder.itemView.context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(holder.itemView.context, "No se pudo abrir el enlace de la imagen", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            holder.btnVerImagen.visibility = View.GONE
        }

        // Miniatura en la lista (Mantenemos tu lógica de Glide)
        if (urlFoto.isNotEmpty()) {
            holder.ivBanner.visibility = View.VISIBLE
            Glide.with(holder.itemView.context)
                .load(urlFoto)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.stat_notify_error)
                .into(holder.ivBanner)
        } else {
            holder.ivBanner.visibility = View.GONE
        }

        // 🔥 VENTANA EMERGENTE SELECCIONABLE
        holder.itemView.setOnClickListener {
            val contexto = holder.itemView.context
            val builder = AlertDialog.Builder(contexto)
            builder.setTitle(titulo)

            val mensajeExpandido = "$textoParaMostrar\n\n📍 Enlace de ubicación:\n$linkMapsExtraido\n\n🖼️ Enlace de imagen:\n${urlFoto.ifEmpty { "No se proporcionó imagen" }}"
            builder.setMessage(mensajeExpandido.trimIndent())

            if (urlFoto.isNotEmpty()) {
                val imagenGrande = ImageView(contexto).apply {
                    setPadding(30, 10, 30, 10)
                    adjustViewBounds = true
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }
                Glide.with(contexto).load(urlFoto).into(imagenGrande)
                builder.setView(imagenGrande)
            }

            builder.setPositiveButton("Volver") { dialog, _ -> dialog.dismiss() }

            if (linkMapsExtraido.isNotEmpty()) {
                builder.setNeutralButton("Abrir Maps") { _, _ ->
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(linkMapsExtraido))
                        contexto.startActivity(intent)
                    } catch (e: Exception) {}
                }
            }

            builder.create().show()
        }
    }

    override fun getItemCount(): Int = listaEventos.size
}