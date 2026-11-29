

package com.example.nbafantasy.shared

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.nbafantasy.modelo.Artista
import com.example.nbafantasy.modelo.FirebaseRepository
import com.google.firebase.auth.FirebaseAuth

class FormularioViewModel : ViewModel() {
    private val repository = FirebaseRepository()
    private val auth = FirebaseAuth.getInstance()

    var idEdicion by mutableStateOf("")
    var nombre by mutableStateOf("")
    var genero by mutableStateOf("Pop")
    var edadSlider by mutableFloatStateOf(25f)
    var streamsTexto by mutableStateOf("500000000")
    var urlImagen by mutableStateOf("https://wikimedia.org")

    fun cargarParaEditar(artista: Artista) {
        idEdicion = artista.id
        nombre = artista.nombre
        genero = artista.genero
        edadSlider = artista.edad.toFloat()
        streamsTexto = artista.numeroStreams.toString()
        urlImagen = artista.urlImagen
    }

    fun limpiarFormulario() {
        idEdicion = ""
        nombre = ""
        genero = "Pop"
        edadSlider = 25f
        streamsTexto = "500000000"
        urlImagen = "https://wikimedia.org"
    }

    fun guardarArtista() {
        val usuarioActual = auth.currentUser?.uid ?: "anonimo"
        val streamsNum = streamsTexto.toIntOrNull() ?: 0

        if (idEdicion.isEmpty()) {
            val nuevo = Artista(
                nombre = nombre,
                edad = edadSlider.toInt(),
                genero = genero,
                numeroStreams = streamsNum,
                urlImagen = urlImagen,
                creadorId = usuarioActual
            )
            repository.anyadirArtista(nuevo)
        } else {
            val editado = Artista(
                id = idEdicion,
                nombre = nombre,
                edad = edadSlider.toInt(),
                genero = genero,
                numeroStreams = streamsNum,
                urlImagen = urlImagen,
                creadorId = usuarioActual
            )
            repository.actualizarArtista(editado)
        }
    }
}
