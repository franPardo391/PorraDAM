package org.elcampico.porradam.data.model

// Un partido de la porra. Los datos llegan de assets/partidos.json.
data class Partido(
    val id: String,
    val jornada: Int,                  // para el filtro por jornada
    val fecha: String,                 // texto tal cual: "Sáb 14 nov · 16:00"
    val local: Equipo,
    val visitante: Equipo,
    val resultado: Marcador? = null    // null hasta que se juega (filtro Pendientes / Jugados)
) {
    // Propiedad calculada: no se guarda, se deduce de resultado
    val jugado: Boolean
        get() = resultado != null
}
