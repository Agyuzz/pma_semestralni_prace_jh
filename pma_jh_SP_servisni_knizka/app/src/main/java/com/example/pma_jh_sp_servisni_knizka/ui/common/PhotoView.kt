package com.example.pma_jh_sp_servisni_knizka.ui.common

import android.widget.ImageView
import androidx.core.content.ContextCompat
import coil3.dispose
import coil3.load
import com.example.pma_jh_sp_servisni_knizka.R
import java.io.File

/**
 * Ukáže fotku, nebo ikonu, když fotka není.
 * @param path cesta z databáze, null = bez fotky
 */
fun ImageView.showPhoto(path: String?, iconRes: Int) {
    clipToOutline = true // ořízne fotku podle zaoblených rohů pozadí

    val file = path?.let { File(context.filesDir, it) }
    if (file != null && file.exists()) {
        imageTintList = null // fotku nepřebarvujeme
        scaleType = ImageView.ScaleType.CENTER_CROP
        load(file)
    } else {
        dispose() // zruší načítání předchozí fotky (karty se používají opakovaně)
        imageTintList =
            ContextCompat.getColorStateList(context, R.color.on_secondary_container)
        scaleType = ImageView.ScaleType.CENTER
        setImageResource(iconRes)
    }
}