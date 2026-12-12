package com.inhartxu.dpe.ai

import com.inhartxu.dpe.log.AppLog
import kotlinx.coroutines.Dispatchers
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

    private val http = OkHttpClient.Builder()
        .callTimeout(60, TimeUnit.SECONDS)
        .build()
    private val jsonType = "application/json".toMediaType()

    // Prueba rápida para comprobar que la clave funciona. Devuelve la respuesta del modelo.
    suspend fun ping(apiKey: String): String = generate(apiKey, "Responde solo con la palabra OK.")

    suspend fun summarize(apiKey: String, notes: String): String =
        generate(
            apiKey,
            "Resume en español, de forma clara y para estudiar, los siguientes apuntes. " +
                "Usa puntos clave y destaca lo importante.\n\n$notes",
        )

    suspend fun ask(apiKey: String, notes: String, summary: String, question: String): String =
        generate(
            apiKey,
            "Eres un profesor que ayuda a un estudiante. Responde en español usando el contexto.\n\n" +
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

            http.newCall(request).execute().use { response ->
                val text = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    AppLog.e("GEMINI", "Respuesta ${response.code}: ${text.take(300)}")
                    error("Error de Gemini ${response.code}: $text")
                }
                JSONObject(text)
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
            }
        }
}
