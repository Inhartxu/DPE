package com.inhartxu.dpe.settings

import android.content.Context
import com.inhartxu.dpe.log.AppLog

// Texto de la izquierda de la pantalla de inicio (por defecto "Aprender"), que el usuario puede cambiar.
object HomeTitlePrefs {
    private const val FILE = "dpe_home"
    private const val KEY = "home_title"
    const val DEFAULT = "Aprender"

    fun load(context: Context): String = try {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null)
            ?.takeIf { it.isNotBlank() }
            ?: DEFAULT
    } catch (e: Exception) {
        AppLog.e("HOME", "No se pudo leer el título: ${e.message}", e)
        DEFAULT
    }

    fun save(context: Context, title: String) {
        try {
            context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY, title)
                .apply()
        } catch (e: Exception) {
            AppLog.e("HOME", "No se pudo guardar el título: ${e.message}", e)
        }
    }
}
