package org.elcampico.porradam.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.elcampico.porradam.R
import org.elcampico.porradam.ui.theme.Noche

// Las pantallas de la app. Un enum en vez de Strings sueltos: así no hay erratas.
enum class Pantalla { BIENVENIDA, JORNADA, CLASIFICACION }

// EXTRA (NavigationBar es del Tema 3). No guarda nada: recibe qué pantalla está
// seleccionada y avisa con onSeleccionar. El estado vive en MainActivity.
@Composable
fun BarraInferior(seleccionada: Pantalla, onSeleccionar: (Pantalla) -> Unit) {
    NavigationBar(containerColor = Noche) {
        NavigationBarItem(
            selected = seleccionada == Pantalla.JORNADA,
            onClick = { onSeleccionar(Pantalla.JORNADA) },
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_jornada)) }
        )
        NavigationBarItem(
            selected = false,
            onClick = { },
            enabled = false,        // Resultados llega en el Tema 3
            icon = { Icon(Icons.Default.List, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_resultados)) }
        )
        NavigationBarItem(
            selected = seleccionada == Pantalla.CLASIFICACION,
            onClick = { onSeleccionar(Pantalla.CLASIFICACION) },
            icon = { Icon(Icons.Default.Star, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_clasificacion)) }
        )
    }
}
