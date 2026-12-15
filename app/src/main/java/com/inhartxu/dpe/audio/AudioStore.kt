package com.inhartxu.dpe.audio

import android.content.Context
import android.media.MediaMetadataRetriever
import android.media.MediaRecorder
import android.os.Build
import java.io.File

// Guarda los audios en el móvil, dentro de la carpeta de la app.
object AudioStore {
    private fun dir(context: Context): File = File(context.filesDir, "audios").apply { mkdirs() }

    // Los audios más nuevos primero.
    fun list(context: Context): List<File> =
        dir(context).listFiles { f -> f.extension == "m4a" }?.sortedByDescending { it.lastModified() } ?: emptyList()

    fun newFile(context: Context): File = File(dir(context), "audio_${System.currentTimeMillis()}.m4a")

    fun durationText(file: File): String {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.absolutePath)
            val ms = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            val seconds = ms / 1000
            "%d:%02d".format(seconds / 60, seconds % 60)
        } catch (e: Exception) {
            ""
        } finally {
            retriever.release()
        }
    }

    fun delete(files: Collection<File>) {
        files.forEach { it.delete() }
    }
}

// Graba desde el micrófono y guarda un archivo .m4a.
class AudioRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var current: File? = null

    fun start() {
        val file = AudioStore.newFile(context)
        val r = newRecorder()
        r.setAudioSource(MediaRecorder.AudioSource.MIC)
        r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        r.setOutputFile(file.absolutePath)
        r.prepare()
        r.start()
        recorder = r
        current = file
    }

    // Para la grabación y devuelve el archivo guardado (o null si no había nada grabando).
    fun stop(): File? {
        val r = recorder ?: return null
        val file = current
        try {
            r.stop()
        } catch (e: Exception) {
            // Si la grabación fue demasiado corta, el archivo no sirve y se borra.
            file?.delete()
            recorder = null
            current = null
            return null
        } finally {
            r.release()
            recorder = null
        }
        current = null
        return file
    }

    @Suppress("DEPRECATION")
    private fun newRecorder(): MediaRecorder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else MediaRecorder()
}
