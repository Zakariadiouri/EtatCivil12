package com.morocco.etatcivil.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class Demande(
    @DocumentId val id: String = "",
    val nom: String = "",
    val prenom: String = "",
    val dateNaissance: String = "",
    val lieuNaissance: String = "",
    val nomPere: String = "",
    val nomMere: String = "",
    val copies: Int = 1,
    val cinImage: String = "",
    val cinNumber: String = "",
    val statut: String = StatutDemande.EN_ATTENTE,
    val userId: String = "",
    val userEmail: String = "",
    @ServerTimestamp val dateDemande: Timestamp? = null,
    val dateTraitement: Timestamp? = null,
    val commentaireAdmin: String = ""
)

object StatutDemande {
    const val EN_ATTENTE = "en_attente"
    const val EN_COURS = "en_cours"
    const val VALIDEE = "validee"
    const val REJETEE = "rejetee"

    fun getLabel(statut: String): String = when (statut) {
        EN_ATTENTE -> "En attente"
        EN_COURS -> "En cours de traitement"
        VALIDEE -> "Validée"
        REJETEE -> "Rejetée"
        else -> "Inconnu"
    }
}
