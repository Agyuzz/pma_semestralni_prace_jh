package com.example.pma_jh_sp_servisni_knizka

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.example.pma_jh_sp_servisni_knizka.databinding.ActivityMainBinding

/**
 * Jediná aktivita aplikace. Hostí fragmenty a spodní navigační lištu.
 */
class MainActivity : AppCompatActivity() {

    // Aktivita nemá oddělený život view jako fragment, proto stačí lateinit
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // aplikace kreslí i pod systémové lišty

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupInsets()
        setupNavigation()
    }

    /** Odsadí obsah, aby ho nepřekryl stavový řádek. */
    private fun setupInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Dole je 0, spodní odsazení si řeší BottomNavigationView sama
            view.setPadding(bars.left, bars.top, bars.right, 0)
            insets
        }
    }

    /** Propojí spodní lištu s navigačním grafem. */
    private fun setupNavigation() {
        val navHost = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment

        // Obstará přepínání záložek, zvýraznění aktivní i zachování jejich stavu
        NavigationUI.setupWithNavController(binding.bottomNav, navHost.navController)
    }
}