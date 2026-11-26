package org.elcampico.porradam.ui.clasificacion

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import org.elcampico.porradam.data.LectorJson
import org.elcampico.porradam.data.model.Participante

// Un ViewModel por cada modelo de datos: este se ocupa de los Participantes.
// Mismo patrón que JornadaViewModel: lee el JSON una vez y guarda el estado.
class ClasificacionViewModel(application: Application) : AndroidViewModel(application) {

    var participantes by mutableStateOf<List<Participante>>(emptyList())
        private set

    init {
        participantes = LectorJson.leerParticipantes(application)
    }

    // Lo que enseña la pantalla: siempre ordenado de más a menos puntos
    val clasificacion: List<Participante>
        get() = participantes.sortedByDescending { it.puntos }

    // ---------- Editar y borrar (igual que en JornadaViewModel) ----------

    // El participante que se está editando (null = no hay diálogo abierto)
    var editando by mutableStateOf<Participante?>(null)
        private set

    fun empezarEdicion(participante: Participante) {
        editando = participante
    }

    fun cancelarEdicion() {
        editando = null
    }

    fun guardarCambios(id: String, alias: String, puntos: Int) {
        participantes = participantes.map {
            if (it.id == id) it.copy(alias = alias, puntos = puntos) else it
        }
        editando = null
    }

    fun borrar(participante: Participante) {
        participantes = participantes.filter { it.id != participante.id }
    }
}
