package com.inhartxu.dpe.ai

import com.inhartxu.dpe.log.AppLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

// Cliente de la API de Gemini. Usa la clave que el usuario introduce en Ajustes.
// Si el modelo deja de estar disponible, cámbialo aquí (revisa los modelos vigentes en ai.google.dev).
object GeminiClient {
    private const val MODEL = "gemini-3.8-flash"
    private const val ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent"

    // Los errores 503 (servicio saturado) y 429 (demasiadas peticiones) suelen ser temporales:
    // se reintenta unas cuantas veces antes de avisar al usuario.
    private const val MAX_ATTEMPTS = 3

    // Respuestas largas (textos de varias páginas) pueden tardar bastante: damos más margen.
    private val http = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(180, TimeUnit.SECONDS)
        .callTimeout(240, TimeUnit.SECONDS)
        .build()
    private val jsonType = "application/json".toMediaType()

    // Prueba rápida para comprobar que la clave funciona. Devuelve la respuesta del modelo.
    suspend fun ping(apiKey: String): String = generate(apiKey, "Responde solo con la palabra OK.")

    // Tono de todas las respuestas: amable, sencillo y apto para toda la familia.
    private const val TONO = " Usa un tono amable, sencillo y apto para toda la familia. No uses asteriscos, almohadillas ni guiones como formato; escribe los títulos y las listas con texto normal y saltos de línea."

    suspend fun summarize(apiKey: String, notes: String): String =
        generate(
            apiKey,
            "Explica en español, de forma sencilla, cómo se hace lo que tratan los siguientes apuntes. " +
                "Responde con estos cuatro apartados, con estos títulos exactos y en este orden: " +
                "Lo básico que necesitas (lo que hace falta saber o tener antes de empezar), " +
                "El proceso paso a paso (cada paso explicado con una frase clara), " +
                "Fallos comunes (los errores que suele cometer quien lo hace y cómo evitarlos) y " +
                "Explicación sencilla (un resumen corto de todo, como se lo explicarías a un niño).$TONO\n\n$notes",
        )

    // Resumen pensado para preparar un examen a partir de varios temas.
    suspend fun summarizeForExam(apiKey: String, notes: String): String =
        generate(
            apiKey,
            "Eres un profesor que prepara a un estudiante para un examen. Con estos apuntes, " +
                "escribe en español un resumen para estudiar: ideas clave, definiciones, fórmulas o " +
                "pasos importantes, y al final 5 posibles preguntas de examen con su respuesta.$TONO\n\n$notes",
        )

    // Mapa mental en JSON: tema central, resumen y ramas con cada concepto y su explicación.
    suspend fun mindMap(apiKey: String, notes: String): String =
        generate(
            apiKey,
            "Eres un profesor. Con estos apuntes, crea un mapa mental en español. " +
                "Responde SOLO con JSON válido, sin texto antes ni después, con esta forma exacta: " +
                "{\"titulo\": \"tema central\", \"resumen\": \"resumen de 2 a 3 frases\", " +
                "\"ramas\": [{\"concepto\": \"idea clave corta\", \"explicacion\": \"qué es, cómo se hace o qué incluye, en 1 a 3 frases\"}]} " +
                "Incluye entre 4 y 7 ramas.$TONO\n\n$notes",
        )

    // Traducción de los apuntes al idioma elegido (por ejemplo "inglés").
    suspend fun translate(apiKey: String, text: String, language: String): String =
        generate(
            apiKey,
            "Traduce al $language el siguiente texto de apuntes. Mantén la misma estructura, los números " +
                "y los títulos. Responde solo con la traducción.$TONO\n\n$text",
        )

    // Análisis del examen: qué has fallado, por qué, qué mejorar y errores comunes.
    suspend fun analyzeExam(apiKey: String, grade: String, examText: String): String =
        generate(
            apiKey,
            "Eres un profesor amable que ayuda a un alumno a mejorar. El alumno ha sacado una nota de $grade " +
                "en este examen. Este es el texto del examen escaneado (puede tener errores de lectura):\n\n$examText\n\n" +
                "Responde en español con estos cuatro títulos, en este orden: Qué has fallado; Por qué lo has fallado; " +
                "Qué tienes que mejorar; Errores comunes que has cometido. Usa frases cortas y claras.$TONO",
        )

    suspend fun ask(apiKey: String, notes: String, summary: String, question: String): String =
        generate(
            apiKey,
            "Eres un profesor que ayuda a un estudiante. Responde en español usando el contexto.$TONO\n\n" +
                "APUNTES:\n$notes\n\nRESUMEN:\n$summary\n\nDUDA:\n$question",
        )

    private suspend fun generate(apiKey: String, prompt: String): String =
        withContext(Dispatchers.IO) {
            val body = JSONObject().put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", prompt)),
                    ),
                ),
            )

            val request = Request.Builder()
                .url(ENDPOINT)
                .header("x-goog-api-key", apiKey)
                .post(body.toString().toRequestBody(jsonType))
                .build()

            for (attempt in 1..MAX_ATTEMPTS) {
                val started = System.currentTimeMillis()
                AppLog.i("GEMINI", "Petición a $MODEL (intento $attempt de $MAX_ATTEMPTS)")
                try {
                    http.newCall(request).execute().use { response ->
                        val text = response.body?.string().orEmpty()
                        val took = System.currentTimeMillis() - started
                        if (response.isSuccessful) {
                            AppLog.i("GEMINI", "Respuesta correcta en ${took} ms")
                            return@withContext parse(text)
                        }

                        AppLog.e("GEMINI", "Respuesta ${response.code} en ${took} ms (intento $attempt): ${text.take(300)}")
                        val temporary = response.code == 503 || response.code == 429
                        if (!temporary || attempt == MAX_ATTEMPTS) {
                            error("Error de Gemini ${response.code}: $text")
                        }
                    }
                } catch (e: java.io.IOException) {
                    // Timeouts de red o de la llamada completa: se registran con su causa.
                    val took = System.currentTimeMillis() - started
                    AppLog.e("GEMINI", "Sin respuesta tras $took ms (${e.javaClass.simpleName}): ${e.message}", e)
                    if (attempt == MAX_ATTEMPTS) throw e
                }
                delay(2000L * attempt)
            }
            error("Gemini no respondió tras $MAX_ATTEMPTS intentos.")
        }

    private fun parse(text: String): String =
        JSONObject(text)
            .getJSONArray("candidates")
            .getJSONObject(0)
            .getJSONObject("content")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")
}
