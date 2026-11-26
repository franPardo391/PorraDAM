package org.elcampico.porradam.ui.clasificacion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.elcampico.porradam.R
import org.elcampico.porradam.data.JornadaDePrueba
import org.elcampico.porradam.data.model.Participante
import org.elcampico.porradam.ui.components.BarraInferior
import org.elcampico.porradam.ui.components.FondoEstadio
import org.elcampico.porradam.ui.components.Pantalla
import org.elcampico.porradam.ui.theme.Amarillo
import org.elcampico.porradam.ui.theme.Marcador
import org.elcampico.porradam.ui.theme.Noche
import org.elcampico.porradam.ui.theme.PorraDamTheme
import org.elcampico.porradam.ui.theme.TextoSuave

@Composable
fun PantallaClasificacion(
    onNavegar: (Pantalla) -> Unit,
    modifier: Modifier = Modifier,
    vm: ClasificacionViewModel = viewModel()
) {
    Box(modifier.fillMaxSize()) {
        FondoEstadio(
            scrim = Brush.verticalGradient(
                listOf(Color.Black.copy(alpha = 0.2f), Noche.copy(alpha = 0.85f))
            )
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = { Cabecera() },
            bottomBar = { BarraInferior(seleccionada = Pantalla.CLASIFICACION, onSeleccionar = onNavegar) }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // itemsIndexed es como items pero además da la posición (0, 1, 2…),
                // que usamos para pintar el puesto en la clasificación.
                itemsIndexed(vm.clasificacion, key = { _, p -> p.id }) { indice, participante ->
                    FilaParticipante(posicion = indice + 1, participante = participante)
                }
            }
        }
    }
}

@Composable
private fun Cabecera() {
    Column(
        modifier = Modifier
            .statusBarsPadding()
            .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 12.dp)
    ) {
        Text(
            text = stringResource(R.string.jornada_barra).uppercase(),
            style = MaterialTheme.typography.titleLarge,
            letterSpacing = 3.sp,
            color = Color.White.copy(alpha = 0.85f)
        )
        Text(
            text = stringResource(R.string.clasificacion_titulo),
            style = MaterialTheme.typography.displayMedium,
            color = Color.White,
            modifier = Modifier.padding(top = 6.dp)
        )
        Text(
            text = stringResource(R.string.clasificacion_subtitulo),
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

// Una fila de la clasificación: puesto · alias y grupo · puntos
@Composable
private fun FilaParticipante(
    posicion: Int,
    participante: Participante,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Noche.copy(alpha = 0.92f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$posicion",
                style = MaterialTheme.typography.displayMedium,
                fontSize = 30.sp,
                color = Amarillo,
                modifier = Modifier.width(44.dp)
            )
            Column(Modifier.weight(1f)) {
                Text(participante.alias, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(participante.grupo, style = MaterialTheme.typography.labelMedium, color = TextoSuave)
            }
            Text(
                text = stringResource(R.string.jornada_puntos, participante.puntos),
                style = MaterialTheme.typography.labelLarge,
                color = Marcador,
                modifier = Modifier
                    .background(Amarillo, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Preview
@Composable
private fun FilaParticipantePreview() {
    PorraDamTheme { FilaParticipante(1, JornadaDePrueba.participantes[0]) }
}
