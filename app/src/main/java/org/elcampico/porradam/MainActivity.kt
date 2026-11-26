package org.elcampico.porradam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import org.elcampico.porradam.ui.bienvenida.PantallaBienvenida
import org.elcampico.porradam.ui.clasificacion.PantallaClasificacion
import org.elcampico.porradam.ui.components.Pantalla
import org.elcampico.porradam.ui.jornada.PantallaJornada
import org.elcampico.porradam.ui.theme.PorraDamTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PorraDamTheme {
                // Cambio de pantalla muy simple; la navegación de verdad llega en el Tema 3.
                // rememberSaveable: al girar el móvil se sigue en la misma pantalla.
                var pantalla by rememberSaveable { mutableStateOf(Pantalla.BIENVENIDA) }
                when (pantalla) {
                    Pantalla.BIENVENIDA -> PantallaBienvenida(onEntrar = { pantalla = Pantalla.JORNADA })
                    Pantalla.JORNADA -> PantallaJornada(onNavegar = { pantalla = it })
                    Pantalla.CLASIFICACION -> PantallaClasificacion(onNavegar = { pantalla = it })
                }
            }
        }
    }
}
