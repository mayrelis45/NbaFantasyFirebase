package com.example.nbafantasy.componentes

import android.Manifest
import android.content.pm.PackageManager
import android.telephony.SmsManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.nbafantasy.R
import com.example.nbafantasy.modelo.Artista
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalGlideComposeApi::class)
@Composable
fun ArtistaLista(
    artistas: List<Artista>,
    generoFiltro: String,
    modoBorrado: Boolean,
    seleccionados: List<Artista>,
    onFiltroChange: (String) -> Unit,
    onAlternarModoBorrado: (Boolean) -> Unit,
    onToggleSeleccion: (Artista, Boolean) -> Unit,
    onConfirmarBorrado: () -> Unit,
    onArtistaClick: (Artista) -> Unit,
    onAnyadirClick: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val context = LocalContext.current
    val textFieldState = rememberTextFieldState()
    val searchBarState = rememberSearchBarState()
    val scope = rememberCoroutineScope()

    var mostrarDialogoBorrar by remember { mutableStateOf(false) }
    var mostrarDialogoSms by remember { mutableStateOf(false) }
    var telefonoSms by remember { mutableStateOf("") }


    val permisoSmsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) mostrarDialogoSms = true
        else Toast.makeText(context, "Permiso de SMS denegado", Toast.LENGTH_SHORT).show()
    }

    val artistasFiltrados = if (generoFiltro.isEmpty()) artistas
    else artistas.filter { it.genero.equals(generoFiltro, ignoreCase = true) }

    val generosUnicos = listOf("Pop", "Reggaeton", "R&B")

    Scaffold(
        floatingActionButton = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ExtendedFloatingActionButton(
                    onClick = { if (!modoBorrado) onAnyadirClick() },
                    containerColor = if (modoBorrado) Color.Gray else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(painter = painterResource(id = R.drawable.ic_anadir), contentDescription = "Añadir")
                    Spacer(Modifier.width(8.dp))
                    Text("Add")
                }

                ExtendedFloatingActionButton(
                    onClick = {
                        if (!modoBorrado) onAlternarModoBorrado(true)
                        else if (seleccionados.isNotEmpty()) mostrarDialogoBorrar = true
                        else onAlternarModoBorrado(false)
                    }
                ) {
                    Icon(painter = painterResource(id = R.drawable.ic_borrar), contentDescription = "Borrar")
                    Spacer(Modifier.width(8.dp))
                    Text("Delete")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Lista Musical", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
                        if (ok) mostrarDialogoSms = true else permisoSmsLauncher.launch(Manifest.permission.SEND_SMS)
                    }) { Text("Enviar SMS") }
                    OutlinedButton(onClick = onCerrarSesion) { Text("Salir") }
                }
            }
            val inputField = @Composable {
                SearchBarDefaults.InputField(
                    textFieldState = textFieldState,
                    searchBarState = searchBarState,
                    onSearch = {
                        onFiltroChange(textFieldState.text.toString())
                        scope.launch { searchBarState.animateToCollapsed() }
                    },
                    placeholder = { Text("Busca artistas por género...") },
                    leadingIcon = { Icon(painter = painterResource(id = R.drawable.baseline_search_24), contentDescription = "Buscar") }
                )
            }

            SearchBar(state = searchBarState, inputField = inputField, modifier = Modifier.fillMaxWidth())

            ExpandedFullScreenSearchBar(state = searchBarState, inputField = inputField) {
                val sugerencias = generosUnicos.filter { it.startsWith(textFieldState.text.toString(), ignoreCase = true) }
                Column(modifier = Modifier.padding(16.dp)) {
                    sugerencias.forEach { genero ->
                        Text(
                            text = genero,
                            fontSize = 18.sp,
                            modifier = Modifier.fillMaxWidth().clickable {
                                onFiltroChange(genero)
                                scope.launch { searchBarState.animateToCollapsed() }
                            }.padding(vertical = 12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (artistasFiltrados.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay artistas todavía. Pulsa + Add para crear uno.")
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(artistasFiltrados) { artista ->
                        val colorFondo = when (artista.genero) {
                            "Reggaeton" -> Color.Magenta
                            "Pop" -> Color.Red
                            else -> Color.Blue
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(2.dp, Color.Black, RoundedCornerShape(12.dp))
                                .background(colorFondo)
                                .clickable { if (!modoBorrado) onArtistaClick(artista) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlideImage(
                                model = artista.urlImagen.ifEmpty { R.drawable.ic_launcher_foreground },
                                contentDescription = artista.nombre,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(70.dp).clip(CircleShape)
                            )

                            Column(
                                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = artista.nombre, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(text = "Género: ${artista.genero} • Edad: ${artista.edad}", fontSize = 14.sp, color = Color.White)
                                Text(text = "${artista.numeroStreams} Streams", fontSize = 16.sp, color = Color.White)
                            }

                            if (modoBorrado) {
                                Checkbox(
                                    checked = seleccionados.contains(artista),
                                    onCheckedChange = { marcado -> onToggleSeleccion(artista, marcado) }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (mostrarDialogoBorrar) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoBorrar = false },
                title = { Text("Confirmar borrado") },
                text = { Text("¿Seguro que quieres eliminar los artistas seleccionados?") },
                confirmButton = {
                    TextButton(onClick = { onConfirmarBorrado(); mostrarDialogoBorrar = false }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarDialogoBorrar = false }) { Text("Cancelar") }
                }
            )
        }

        if (mostrarDialogoSms) {
            val topArtista = artistas.maxByOrNull { it.numeroStreams }
            AlertDialog(
                onDismissRequest = { mostrarDialogoSms = false },
                title = { Text("Enviar SMS Ranking") },
                text = {
                    Column {
                        Text(if (topArtista != null) "Top: ${topArtista.nombre} (${topArtista.numeroStreams} streams)" else "Sin artistas")
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = telefonoSms, onValueChange = { telefonoSms = it }, label = { Text("Teléfono") })
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (topArtista != null && telefonoSms.isNotBlank()) {
                            try {
                                val smsManager = context.getSystemService(SmsManager::class.java)
                                smsManager.sendTextMessage(telefonoSms, null, "Lider: ${topArtista.nombre} (${topArtista.numeroStreams} streams)", null, null)
                                Toast.makeText(context, "SMS enviado", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error SMS: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                        mostrarDialogoSms = false
                    }) { Text("Enviar") }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarDialogoSms = false }) { Text("Cancelar") }
                }
            )
        }
    }
}
