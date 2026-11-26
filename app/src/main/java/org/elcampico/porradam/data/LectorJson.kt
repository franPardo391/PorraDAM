package org.elcampico.porradam.data

import android.content.Context
import org.elcampico.porradam.data.model.Equipo
import org.elcampico.porradam.data.model.Marcador
import org.elcampico.porradam.data.model.Participante
import org.elcampico.porradam.data.model.Partido
import org.json.JSONArray
import org.json.JSONObject

// Lee los ficheros JSON de app/src/main/assets y los convierte en objetos Kotlin.
//
// Es un "object" (un singleton): no guarda estado, solo agrupa funciones,
// así que no hace falta crear instancias con LectorJson().
//
// Usamos org.json porque ya viene dentro de Android: no hay que añadir ninguna librería.
object LectorJson {

    // Paso 1 (común a los dos ficheros): abrir el fichero de assets y leerlo entero como texto.
    // - context.assets da acceso a la carpeta assets/ que va metida dentro del APK.
    // - bufferedReader().use { } lee el texto y CIERRA el fichero al terminar, aunque haya un error.
    private fun leerTexto(context: Context, fichero: String): String =
        context.assets.open(fichero).bufferedReader().use { it.readText() }

    // partidos.json es un OBJETO { } con dos listas: "equipos" y "partidos".
    fun leerPartidos(context: Context): List<Partido> {
        val raiz = JSONObject(leerTexto(context, "partidos.json"))

        // Paso 2: los equipos. Los guardamos en un mapa iniciales → Equipo
        // para que cada partido pueda buscar su equipo por las iniciales ("RM", "FCB").
        val equiposJson = raiz.getJSONArray("equipos")
        val equipos = mutableMapOf<String, Equipo>()
        for (i in 0 until equiposJson.length()) {
            val e = equiposJson.getJSONObject(i)
            val equipo = Equipo(
                nombre = e.getString("nombre"),
                iniciales = e.getString("iniciales"),
                // El color viene como texto hexadecimal ("FFA50044") y el modelo lo quiere como Long
                color = e.getString("color").toLong(16)
            )
            equipos[equipo.iniciales] = equipo
        }

        // Paso 3: los partidos. Recorremos el JSONArray con un for, igual que una lista normal.
        val partidosJson = raiz.getJSONArray("partidos")
        val partidos = mutableListOf<Partido>()
        for (i in 0 until partidosJson.length()) {
            val p = partidosJson.getJSONObject(i)
            partidos.add(
                Partido(
                    id = p.getString("id"),
                    jornada = p.getInt("jornada"),
                    fecha = p.getString("fecha"),
                    local = equipos.getValue(p.getString("local")),
                    visitante = equipos.getValue(p.getString("visitante")),
                    // "resultado" puede ser null en el JSON (partido sin jugar): hay que comprobarlo
                    // con isNull antes de leerlo, o getJSONObject lanzaría una excepción.
                    resultado = if (p.isNull("resultado")) null else leerMarcador(p.getJSONObject("resultado"))
                )
            )
        }
        return partidos
    }

    private fun leerMarcador(m: JSONObject) = Marcador(
        local = m.getInt("local"),
        visitante = m.getInt("visitante")
    )

    // participantes.json es directamente una LISTA [ ], por eso empezamos con JSONArray.
    fun leerParticipantes(context: Context): List<Participante> {
        val lista = JSONArray(leerTexto(context, "participantes.json"))
        val participantes = mutableListOf<Participante>()
        for (i in 0 until lista.length()) {
            val p = lista.getJSONObject(i)
            participantes.add(
                Participante(
                    id = p.getString("id"),
                    alias = p.getString("alias"),
                    grupo = p.getString("grupo"),
                    puntos = p.getInt("puntos")
                )
            )
        }
        return participantes
    }
}
