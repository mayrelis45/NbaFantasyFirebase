package com.example.nbafantasy.navigation

import com.example.nbafantasy.modelo.Artista

sealed interface Rutas {
    data object PantallaLista : Rutas
    data object PantallaAnyadir : Rutas
    data class PantallaDetalle(val artista: Artista) : Rutas
}
