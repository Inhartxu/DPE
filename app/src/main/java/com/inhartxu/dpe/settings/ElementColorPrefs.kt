package com.inhartxu.dpe.settings

import android.content.Context

// Color elegido para cada elemento de la pantalla (ARGB). 0 significa el color por defecto.
object ElementColors {
    private const val FILE = "dpe_element_colors"

    const val NOTES = "notes_cards"
    const val SCHOOL = "school"
    const val LOGO = "logo"
    const val ADD_SUBJECT = "add_subject"
    const val CALENDAR_BUTTON = "calendar_button"
    const val SUMMARY = "summary"

    // Nombre que se muestra en Ajustes para cada elemento.
    val labels = listOf(
        NOTES to "Tarjetas de Notas",
        SCHOOL to "Nombre de la escuela",
        LOGO to "Logo DPE",
        ADD_SUBJECT to "Botón +",
        CALENDAR_BUTTON to "Botón del calendario",
        SUMMARY to "Letra de los resúmenes",
    )

    fun load(context: Context, key: String): Long = try {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getLong(key, 0L)
    } catch (e: Exception) {
        0L
    }

    fun save(context: Context, key: String, color: Long) {
        try {
            context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putLong(key, color).apply()
        } catch (e: Exception) {
            // Si no se puede guardar, se queda el color anterior.
        }
    }

    fun loadAll(context: Context): Map<String, Long> = labels.associate { (key, _) -> key to load(context, key) }
}
