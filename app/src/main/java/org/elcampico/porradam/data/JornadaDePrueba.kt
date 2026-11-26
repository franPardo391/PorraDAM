package org.elcampico.porradam.data

import org.elcampico.porradam.data.model.Equipo
import org.elcampico.porradam.data.model.Marcador
import org.elcampico.porradam.data.model.Participante
import org.elcampico.porradam.data.model.Partido

// Datos escritos a mano SOLO para las @Preview de Android Studio.
// La app de verdad lee los datos de los JSON de assets/ (ver LectorJson).
object JornadaDePrueba {
    private const val fecha = "Sáb 14 nov · 16:00"

    private val madrid = Equipo("Real Madrid",  "RM",  0xFFFFFFFF)
    private val barca  = Equipo("FC Barcelona", "FCB", 0xFFA50044)

    val partidos = listOf(
        Partido("j1-p1", 1, fecha, madrid, barca, Marcador(2, 1)),
        Partido("j1-p2", 1, fecha, barca, madrid)
    )

    val participantes = listOf(
        Participante("u1", "Paco", "2º DAM", 24),
        Participante("u2", "Lucía", "2º DAM", 18)
    )
}
