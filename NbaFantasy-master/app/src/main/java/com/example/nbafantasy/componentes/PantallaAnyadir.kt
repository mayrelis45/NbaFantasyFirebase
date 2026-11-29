package com.example.nbafantasy.componentes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PantallaAnyadir(
    esEdicion: Boolean,
    nombre: String,
    genero: String,
    edadSlider: Float,
    streamsTexto: String,
    urlImagen: String,
    onNombreChange: (String) -> Unit,
    onGeneroChange: (String) -> Unit,
    onEdadChange: (Float) -> Unit,
    onStreamsChange: (String) -> Unit,
    onUrlImagenChange: (String) -> Unit,
    onGuardarClick: () -> Unit,
    onCancelarClick: () -> Unit
) {
    val generos = listOf("Pop", "Reggaeton", "R&B")

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (esEdicion) "Editar Artista" else "Nuevo Artista",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(value = nombre, onValueChange = onNombreChange, label = { Text("Nombre del artista") }, modifier = Modifier.fillMaxWidth())

        Text("Género musical:", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            generos.forEach { opcion ->
                FilterChip(selected = genero == opcion, onClick = { onGeneroChange(opcion) }, label = { Text(opcion) })
            }
        }

        Text("Edad: ${edadSlider.toInt()} años", fontWeight = FontWeight.SemiBold)
        Slider(value = edadSlider, onValueChange = onEdadChange, valueRange = 18f..65f)

        OutlinedTextField(value = streamsTexto, onValueChange = onStreamsChange, label = { Text("Número de Streams") }, modifier = Modifier.fillMaxWidth())

        OutlinedTextField(value = urlImagen, onValueChange = onUrlImagenChange, label = { Text("URL de la imagen") }, modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(onClick = onCancelarClick) { Text("Cancelar") }
            Button(onClick = onGuardarClick, enabled = nombre.isNotBlank()) {
                Text(if (esEdicion) "Guardar Cambios" else "Guardar y Volver")
            }
        }
    }
}
