package org.elcampico.porradam.ui.components

import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.elcampico.porradam.ui.theme.Amarillo
import org.elcampico.porradam.ui.theme.Marcador
import org.elcampico.porradam.ui.theme.Noche

// Un botón de filtro. FilterChip es como un botón con un "selected":
// si está elegido se pinta en amarillo. No guarda nada; avisa con onClick.
@Composable
fun ChipFiltro(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = seleccionado,
        onClick = onClick,
        label = { Text(texto) },
        modifier = modifier,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Noche.copy(alpha = 0.8f),
            labelColor = Color.White,
            selectedContainerColor = Amarillo,
            selectedLabelColor = Marcador
        )
    )
}
