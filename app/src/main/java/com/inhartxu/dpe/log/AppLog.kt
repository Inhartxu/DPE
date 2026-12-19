package com.inhartxu.dpe.log

import android.content.Context
import android.os.Build
import android.util.Log
import com.inhartxu.dpe.BuildConfig
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Registro de la app: guarda mensajes y errores en un archivo dentro del móvil,
// para poder consultarlos desde la pantalla de Logs y copiarlos.
object AppLog {
    private const val MAX_BYTES = 512_000L
    private const val TAG_ROOT = "DPE"

    private var file: File? = null
    private var csvFile: File? = null
    private var appContext: Context? = null
    private val lock = Any()
    private val timeFormat = SimpleDateFormat("dd/MM HH:mm:ss", Locale.getDefault())

    fun init(context: Context) {
        appContext = context.applicationContext
        val dir = File(context.filesDir, "logs").apply { mkdirs() }
        file = File(dir, "dpe.log")
        csvFile = File(dir, "dpe.csv")

        // Captura cualquier error no controlado y lo guarda antes de cerrar la app.
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            e("CRASH", "Error no controlado en el hilo ${thread.name}", throwable)
            previous?.uncaughtException(thread, throwable)
        }

        i("APP", "DPE iniciada · versión ${BuildConfig.VERSION_NAME} · Android ${Build.VERSION.RELEASE} · ${Build.MODEL}")
    }

    fun i(tag: String, message: String) = write("I", tag, message, null)

    fun e(tag: String, message: String, throwable: Throwable? = null) =
        write("E", tag, message, throwable)

    fun read(): String = synchronized(lock) {
        file?.takeIf { it.exists() }?.readText().orEmpty()
    }

    // Contenido en CSV (fecha, nivel, etiqueta, mensaje), para abrirlo en una hoja de cálculo.
    fun readCsv(): String = synchronized(lock) {
        csvFile?.takeIf { it.exists() }?.readText().orEmpty()
    }

    fun clear() = synchronized(lock) {
        file?.delete()
        csvFile?.delete()
    }

    private fun csvLine(time: String, level: String, tag: String, message: String, throwable: Throwable?): String {
        fun quote(value: String) = "\"" + value.replace("\"", "\"\"") + "\""
        val full = if (throwable != null) message + " | " + Log.getStackTraceString(throwable) else message
        return listOf(time, level, tag, full.replace("\n", " | ")).joinToString(",") { quote(it) }
    }

    private fun write(level: String, tag: String, message: String, throwable: Throwable?) {
        if (level == "E") Log.e("$TAG_ROOT/$tag", message, throwable)
        else Log.i("$TAG_ROOT/$tag", message)

        val target = file ?: return
        val now = timeFormat.format(Date())
        val line = buildString {
            append(now).append(' ')
            append(level).append('/').append(tag).append(": ").append(message)
            if (throwable != null) append('\n').append(Log.getStackTraceString(throwable))
            append('\n')
        }

        synchronized(lock) {
            // Si el archivo crece demasiado, empezamos uno nuevo para no llenar el móvil.
            if (target.exists() && target.length() > MAX_BYTES) {
                target.delete()
                csvFile?.delete()
            }
            target.appendText(line)
            csvFile?.let { csv ->
                if (!csv.exists()) csv.writeText("fecha,nivel,etiqueta,mensaje\n")
                csv.appendText(csvLine(now, level, tag, message, throwable) + "\n")
            }
            // Copia en la carpeta Descargas, para revisarla aunque la app no cargue.
            appContext?.let { DownloadsLog.append(it, line.trimEnd()) }
        }
    }
}
