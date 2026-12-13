package com.inhartxu.dpe.settings

import android.content.Context
import com.inhartxu.dpe.log.AppLog
import org.json.JSONObject

// Nombres de los días del calendario (por ejemplo "Examen de Historia"), guardados en el móvil.
// Las claves son las fechas en formato yyyy-MM-dd.
object CalendarPrefs {
    private const val FILE = "dpe_calendar"
    private const val KEY = "labels"

    fun load(context: Context): Map<String, String> = try {
        val json = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null)
        if (json == null) {
            emptyMap()
        } else {
            val obj = JSONObject(json)
            obj.keys().asSequence().associateWith { obj.getString(it) }
        }
    } catch (e: Exception) {
        AppLog.e("CALENDAR", "No se pudieron leer los días: ${e.message}", e)
        emptyMap()
    }

    // Color de fondo de los días que tienen nombre (en formato ARGB).
    private const val COLOR_KEY = "named_color"
    const val DEFAULT_NAMED_COLOR = 0xFFFFCC80

    fun loadNamedColor(context: Context): Long =
        try {
            context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
                .getLong(COLOR_KEY, DEFAULT_NAMED_COLOR)
        } catch (e: Exception) {
            DEFAULT_NAMED_COLOR
        }

    fun saveNamedColor(context: Context, color: Long) {
        try {
            context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
                .edit()
                .putLong(COLOR_KEY, color)
                .apply()
        } catch (e: Exception) {
            AppLog.e("CALENDAR", "No se pudo guardar el color: ${e.message}", e)
        }
    }

    fun save(context: Context, labels: Map<String, String>) {
        try {
            val obj = JSONObject()
            labels.forEach { (day, name) -> obj.put(day, name) }
            context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY, obj.toString())
                .apply()
        } catch (e: Exception) {
            AppLog.e("CALENDAR", "No se pudieron guardar los días: ${e.message}", e)
        }
    }
}
