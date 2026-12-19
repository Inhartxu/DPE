package com.inhartxu.dpe.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import com.inhartxu.dpe.BuildConfig
import com.inhartxu.dpe.log.AppLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

// Datos de la última release publicada en GitHub.
data class ReleaseInfo(
    val version: String,      // Por ejemplo "1.0.1"
    val notes: String,        // Cambios que aparecen en la release
    val apkUrl: String,       // Enlace de descarga del APK
)

// Comprueba si hay una release nueva y, si la hay, descarga el APK y abre el instalador.
// Android siempre pide confirmación al usuario: no se puede instalar en silencio.
object Updater {
    private const val LATEST_URL = "https://api.github.com/repos/Inhartxu/DPE/releases/latest"

    private val http = OkHttpClient.Builder()
        .callTimeout(5, TimeUnit.MINUTES)
        .build()

    // Devuelve la release si es más nueva que la app instalada; si no, null.
    suspend fun checkForUpdate(): ReleaseInfo? = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(LATEST_URL)
            .header("Accept", "application/vnd.github+json")
            .build()

        val json = http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@withContext null
            JSONObject(response.body?.string().orEmpty())
        }

        val tag = json.optString("tag_name").removePrefix("v")
        AppLog.i("UPDATE", "Última versión publicada: $tag (instalada: ${BuildConfig.VERSION_NAME})")
        if (tag.isBlank() || !isNewer(tag, BuildConfig.VERSION_NAME)) return@withContext null

        val assets = json.optJSONArray("assets") ?: return@withContext null
        val apk = (0 until assets.length())
            .map { assets.getJSONObject(it) }
            .firstOrNull { it.optString("name").endsWith(".apk") }
            ?: return@withContext null

        ReleaseInfo(
            version = tag,
            notes = json.optString("body").ifBlank { "Sin notas de versión." },
            apkUrl = apk.getString("browser_download_url"),
        )
    }

    // Descarga el APK en la caché de la app y lanza el instalador de Android.
    // onProgress recibe un valor de 0 a 1 mientras se descarga (solo si el servidor indica el tamaño).
    suspend fun downloadAndInstall(context: Context, release: ReleaseInfo, onProgress: (Float) -> Unit = {}) = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val apkFile = File(dir, "DPE-${release.version}.apk")

        val request = Request.Builder().url(release.apkUrl).build()
        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                AppLog.e("UPDATE", "Descarga fallida: código ${response.code}")
                error("No se pudo descargar la actualización (${response.code})")
            }
            val body = response.body!!
            val total = body.contentLength()
            var done = 0L
            body.byteStream().use { input ->
                apkFile.outputStream().use { out ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        out.write(buffer, 0, read)
                        done += read
                        if (total > 0) onProgress(done.toFloat() / total)
                    }
                }
            }
        }

        withContext(Dispatchers.Main) { openInstaller(context, apkFile) }
    }

    private fun openInstaller(context: Context, apk: File) {
        // Si el usuario aún no permite instalar desde DPE, le llevamos a los ajustes para permitirlo.
        if (!context.packageManager.canRequestPackageInstalls()) {
            val settings = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
            settings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settings)
            return
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
        val install = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(install)
    }

    // Compara versiones tipo "1.2.3" número a número.
    internal fun isNewer(remote: String, local: String): Boolean {
        val r = remote.split(".").map { it.toIntOrNull() ?: 0 }
        val l = local.split(".").map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(r.size, l.size)) {
            val a = r.getOrElse(i) { 0 }
            val b = l.getOrElse(i) { 0 }
            if (a != b) return a > b
        }
        return false
    }
}
