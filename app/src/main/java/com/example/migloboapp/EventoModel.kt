package com.example.migloboapp

// ✅ Asegurate de que tenga los '= ""' para que Firebase pueda procesarlo en la nube
data class EventoModel(
    val id: String = "",
    val nombre: String = "",
    val fecha: String = "",
    val linkMaps: String = "",
    val detalles: String = "",
    val pais: String = "",
    val linkFoto: String = ""
)