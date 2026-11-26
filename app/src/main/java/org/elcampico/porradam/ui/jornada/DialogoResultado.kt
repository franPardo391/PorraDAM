package org.elcampico.porradam.ui.jornada

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.elcampico.porradam.R
import org.elcampico.porradam.data.model.Marcador
import org.elcampico.porradam.data.model.Partido
import org.elcampico.porradam.ui.components.MarcadorSelector
import org.elcampico.porradam.ui.theme.Noche

// Diálogo para poner el resultado real de un partido. Reutiliza MarcadorSelector.
// (Va en su propio fichero porque en PantallaJornada "Marcador" ya es el color del tema.)
@Composable
fun DialogoResultado(
    partido: Partido,
    onGuardar: (Marcador?) -> Unit,      // null = dejar el partido sin jugar
    onCancelar: () -> Unit
) {
    // El marcador que se va escribiendo es un "borrador" que solo importa mientras el diálogo
    // está abierto, así que basta con remember. El dato de verdad se guarda en el
    // ViewModel al pulsar Guardar.
    var marcador by remember { mutableStateOf(partido.resultado ?: Marcador()) }

    AlertDialog(
        onDismissRequest = onCancelar,               // tocar fuera del diálogo = cancelar
        containerColor = Noche,
        title = {
            Text(stringResource(R.string.dialogo_resultado_titulo), color = Color.White)
        },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(partido.local.iniciales, style = MaterialTheme.typography.titleLarge, color = Color.White)
                MarcadorSelector(
                    goles = marcador.local,
                    onSumar = { marcador = marcador.copy(local = marcador.local + 1) },
                    onRestar = { marcador = marcador.copy(local = marcador.local - 1) },
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                MarcadorSelector(
                    goles = marcador.visitante,
                    onSumar = { marcador = marcador.copy(visitante = marcador.visitante + 1) },
                    onRestar = { marcador = marcador.copy(visitante = marcador.visitante - 1) },
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Text(partido.visitante.iniciales, style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
        },
        confirmButton = {
            TextButton(onClick = { onGuardar(marcador) }) {
                Text(stringResource(R.string.dialogo_guardar))
            }
        },
        dismissButton = {
            // Volver a dejar el partido como pendiente
            TextButton(onClick = { onGuardar(null) }) {
                Text(stringResource(R.string.dialogo_sin_jugar))
            }
        }
    )
}
