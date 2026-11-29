package com.example.nbafantasy.modelo


import com.google.firebase.firestore.FirebaseFirestore

class FirebaseRepository {
    private val db = FirebaseFirestore.getInstance()
    private val coleccionArtistas = db.collection("artistas")

    fun escucharArtistas(onCambio: (List<Artista>) -> Unit) {
        coleccionArtistas.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            val lista = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Artista::class.java)?.copy(id = doc.id)
            }
            onCambio(lista)
        }
    }

    fun anyadirArtista(artista: Artista) {
        coleccionArtistas.add(artista)
    }

    fun actualizarArtista(artista: Artista) {
        if (artista.id.isNotEmpty()) {
            coleccionArtistas.document(artista.id).set(artista)
        }
    }

    fun eliminarArtistas(artistas: List<Artista>) {
        artistas.forEach { artista ->
            if (artista.id.isNotEmpty()) {
                coleccionArtistas.document(artista.id).delete()
            }
        }
    }
}
