package com.inhartxu.dpe.settings

import android.content.Context
import com.inhartxu.dpe.log.AppLog

// Nombre de la escuela que el usuario escribe en la pantalla de inicio, guardado en el móvil.
object SchoolPrefs {
    private const val FILE = "dpe_school"
    private const val KEY = "school_name"

    fun load(context: Context): String = try {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null).orEmpty()
    } catch (e: Exception) {
        AppLog.e("SCHOOL", "No se pudo leer el nombre de la escuela: ${e.message}", e)
        ""
    }

    fun save(context: Context, name: String) {
        try {
            context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY, name)
                .apply()
        } catch (e: Exception) {
            AppLog.e("SCHOOL", "No se pudo guardar el nombre de la escuela: ${e.message}", e)
        }
    }
}
