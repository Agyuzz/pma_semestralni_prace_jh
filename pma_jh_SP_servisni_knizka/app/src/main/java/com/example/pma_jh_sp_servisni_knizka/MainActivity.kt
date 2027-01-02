package com.example.pma_jh_sp_servisni_knizka

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.example.pma_jh_sp_servisni_knizka.databinding.ActivityMainBinding
import androidx.core.view.isVisible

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

    /** Odsadí obsah, aby ho nepřekryl stavový řádek (hodiny, baterie). */
    private fun setupInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())

            val bottom = if (binding.bottomNav.isVisible) {
                0 // spodní odsazení si řeší BottomNavigationView sama
            } else {
                // Formulář: místo pro systémovou lištu, nebo pro otevřenou klávesnici
                maxOf(bars.bottom, keyboard.bottom)
            }
            view.setPadding(bars.left, bars.top, bars.right, bottom)
            insets
        }
    }

    /** Propojí spodní lištu s navigačním grafem. */
    private fun setupNavigation() {
        // Najde kontejner, ve kterém se střídají obrazovky
        val navHost = supportFragmentManager
            .findFragmentById(R.id.navHostFragment) as NavHostFragment
        val navController = navHost.navController

        // Po klepnutí na záložku otevře fragment se stejným ID
        NavigationUI.setupWithNavController(binding.bottomNav, navController)

        // Zavolá se při každé změně obrazovky
        navController.addOnDestinationChangedListener { _, destination, _ ->
            // Lišta je vidět jen na obrazovkách, které mají položku v menu
            binding.bottomNav.isVisible =
                binding.bottomNav.menu.findItem(destination.id) != null

            // Změnila se viditelnost lišty, přepočítáme odsazení
            ViewCompat.requestApplyInsets(binding.main)
        }
    }
}