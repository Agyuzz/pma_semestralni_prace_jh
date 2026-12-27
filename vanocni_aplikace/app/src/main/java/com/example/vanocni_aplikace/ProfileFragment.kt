package com.example.vanocni_aplikace

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.vanocni_aplikace.data.AppDatabase
import com.example.vanocni_aplikace.data.PlayerEntity
import com.example.vanocni_aplikace.data.ProfileRepository
import kotlinx.coroutines.launch

// Formulář pro založení nového hráče.
// (Úpravu existujícího hráče přidáme, až bude seznam hráčů.)
class ProfileFragment : Fragment(R.layout.fragment_profile) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Dvě úložiště: Room (hráči) a DataStore (kdo je aktivní)
        val playerDao = AppDatabase.getInstance(requireContext()).playerDao()
        val repository = ProfileRepository(requireContext().applicationContext)

        val nameInput = view.findViewById<EditText>(R.id.nameInput)
        val saveButton = view.findViewById<Button>(R.id.saveButton)
        val backButton = view.findViewById<Button>(R.id.backButton)
        val avatarViews = listOf(
            R.id.avatar1, R.id.avatar2, R.id.avatar3,
            R.id.avatar4, R.id.avatar5, R.id.avatar6
        ).map { view.findViewById<TextView>(it) }

        // Výchozí avatar = první v řadě (emoji čteme přímo z layoutu)
        var selectedAvatar = avatarViews.first().text.toString()

        // Obarví rámeček jen u vybraného avataru
        fun highlightSelectedAvatar() {
            avatarViews.forEach { avatarView ->
                if (avatarView.text.toString() == selectedAvatar) {
                    avatarView.setBackgroundResource(R.drawable.bg_avatar_selected)
                } else {
                    avatarView.background = null
                }
            }
        }

        // Při otevření formuláře zvýrazníme výchozí avatar
        highlightSelectedAvatar()

        // Klepnutí na avatar: zapamatuj si ho a překresli zvýraznění
        avatarViews.forEach { avatarView ->
            avatarView.setOnClickListener {
                selectedAvatar = avatarView.text.toString()
                highlightSelectedAvatar()
            }
        }

        // ULOŽENÍ: nový hráč do Roomu + nastavit ho jako aktivního
        saveButton.setOnClickListener {
            val name = nameInput.text.toString().trim()

            if (name.isEmpty()) {
                nameInput.error = getString(R.string.profile_name_error)
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                // insert vrací id nově vloženého hráče (přidělila ho databáze)
                val newId = playerDao.insert(PlayerEntity(name = name, avatar = selectedAvatar))
                // Nového hráče rovnou nastavíme jako aktivního
                repository.setActivePlayer(newId)

                Log.d("ProfileFragment", "Nový hráč: id=$newId, name=$name, avatar=$selectedAvatar")
                Toast.makeText(requireContext(), R.string.profile_saved, Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }

        backButton.setOnClickListener {
            findNavController().popBackStack()
        }
    }
}