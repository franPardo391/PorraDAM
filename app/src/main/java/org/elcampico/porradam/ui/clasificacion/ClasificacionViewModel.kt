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

    // ---------- Filtro: búsqueda por alias ----------
    // Lo que el usuario escribe en el buscador. Es estado: al cambiar, la lista se repinta.
    var busqueda by mutableStateOf("")
        private set

    fun cambiarBusqueda(texto: String) {
        busqueda = texto
    }

    // Todos, de más a menos puntos (sin filtrar): sirve para saber el puesto REAL
    private val ordenados: List<Participante>
        get() = participantes.sortedByDescending { it.puntos }

    // Lo que enseña la pantalla: los ordenados cuyo alias contiene lo buscado.
    // ignoreCase = true → "PA" encuentra a "Paco". Si la búsqueda está vacía, contains("")
    // es siempre true, así que salen todos.
    val clasificacion: List<Participante>
        get() = ordenados.filter { it.alias.contains(busqueda.trim(), ignoreCase = true) }

    // El puesto se calcula sobre la lista COMPLETA: si buscas "Javi", debe salir
    // en su puesto de verdad (p. ej. el 9º) y no el 1º por ser el único que aparece.
    fun posicion(participante: Participante): Int = ordenados.indexOf(participante) + 1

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
