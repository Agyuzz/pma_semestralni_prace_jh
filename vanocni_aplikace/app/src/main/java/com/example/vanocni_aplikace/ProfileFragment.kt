package com.example.vanocni_aplikace

import android.os.Bundle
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

// Formulář má DVA režimy:
//  - nový hráč (bez argumentu)
//  - úprava (seznam předá id hráče v argumentu "playerId")
class ProfileFragment : Fragment(R.layout.fragment_profile) {

    companion object {
        // Název argumentu, kterým seznam hráčů předává id upravovaného hráče
        const val ARG_PLAYER_ID = "playerId"
        private const val NO_ID = -1L
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.applySystemBarsPadding()

        val playerDao = AppDatabase.getInstance(requireContext()).playerDao()
        val repository = ProfileRepository(requireContext().applicationContext)

        val titleText = view.findViewById<TextView>(R.id.profileTitle)
        val nameInput = view.findViewById<EditText>(R.id.nameInput)
        val saveButton = view.findViewById<Button>(R.id.saveButton)
        val backButton = view.findViewById<Button>(R.id.backButton)
        val avatarViews = listOf(
            R.id.avatar1, R.id.avatar2, R.id.avatar3,
            R.id.avatar4, R.id.avatar5, R.id.avatar6
        ).map { view.findViewById<TextView>(it) }

        // Je předané id? Pak jde o úpravu. getLong vrátí NO_ID, když argument chybí.
        val editId = arguments?.getLong(ARG_PLAYER_ID, NO_ID) ?: NO_ID
        val isEdit = editId != NO_ID

        // Upravovaný hráč (načte se z databáze), u nového hráče zůstane null
        var editedPlayer: PlayerEntity? = null

        var selectedAvatar = avatarViews.first().text.toString()

        fun highlightSelectedAvatar() {
            avatarViews.forEach { avatarView ->
                if (avatarView.text.toString() == selectedAvatar) {
                    avatarView.setBackgroundResource(R.drawable.bg_avatar_selected)
                } else {
                    // Nevybraný avatar dostane jemné světlé pozadí, ať je vidět jako dlaždice
                    avatarView.setBackgroundResource(R.drawable.bg_player_item)
                }
            }
        }
        highlightSelectedAvatar()

        avatarViews.forEach { avatarView ->
            avatarView.setOnClickListener {
                selectedAvatar = avatarView.text.toString()
                highlightSelectedAvatar()
            }
        }

        // REŽIM ÚPRAVY: změň nadpis a předvyplň formulář daty hráče
        if (isEdit) {
            titleText.setText(R.string.profile_edit_title)
            viewLifecycleOwner.lifecycleScope.launch {
                val player = playerDao.getById(editId)
                if (player != null) {
                    editedPlayer = player
                    nameInput.setText(player.name)
                    selectedAvatar = player.avatar
                    highlightSelectedAvatar()
                }
            }
        }

        saveButton.setOnClickListener {
            val name = nameInput.text.toString().trim()

            if (name.isEmpty()) {
                nameInput.error = getString(R.string.profile_name_error)
                return@setOnClickListener
            }
            // Úprava, ale hráč se ještě nenačetl: ať se omylem nevytvoří nový
            if (isEdit && editedPlayer == null) return@setOnClickListener

            viewLifecycleOwner.lifecycleScope.launch {
                val existing = editedPlayer
                if (existing != null) {
                    // UPDATE: copy() vytvoří kopii se změněným jménem a avatarem
                    // (id zůstane stejné, takže se přepíše správný řádek).
                    playerDao.update(existing.copy(name = name, avatar = selectedAvatar))
                } else {
                    // CREATE: nový hráč, rovnou aktivní
                    val newId = playerDao.insert(PlayerEntity(name = name, avatar = selectedAvatar))
                    repository.setActivePlayer(newId)
                }
                Toast.makeText(requireContext(), R.string.profile_saved, Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }

        backButton.setOnClickListener {
            findNavController().popBackStack()
        }
    }
}