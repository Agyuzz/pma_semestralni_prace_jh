package com.example.vanocni_aplikace

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Aplikace se kreslí pod stavovou i navigační lištu (od okraje k okraji).
        // SystemBarStyle.dark = lišty jsou průhledné a mají SVĚTLÉ ikony (hodiny, baterie).
        // Naše pozadí je celé tmavé, takže tmavé ikony by byly téměř neviditelné.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_main)
        // Původní odsazování o výšku lišt je pryč: řeší si ho každá obrazovka sama (krok 3).
    }
}