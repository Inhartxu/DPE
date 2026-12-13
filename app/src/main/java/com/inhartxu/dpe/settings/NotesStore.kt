package com.inhartxu.dpe.settings

import android.content.Context
import com.inhartxu.dpe.log.AppLog
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

// Recordatorio o tarea de la página de notas.
data class Reminder(val id: Long, val text: String, val done: Boolean)

// Recordatorios guardados en el móvil, como una lista en JSON.
object NotesPrefs {
    private const val FILE = "dpe_notes"
    private const val KEY = "reminders"

    fun load(context: Context): List<Reminder> {
        return try {
            val json = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null)
                ?: return emptyList()
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Reminder(o.getLong("id"), o.getString("text"), o.getBoolean("done"))
            }
        } catch (e: Exception) {
            AppLog.e("NOTES", "No se pudieron leer los recordatorios: ${e.message}", e)
            emptyList()
        }
    }

    fun save(context: Context, reminders: List<Reminder>) {
        try {
            val arr = JSONArray()
            reminders.forEach { r ->
                arr.put(JSONObject().put("id", r.id).put("text", r.text).put("done", r.done))
            }
            context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY, arr.toString())
                .apply()
        } catch (e: Exception) {
            AppLog.e("NOTES", "No se pudieron guardar los recordatorios: ${e.message}", e)
        }
    }
}

// Fotos tomadas desde la página de notas. Se guardan dentro de la app, en una carpeta propia.
object NotesPhotos {
    private const val DIR = "notes_photos"

    fun dir(context: Context): File = File(context.filesDir, DIR).apply { mkdirs() }

    // Fotos ordenadas de la más nueva a la más antigua (el nombre lleva la fecha).
    fun list(context: Context): List<File> =
        dir(context)
            .listFiles()
            ?.filter { it.isFile && it.name.endsWith(".jpg") }
            ?.sortedByDescending { it.name }
            ?: emptyList()

    fun newFile(context: Context): File = File(dir(context), "foto_${System.currentTimeMillis()}.jpg")
}
