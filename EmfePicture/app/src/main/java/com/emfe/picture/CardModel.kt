package com.emfe.picture

/**
 * Representa una "tarjeta" (imagen o archivo subido).
 * Se guarda como documento en Firestore, colección "cards".
 */
data class CardModel(
    var id: String = "",              // id del documento en Firestore
    var ownerUid: String = "",        // uid del usuario que la subió (Firebase Auth)
    var ownerUsername: String = "",   // nombre visible del dueño
    var fileName: String = "",        // nombre original del archivo
    var fileUrl: String = "",         // URL de descarga en Firebase Storage
    var storagePath: String = "",     // ruta dentro de Storage (para poder borrarlo)
    var timestamp: Long = 0L
)
