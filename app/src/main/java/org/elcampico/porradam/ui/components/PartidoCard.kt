package org.elcampico.porradam.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.elcampico.porradam.R
import org.elcampico.porradam.data.JornadaDePrueba
import org.elcampico.porradam.data.model.Equipo
import org.elcampico.porradam.data.model.Marcador
import org.elcampico.porradam.data.model.Partido
import org.elcampico.porradam.ui.theme.Amarillo
import org.elcampico.porradam.ui.theme.Noche
import org.elcampico.porradam.ui.theme.PorraDamTheme
import org.elcampico.porradam.ui.theme.TextoSuave

// Un partido como un marcador de estadio: local · dígitos · visitante.
@Composable
fun PartidoCard(
    partido: Partido,
    pronostico: Marcador,
    onCambiar: (Marcador) -> Unit,
    onEditar: () -> Unit,
    onBorrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Noche.copy(alpha = 0.92f))
    ) {
        // Línea de arriba: jornada y fecha, el resultado real si ya se jugó, editar y borrar.
        // La tarjeta no borra ni edita nada: solo avisa (onEditar / onBorrar) y decide el ViewModel.
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.partido_info, partido.jornada, partido.fecha),
                style = MaterialTheme.typography.labelMedium,
                color = TextoSuave,
                modifier = Modifier.weight(1f)
            )
            partido.resultado?.let { real ->
                Text(
                    text = stringResource(R.string.partido_final, real.local, real.visitante),
                    style = MaterialTheme.typography.labelLarge,
                    color = Amarillo
                )
            }
            IconButton(onClick = onEditar, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.partido_editar), tint = TextoSuave, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onBorrar, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.partido_borrar), tint = TextoSuave, modifier = Modifier.size(18.dp))
            }
        }
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ColumnaEquipo(partido.local, Modifier.weight(1f))
            MarcadorSelector(
                goles = pronostico.local,
                onSumar = { onCambiar(pronostico.copy(local = pronostico.local + 1)) },
                onRestar = { onCambiar(pronostico.copy(local = pronostico.local - 1)) }
            )
            Text(
                text = ":",
                modifier = Modifier.padding(horizontal = 6.dp),
                style = MaterialTheme.typography.displayLarge,
                color = Amarillo
            )
            MarcadorSelector(
                goles = pronostico.visitante,
                onSumar = { onCambiar(pronostico.copy(visitante = pronostico.visitante + 1)) },
                onRestar = { onCambiar(pronostico.copy(visitante = pronostico.visitante - 1)) }
            )
            ColumnaEquipo(partido.visitante, Modifier.weight(1f))
        }
    }
}

// La «fila de un equipo» que se repite dos veces en cada partido (paso 1 del MP.2)
@Composable
private fun ColumnaEquipo(equipo: Equipo, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        EscudoEquipo(equipo)
        Text(
            text = equipo.nombre,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Preview
@Composable
private fun PartidoCardPreview() {
    PorraDamTheme {
        PartidoCard(JornadaDePrueba.partidos[0], Marcador(2, 1), onCambiar = {}, onEditar = {}, onBorrar = {})
    }
}
