package com.example.nbafantasy.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.nbafantasy.componentes.ArtistaLista
import com.example.nbafantasy.componentes.PantallaAnyadir
import com.example.nbafantasy.componentes.PantallaDetalle
import com.example.nbafantasy.shared.FormularioViewModel
import com.example.nbafantasy.shared.ListaViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun GrafoNavegacion(onCerrarSesion: () -> Unit) {
    val backStack = remember { mutableStateListOf<Any>(Rutas.PantallaLista) }
    val listaViewModel: ListaViewModel = viewModel()
    val formViewModel: FormularioViewModel = viewModel()
    val usuarioActualId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<Rutas.PantallaLista> {
                ArtistaLista(
                    artistas = listaViewModel.artistas,
                    generoFiltro = listaViewModel.generoFiltro,
                    modoBorrado = listaViewModel.modoBorrado,
                    seleccionados = listaViewModel.seleccionados,
                    onFiltroChange = { listaViewModel.cambiarFiltro(it) },
                    onAlternarModoBorrado = { listaViewModel.alternarModoBorrado(it) },
                    onToggleSeleccion = { artista, marcado -> listaViewModel.toggleSeleccion(artista, marcado) },
                    onConfirmarBorrado = { listaViewModel.eliminarSeleccionados() },
                    onArtistaClick = { artista -> backStack.add(Rutas.PantallaDetalle(artista)) },
                    onAnyadirClick = {
                        formViewModel.limpiarFormulario()
                        backStack.add(Rutas.PantallaAnyadir)
                    },
                    onCerrarSesion = onCerrarSesion
                )
            }

            entry<Rutas.PantallaAnyadir> {
                PantallaAnyadir(
                    esEdicion = formViewModel.idEdicion.isNotEmpty(),
                    nombre = formViewModel.nombre,
                    genero = formViewModel.genero,
                    edadSlider = formViewModel.edadSlider,
                    streamsTexto = formViewModel.streamsTexto,
                    urlImagen = formViewModel.urlImagen,
                    onNombreChange = { formViewModel.nombre = it },
                    onGeneroChange = { formViewModel.genero = it },
                    onEdadChange = { formViewModel.edadSlider = it },
                    onStreamsChange = { formViewModel.streamsTexto = it },
                    onUrlImagenChange = { formViewModel.urlImagen = it },
                    onGuardarClick = {
                        formViewModel.guardarArtista()
                        if (backStack.size > 1) backStack.removeLastOrNull()
                    },
                    onCancelarClick = {
                        if (backStack.size > 1) backStack.removeLastOrNull()
                    }
                )
            }

            entry<Rutas.PantallaDetalle> { ruta ->
                val artistaActual = listaViewModel.artistas.find { it.id == ruta.artista.id } ?: ruta.artista
                PantallaDetalle(
                    artista = artistaActual,
                    esPropietario = artistaActual.creadorId == usuarioActualId,
                    onEditarClick = {
                        formViewModel.cargarParaEditar(artistaActual)
                        backStack.add(Rutas.PantallaAnyadir)
                    },
                    onVolverClick = {
                        if (backStack.size > 1) backStack.removeLastOrNull()
                    }
                )
            }
        }
    )
}
