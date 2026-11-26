package org.elcampico.porradam.ui.jornada

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import org.elcampico.porradam.data.LectorJson
import org.elcampico.porradam.data.model.Marcador
import org.elcampico.porradam.data.model.Partido
import org.elcampico.porradam.domain.calcularPuntos

// Las tres opciones del filtro por estado
enum class FiltroEstado { TODOS, PENDIENTES, JUGADOS }

// Como ContadorViewModel: el estado vive FUERA de Compose.
// - Si estuviera en un remember dentro de la pantalla, se perdería al girar el móvil
//   (la Activity se destruye y se vuelve a crear).
// - El ViewModel NO se destruye al girar: la pantalla nueva recibe el mismo ViewModel
//   con los mismos datos. Por eso el JSON se lee una sola vez (en init).
//
// Es AndroidViewModel (y no ViewModel) porque recibe la Application, que es un Context,
// y sin Context no se puede abrir la carpeta assets. viewModel() se lo pasa solo.
class JornadaViewModel(application: Application) : AndroidViewModel(application) {

    // Todos los partidos leídos del JSON. mutableStateOf: cuando cambia, Compose repinta.
    var partidos by mutableStateOf<List<Partido>>(emptyList())
        private set                 // la pantalla lo lee, pero solo el ViewModel lo cambia

    // Lo que se ve en los selectores (id del partido → marcador)
    var pronosticos by mutableStateOf<Map<String, Marcador>>(emptyMap())
        private set

    // Lo último que se guardó con el botón (null si aún no se ha guardado)
    var guardados by mutableStateOf<Map<String, Marcador>?>(null)
        private set

    // ---------- Filtros ----------
    // Los filtros también son estado: qué jornada y qué estado ha elegido el usuario.
    // Van ANTES del init porque Kotlin inicializa las propiedades en el orden en que se escriben;
    // si estuvieran después, pisarían lo que el init les asigna.
    var jornadaElegida by mutableStateOf(1)
        private set

    var filtroEstado by mutableStateOf(FiltroEstado.TODOS)
        private set

    // init se ejecuta una vez, al crear el ViewModel
    init {
        partidos = LectorJson.leerPartidos(application)
        pronosticos = partidos.associate { it.id to Marcador() }
        jornadaElegida = jornadaActual          // al entrar se ve la jornada que toca
    }

    // La jornada "actual" es la primera que tiene algún partido sin jugar
    val jornadaActual: Int
        get() = partidos.firstOrNull { !it.jugado }?.jornada ?: partidos.maxOfOrNull { it.jornada } ?: 1

    // Fecha del primer partido sin jugar de la jornada elegida (null si ya se jugó entera)
    val cierre: String?
        get() = partidos.firstOrNull { it.jornada == jornadaElegida && !it.jugado }?.fecha

    // Las jornadas que existen, para pintar un chip por cada una: [1, 2, 3]
    val jornadas: List<Int>
        get() = partidos.map { it.jornada }.distinct().sorted()

    // CÓMO FUNCIONA EL FILTRO:
    // - La lista original (partidos) NO se toca nunca al filtrar: así, al cambiar de filtro,
    //   los partidos "ocultos" vuelven a aparecer.
    // - partidosFiltrados es un getter: cada vez que la pantalla lo lee, se calcula de nuevo
    //   con filter. Como dentro lee partidos, jornadaElegida y filtroEstado (los tres son
    //   mutableStateOf), Compose sabe que si cambia CUALQUIERA de ellos debe repintar la lista.
    // - Los dos filtros se combinan: primero por jornada y luego por estado.
    val partidosFiltrados: List<Partido>
        get() = partidos
            .filter { it.jornada == jornadaElegida }
            .filter {
                when (filtroEstado) {
                    FiltroEstado.TODOS -> true
                    FiltroEstado.PENDIENTES -> !it.jugado
                    FiltroEstado.JUGADOS -> it.jugado
                }
            }

    fun elegirJornada(jornada: Int) {
        jornadaElegida = jornada
    }

    fun elegirEstado(estado: FiltroEstado) {
        filtroEstado = estado
    }

    // Puntos: se reutiliza la regla del dominio con los partidos jugados que tienen porra guardada.
    // Es un getter: se recalcula cada vez que se lee, así que siempre está al día.
    val puntos: Int
        get() {
            val porra = guardados ?: return 0
            return partidos
                .filter { it.resultado != null && it.id in porra }
                .sumOf { calcularPuntos(it.resultado!!, porra.getValue(it.id)) }
        }

    val estaGuardado: Boolean
        get() = guardados == pronosticos

    fun cambiar(idPartido: String, marcador: Marcador) {
        pronosticos = pronosticos + (idPartido to marcador)
    }

    fun guardar() {
        guardados = pronosticos
    }

    // ---------- Editar y borrar ----------
    // Los cambios se hacen en memoria: duran mientras la app está abierta y sobreviven al giro,
    // pero NO se escriben en el JSON (los ficheros de assets son de solo lectura).
    //
    // Nunca modificamos la lista: creamos una NUEVA y la asignamos. Al asignar,
    // mutableStateOf detecta el cambio y Compose repinta la LazyColumn.

    // El partido cuyo resultado se está editando (null = no hay diálogo abierto).
    // Vive aquí y no en la pantalla para que el diálogo siga abierto al girar el móvil.
    var editando by mutableStateOf<Partido?>(null)
        private set

    fun empezarEdicion(partido: Partido) {
        editando = partido
    }

    fun cancelarEdicion() {
        editando = null
    }

    // map: recorre la lista y devuelve otra igual, pero con ESE partido cambiado.
    // copy() crea un Partido nuevo con todo igual salvo el resultado. null = "sin jugar".
    fun ponerResultado(idPartido: String, resultado: Marcador?) {
        partidos = partidos.map { if (it.id == idPartido) it.copy(resultado = resultado) else it }
        editando = null
    }

    // filter: se queda con todos los partidos MENOS el borrado.
    // También quitamos su pronóstico para no dejar datos huérfanos.
    fun borrar(partido: Partido) {
        partidos = partidos.filter { it.id != partido.id }
        pronosticos = pronosticos - partido.id
        guardados = guardados?.minus(partido.id)
    }
}
