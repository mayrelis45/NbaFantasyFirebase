package com.example.nbafantasy.componentes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.nbafantasy.R
import com.example.nbafantasy.modelo.Artista

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun PantallaDetalle(
    artista: Artista,
    esPropietario: Boolean,
    onEditarClick: () -> Unit,
    onVolverClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        GlideImage(
            model = artista.urlImagen.ifEmpty { R.drawable.ic_launcher_foreground },
            contentDescription = artista.nombre,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(160.dp).clip(CircleShape)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = artista.nombre, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Género: ${artista.genero}", fontSize = 18.sp)
        Text(text = "Edad: ${artista.edad} años", fontSize = 18.sp)
        Text(text = "Streams totales: ${artista.numeroStreams}", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)

        Spacer(modifier = Modifier.height(28.dp))

        if (esPropietario) {
            Button(onClick = onEditarClick, modifier = Modifier.fillMaxWidth()) {
                Text("Editar Artista")
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedButton(onClick = onVolverClick, modifier = Modifier.fillMaxWidth()) {
            Text("Volver")
        }
    }
}
