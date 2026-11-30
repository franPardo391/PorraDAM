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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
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
            topBar = {
                Column {
                    Cabecera()
                    Buscador(texto = vm.busqueda, onCambio = vm::cambiarBusqueda)
                }
            },
            bottomBar = { BarraInferior(seleccionada = Pantalla.CLASIFICACION, onSeleccionar = onNavegar) }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (vm.clasificacion.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.sin_participantes),
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White,
                            modifier = Modifier.padding(top = 24.dp)
                        )
                    }
                }
                // Recorremos la lista ya filtrada. El puesto lo da el ViewModel
                // (no el índice de esta lista, que cambia al filtrar).
                items(vm.clasificacion, key = { it.id }) { participante ->
                    FilaParticipante(
                        posicion = vm.posicion(participante),
                        participante = participante,
                        onEditar = { vm.empezarEdicion(participante) },
                        onBorrar = { vm.borrar(participante) }
                    )
                }
            }
        }

        // Igual que en Jornada: el diálogo aparece mientras el ViewModel tenga a alguien en edición
        vm.editando?.let { participante ->
            DialogoParticipante(
                participante = participante,
                onGuardar = { alias, puntos -> vm.guardarCambios(participante.id, alias, puntos) },
                onCancelar = vm::cancelarEdicion
            )
        }
    }
}

// Diálogo para cambiar el alias y los puntos de un participante
@Composable
private fun DialogoParticipante(
    participante: Participante,
    onGuardar: (alias: String, puntos: Int) -> Unit,
    onCancelar: () -> Unit
) {
    // Borradores del formulario: un TextField siempre trabaja con String,
    // por eso los puntos también se guardan como texto mientras se escriben.
    // rememberSaveable: si se gira el móvil con el diálogo abierto, no se pierde lo escrito.
    var alias by rememberSaveable { mutableStateOf(participante.alias) }
    var puntosTexto by rememberSaveable { mutableStateOf(participante.puntos.toString()) }

    // toIntOrNull devuelve null si lo escrito no es un número ("", "abc"…).
    // Así podemos desactivar el botón Guardar en vez de que la app falle.
    val puntos = puntosTexto.toIntOrNull()
    val valido = alias.isNotBlank() && puntos != null && puntos >= 0

    AlertDialog(
        onDismissRequest = onCancelar,
        containerColor = Noche,
        title = { Text(stringResource(R.string.dialogo_participante_titulo), color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = alias,
                    onValueChange = { alias = it },
                    label = { Text(stringResource(R.string.dialogo_alias)) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = puntosTexto,
                    onValueChange = { puntosTexto = it },
                    label = { Text(stringResource(R.string.dialogo_puntos)) },
                    singleLine = true,
                    // Teclado numérico. Solo es una ayuda: lo que manda es la comprobación de "valido".
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onGuardar(alias.trim(), puntos!!) }, enabled = valido) {
                Text(stringResource(R.string.dialogo_guardar))
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text(stringResource(R.string.dialogo_cancelar))
            }
        }
    )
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

// El buscador. Mismo estilo que los campos de Bienvenida.
// No guarda el texto: lo recibe del ViewModel y avisa de cada letra con onCambio.
@Composable
private fun Buscador(texto: String, onCambio: (String) -> Unit) {
    OutlinedTextField(
        value = texto,
        onValueChange = onCambio,
        placeholder = { Text(stringResource(R.string.buscar_alias), color = TextoSuave) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextoSuave) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedContainerColor = Noche.copy(alpha = 0.8f),
            unfocusedContainerColor = Noche.copy(alpha = 0.8f),
            focusedBorderColor = Amarillo,
            unfocusedBorderColor = TextoSuave.copy(alpha = 0.5f),
            cursorColor = Amarillo
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 14.dp, bottom = 8.dp)
    )
}

// Una fila de la clasificación: puesto · alias y grupo · puntos
@Composable
private fun FilaParticipante(
    posicion: Int,
    participante: Participante,
    onEditar: () -> Unit,
    onBorrar: () -> Unit,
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
            IconButton(onClick = onEditar) {
                Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.participante_editar), tint = TextoSuave)
            }
            IconButton(onClick = onBorrar) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.participante_borrar), tint = TextoSuave)
            }
        }
    }
}

@Preview
@Composable
private fun FilaParticipantePreview() {
    PorraDamTheme { FilaParticipante(1, JornadaDePrueba.participantes[0], onEditar = {}, onBorrar = {}) }
}
