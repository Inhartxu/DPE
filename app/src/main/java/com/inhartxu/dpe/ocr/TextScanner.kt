package com.inhartxu.dpe.ocr

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await
import java.io.File

object TextScanner {
    private val recognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    // Extrae el texto de la foto y BORRA la imagen. Solo el texto se guarda.
    suspend fun extractText(context: Context, photo: File): String {
        try {
            val image = InputImage.fromFilePath(context, Uri.fromFile(photo))
            return recognizer.process(image).await().text
        } finally {
            photo.delete()
        }
    }
}
