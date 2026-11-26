package org.elcampico.porradam.data.model

// Un jugador de la porra (un compañero de clase). Los datos llegan de assets/participantes.json.
// Es una data class: tiene copy(), que usamos para "editar" sin cambiar el objeto original.
data class Participante(
    val id: String,
    val alias: String,
    val grupo: String,
    val puntos: Int
)
