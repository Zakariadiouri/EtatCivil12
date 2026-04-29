package com.morocco.etatcivil.utils

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import kotlin.coroutines.resume

/**
 * ML Kit OCR helper — uses Latin recognizer only (stable release).
 * Arabic text-recognition library (16.0.0-beta5) is intentionally excluded
 * due to Gradle resolution errors. Latin recognizer handles French CIN cards.
 */
object OcrHelper {

    // Use ONLY Latin recognizer — stable 16.0.1
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    /**
     * Extracts raw text from a Bitmap using ML Kit.
     */
    suspend fun extractText(bitmap: Bitmap): String? =
        suspendCancellableCoroutine { continuation ->
            val image = InputImage.fromBitmap(bitmap, 0)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    continuation.resume(visionText.text)
                }
                .addOnFailureListener { e ->
                    Timber.e(e, "OCR failed")
                    continuation.resume(null)
                }
        }

    /**
     * Parses raw OCR text from a Moroccan CIN card.
     * Extracts: CIN number, date of birth, nom, prénom, père, mère, lieu.
     */
    fun parseCinData(rawText: String): Map<String, String> {
        val result = mutableMapOf<String, String>()
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }

        // CIN number: A123456 or AB123456
        val cinRegex = Regex("[A-Z]{1,2}[0-9]{5,6}")
        cinRegex.find(rawText)?.value?.let { result["cinNumber"] = it }

        // Date of birth: DD/MM/YYYY or DD-MM-YYYY
        val dateRegex = Regex("\\d{2}[/\\-]\\d{2}[/\\-]\\d{4}")
        dateRegex.find(rawText)?.value?.let {
            result["dateNaissance"] = it.replace("-", "/")
        }

        for (i in lines.indices) {
            val line = lines[i].uppercase()
            when {
                line.startsWith("NOM") || line.contains("NOM :") -> {
                    lines.getOrNull(i + 1)?.takeIf { it.isNotBlank() && !it.contains(":") }
                        ?.let { result["nom"] = it.trim() }
                }
                line.startsWith("PRENOM") || line.contains("PRENOM :") -> {
                    lines.getOrNull(i + 1)?.takeIf { it.isNotBlank() && !it.contains(":") }
                        ?.let { result["prenom"] = it.trim() }
                }
                line.contains("PERE") -> {
                    val value = lines.getOrNull(i + 1) ?: line.substringAfter(":").trim()
                    if (value.isNotBlank()) result["nomPere"] = value.trim()
                }
                line.contains("MERE") || line.contains("MÈRE") -> {
                    val value = lines.getOrNull(i + 1) ?: line.substringAfter(":").trim()
                    if (value.isNotBlank()) result["nomMere"] = value.trim()
                }
                line.contains("LIEU") -> {
                    val value = lines.getOrNull(i + 1) ?: line.substringAfter(":").trim()
                    if (value.isNotBlank() && !value.contains("DATE"))
                        result["lieuNaissance"] = value.trim()
                }
            }
        }

        Timber.d("OCR parsed data: $result")
        return result
    }
}
