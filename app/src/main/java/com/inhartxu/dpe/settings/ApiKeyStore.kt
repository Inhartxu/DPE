package com.inhartxu.dpe.settings

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

// Guarda la clave de Gemini cifrada en el móvil. Nunca viaja en la APK ni en el repositorio.
class ApiKeyStore(context: Context) {
    private val prefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "dpe_secure_prefs",
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    var geminiKey: String?
        get() = prefs.getString(KEY_GEMINI, null)
        set(value) = prefs.edit().putString(KEY_GEMINI, value).apply()

    private companion object {
        const val KEY_GEMINI = "gemini_key"
    }
}
