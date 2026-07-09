package com.example.migloboapp

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class EventosAdapter(private val listaEventos: List<String>) :
    RecyclerView.Adapter<EventosAdapter.EventoViewHolder>() {

    class EventoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitulo: TextView = view.findViewById(R.id.tvTituloEvento)
        val tvDetalles: TextView = view.findViewById(R.id.tvDetallesEvento)
        val ivBanner: ImageView = view.findViewById(R.id.ivBannerEvento)
        val btnComoLlegar: Button = view.findViewById(R.id.btnComoLlegar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_evento, parent, false)
        return EventoViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventoViewHolder, position: Int) {
        val datosCompletos = listaEventos[position]

        // Rompemos el string en las 3 partes usando las barras ||
        val partes = datosCompletos.split("||")

        val titulo = partes.getOrNull(0) ?: "Fiesta Comunitaria"
        val detallesYMapas = partes.getOrNull(1) ?: ""
        val urlFoto = partes.getOrNull(2) ?: ""

        holder.tvTitulo.text = titulo

        // Separamos los detalles para mostrar el texto limpio y cazar el link de Maps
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

        // 🗺️ CONFIGURACIÓN DEL BOTÓN "CÓMO LLEGAR"
        if (linkMapsExtraido.isNotEmpty()) {
            holder.btnComoLlegar.visibility = View.VISIBLE
            holder.btnComoLlegar.setOnClickListener {
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(linkMapsExtraido))
                    holder.itemView.context.startActivity(intent)
                } catch (e: Exception) {
                    // Si el link está mal formateado, no rompemos la app
                }
            }
        } else {
            holder.btnComoLlegar.visibility = View.GONE
        }

        // 🖼️ CARGA DE IMAGEN CON GLIDE DESDE FIREBASE
        if (urlFoto.isNotEmpty()) {
            holder.ivBanner.visibility = View.VISIBLE
            Glide.with(holder.itemView.context)
                .load(urlFoto)
                .into(holder.ivBanner)
        } else {
            holder.ivBanner.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = listaEventos.size
}