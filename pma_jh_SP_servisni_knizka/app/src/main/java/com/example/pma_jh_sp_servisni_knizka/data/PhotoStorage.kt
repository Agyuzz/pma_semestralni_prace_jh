package com.example.pma_jh_sp_servisni_knizka.data

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.size.Precision
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID

/**
 * Ukládá a maže fotky v interním úložišti, kam jiné aplikace nevidí.
 */
class PhotoStorage(private val context: Context) {

    /**
     * Zmenší vybranou fotku a uloží její kopii.
     * @return cesta pro databázi, např. "photos/3f2a.jpg", nebo null při chybě
     */
    suspend fun importPhoto(uri: Uri): String? = withContext(Dispatchers.IO) {
        // Coil fotku načte, zmenší a otočí podle toho, jak byl držen telefon
        val request = ImageRequest.Builder(context)
            .data(uri)
            .size(MAX_SIZE)
            .precision(Precision.INEXACT) // menší fotky nezvětšuje
            .allowHardware(false)         // jinak by nešla uložit do souboru
            .build()
        val result = SingletonImageLoader.get(context).execute(request)
        val bitmap = (result as? SuccessResult)?.image?.toBitmap()
            ?: return@withContext null

        // UUID = náhodný název, dvě fotky se nikdy nepřepíšou
        val path = "$FOLDER/${UUID.randomUUID()}.jpg"
        val file = File(context.filesDir, path)
        try {
            file.parentFile?.mkdirs() // vytvoří složku, pokud ještě není
            file.outputStream().use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, QUALITY, output)
            }
            path
        } catch (e: IOException) {
            file.delete() // nenecháme po sobě rozepsaný soubor
            null
        }
    }

    /** Smaže soubor s fotkou. Pro null neudělá nic. */
    fun delete(path: String?) {
        if (path != null) File(context.filesDir, path).delete()
    }

    private companion object {
        const val FOLDER = "photos"
        const val MAX_SIZE = 1600 // delší strana v pixelech
        const val QUALITY = 85    // kvalita JPEG v procentech
    }
}