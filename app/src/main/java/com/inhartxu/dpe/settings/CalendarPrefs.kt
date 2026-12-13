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

    // Color de fondo del cuadrado del calendario (ARGB). 0 significa el color por defecto del tema.
    private const val COLOR_KEY = "card_color"

    fun loadCardColor(context: Context): Long =
        try {
            context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getLong(COLOR_KEY, 0L)
        } catch (e: Exception) {
            0L
        }

    // Color de los números de los días y del cuadro de recordatorios. 0 = por defecto.
    private const val NUMBER_COLOR_KEY = "number_color"
    private const val EVENTS_COLOR_KEY = "events_color"

    fun loadNumberColor(context: Context): Long = loadColor(context, NUMBER_COLOR_KEY)
    fun saveNumberColor(context: Context, color: Long) = saveColor(context, NUMBER_COLOR_KEY, color)
    fun loadEventsColor(context: Context): Long = loadColor(context, EVENTS_COLOR_KEY)
    fun saveEventsColor(context: Context, color: Long) = saveColor(context, EVENTS_COLOR_KEY, color)

    private fun loadColor(context: Context, key: String): Long = try {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getLong(key, 0L)
    } catch (e: Exception) {
        0L
    }

    private fun saveColor(context: Context, key: String, color: Long) {
        try {
            context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putLong(key, color).apply()
        } catch (e: Exception) {
            AppLog.e("CALENDAR", "No se pudo guardar el color: ${e.message}", e)
        }
    }

    fun saveCardColor(context: Context, color: Long) {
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
