package com.morocco.etatcivil.model

import com.google.firebase.Timestamp

data class User(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val phoneNumber: String = "",
    val isAdmin: Boolean = false,
    val createdAt: Timestamp? = null
)
