package com.morocco.etatcivil.utils

import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

object DateUtils {
    private val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRENCH)
    private val dateOnlyFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH)

    fun formatTimestamp(timestamp: Timestamp): String =
        formatter.format(timestamp.toDate())

    fun formatDate(timestamp: Timestamp): String =
        dateOnlyFormatter.format(timestamp.toDate())
}
