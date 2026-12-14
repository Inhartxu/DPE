package com.inhartxu.dpe.settings

import android.content.Context

// Animación de la pantalla de carga elegida en Ajustes. Ver SPLASH_NAVIDAD, SPLASH_POR_DEFECTO y SPLASH_DOOM.
object SplashPrefs {
    private const val FILE = "dpe_splash"
    private const val KEY = "animation"

    fun load(context: Context): Int = try {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getInt(KEY, 0)
    } catch (e: Exception) {
        0
    }

    fun save(context: Context, style: Int) {
        try {
            context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putInt(KEY, style).apply()
        } catch (e: Exception) {
            // Si no se puede guardar, se queda la animación por defecto.
        }
    }
}
