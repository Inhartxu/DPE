package com.inhartxu.dpe.settings

import android.content.Context
import com.inhartxu.dpe.log.AppLog

// Curso del alumno, elegido desde la pantalla de inicio: de 1º de primaria a 4º de la ESO.
object CoursePrefs {
    private const val FILE = "dpe_course"
    private const val KEY = "course"

    val courses = listOf(
        "1º de primaria",
        "2º de primaria",
        "3º de primaria",
        "4º de primaria",
        "5º de primaria",
        "6º de primaria",
        "1º de la ESO",
        "2º de la ESO",
        "3º de la ESO",
        "4º de la ESO",
    )

    // Devuelve el curso guardado, o cadena vacía si todavía no se ha elegido ninguno.
    fun load(context: Context): String = try {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null).orEmpty()
    } catch (e: Exception) {
        AppLog.e("COURSE", "No se pudo leer el curso: ${e.message}", e)
        ""
    }

    fun save(context: Context, course: String) {
        try {
            context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY, course)
                .apply()
        } catch (e: Exception) {
            AppLog.e("COURSE", "No se pudo guardar el curso: ${e.message}", e)
        }
    }
}
