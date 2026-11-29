package com.example.nbafantasy.shared

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.nbafantasy.modelo.Artista
import com.example.nbafantasy.modelo.FirebaseRepository

class ListaViewModel : ViewModel() {
    private val repository = FirebaseRepository()

    var artistas by mutableStateOf<List<Artista>>(emptyList())
        private set

    var generoFiltro by mutableStateOf("")
        private set

    var modoBorrado by mutableStateOf(false)
        private set

    val seleccionados = mutableStateListOf<Artista>()

    init {
        repository.escucharArtistas { nuevaLista ->
            artistas = nuevaLista
        }
    }

    fun cambiarFiltro(nuevoGenero: String) {
        generoFiltro = nuevoGenero
    }

    fun alternarModoBorrado(activo: Boolean) {
        modoBorrado = activo
        if (!activo) seleccionados.clear()
    }

    fun toggleSeleccion(artista: Artista, marcado: Boolean) {
        if (marcado) seleccionados.add(artista) else seleccionados.remove(artista)
    }

    fun eliminarSeleccionados() {
        repository.eliminarArtistas(seleccionados.toList())
        seleccionados.clear()
        modoBorrado = false
    }
}
