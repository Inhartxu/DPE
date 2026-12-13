package com.inhartxu.dpe.settings

import android.content.Context
import com.inhartxu.dpe.log.AppLog
import org.json.JSONArray
import org.json.JSONObject

// Recordatorio con fecha del calendario, por ejemplo "Examen de matemáticas" el 30 de enero.
// La fecha se guarda en formato yyyy-MM-dd.
data class CalendarEvent(val id: Long, val date: String, val text: String)

// Lista de recordatorios con fecha, guardada en el móvil como JSON.
object CalendarEvents {
    private const val FILE = "dpe_calendar"
    private const val KEY = "events"

    fun load(context: Context): List<CalendarEvent> {
        return try {
            val json = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null)
                ?: return emptyList()
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                CalendarEvent(o.getLong("id"), o.getString("date"), o.getString("text"))
            }
        } catch (e: Exception) {
            AppLog.e("CALENDAR", "No se pudieron leer los recordatorios con fecha: ${e.message}", e)
            emptyList()
        }
    }

    fun save(context: Context, events: List<CalendarEvent>) {
        try {
            val arr = JSONArray()
            events.forEach { ev ->
                arr.put(JSONObject().put("id", ev.id).put("date", ev.date).put("text", ev.text))
            }
            context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY, arr.toString())
                .apply()
        } catch (e: Exception) {
            AppLog.e("CALENDAR", "No se pudieron guardar los recordatorios con fecha: ${e.message}", e)
        }
    }
}
