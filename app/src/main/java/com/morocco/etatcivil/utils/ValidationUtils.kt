package com.morocco.etatcivil.utils

object ValidationUtils {

    fun validateLoginForm(email: String, password: String): String? {
        if (email.isBlank()) return "L'email est requis"
        if (!email.isValidEmail()) return "Email invalide"
        if (password.isBlank()) return "Le mot de passe est requis"
        if (password.length < 6) return "Mot de passe trop court (min 6 caractères)"
        return null
    }

    fun validateDemandeForm(
        nom: String, prenom: String, dateNaissance: String,
        nomPere: String, nomMere: String
    ): String? {
        if (nom.isBlank()) return "Le nom est requis"
        if (prenom.isBlank()) return "Le prénom est requis"
        if (dateNaissance.isBlank()) return "La date de naissance est requise"
        if (nomPere.isBlank()) return "Le nom du père est requis"
        if (nomMere.isBlank()) return "Le nom de la mère est requis"
        return null
    }
}
