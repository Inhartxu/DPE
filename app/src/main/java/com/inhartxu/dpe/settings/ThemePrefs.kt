package com.inhartxu.dpe.settings

import android.content.Context

// Aspecto de la app. Los valores son colores ARGB y un factor para el tamaño de letra.
data class ThemeSettings(
    val background: Long = DEFAULT_BACKGROUND,
    val text: Long = DEFAULT_TEXT,
    val fontScale: Float = DEFAULT_FONT_SCALE,
    // Dibujo de fondo: 0 = sólido, 1 = ajedrez, 2 = panal, 3 = Navidad, 4 = Halloween, 5 = foto de la galería.
    val pattern: Int = 0,
    val chessLight: Long = DEFAULT_CHESS_LIGHT,
    val chessDark: Long = DEFAULT_CHESS_DARK,
) {
    companion object {
        const val DEFAULT_BACKGROUND = 0xFFFFFBFEL
        const val DEFAULT_TEXT = 0xFF1C1B1FL
        const val DEFAULT_FONT_SCALE = 1f
        const val DEFAULT_CHESS_LIGHT = 0xFFFFFFFFL
        const val DEFAULT_CHESS_DARK = 0xFF2B2B2BL
    }
}

// Fondos claros y suaves primero; los oscuros al final.
val backgroundPresets = listOf(
    "Blanco" to 0xFFFFFFFFL,
    "Crema" to 0xFFFFF8E7L,
    "Lila" to 0xFFF3E8FFL,
    "Lila suave" to 0xFFEDE4F7L,
    "Azul claro" to 0xFFE3F2FDL,
    "Verde menta" to 0xFFE8F5E9L,
    "Rosa" to 0xFFFCE4ECL,
    "Melocotón" to 0xFFFFF0E0L,
    "Gris claro" to 0xFFECEFF1L,
    "Gris oscuro" to 0xFF2B2B2BL,
    "Negro" to 0xFF000000L,
)

val textPresets = listOf(
    "Negro" to 0xFF000000L,
    "Gris oscuro" to 0xFF1C1B1FL,
    "Blanco" to 0xFFFFFFFFL,
    "Azul" to 0xFF1565C0L,
    "Verde" to 0xFF2E7D32L,
)

// Dibujos de fondo disponibles.
val patternPresets = listOf(
    "Sólido" to 0,
    "Ajedrez" to 1,
    "Panal" to 2,
    "Navidad" to 3,
    "Halloween" to 4,
)

// Valor de dibujo de fondo para la foto de la galería. Se elige con su propio botón en Ajustes.
const val PATTERN_GALLERY = 5

val fontPresets = listOf(
    "Pequeña" to 0.85f,
    "Normal" to 1f,
    "Grande" to 1.2f,
    "Muy grande" to 1.4f,
)

// Guarda la personalización en el móvil. No son datos sensibles, así que no van cifrados.
class ThemePrefs(context: Context) {
    private val prefs = context.getSharedPreferences("dpe_theme", Context.MODE_PRIVATE)

    fun load(): ThemeSettings = ThemeSettings(
        background = prefs.getLong(KEY_BACKGROUND, ThemeSettings.DEFAULT_BACKGROUND),
        text = prefs.getLong(KEY_TEXT, ThemeSettings.DEFAULT_TEXT),
        fontScale = prefs.getFloat(KEY_FONT_SCALE, ThemeSettings.DEFAULT_FONT_SCALE),
        pattern = prefs.getInt(KEY_PATTERN, 0),
        chessLight = prefs.getLong(KEY_CHESS_LIGHT, ThemeSettings.DEFAULT_CHESS_LIGHT),
        chessDark = prefs.getLong(KEY_CHESS_DARK, ThemeSettings.DEFAULT_CHESS_DARK),
    )

    fun save(theme: ThemeSettings) {
        prefs.edit()
            .putLong(KEY_BACKGROUND, theme.background)
            .putLong(KEY_TEXT, theme.text)
            .putFloat(KEY_FONT_SCALE, theme.fontScale)
            .putInt(KEY_PATTERN, theme.pattern)
            .putLong(KEY_CHESS_LIGHT, theme.chessLight)
            .putLong(KEY_CHESS_DARK, theme.chessDark)
            .apply()
    }

    fun reset() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val KEY_BACKGROUND = "background"
        const val KEY_TEXT = "text"
        const val KEY_FONT_SCALE = "font_scale"
        const val KEY_PATTERN = "pattern"
        const val KEY_CHESS_LIGHT = "chess_light"
        const val KEY_CHESS_DARK = "chess_dark"
    }
}
