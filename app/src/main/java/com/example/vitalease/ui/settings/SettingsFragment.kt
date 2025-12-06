package com.example.vitalease.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.vitalease.R
import com.example.vitalease.utils.SharedPrefManager

class SettingsFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_settings, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ Initialize SharedPrefManager
        sharedPrefManager = SharedPrefManager(requireContext())

        // Navigate to theme settings
        view.findViewById<View>(R.id.card_theme).setOnClickListener {
            findNavController().navigate(R.id.action_settings_to_theme)
        }

        // Navigate to about page
        view.findViewById<View>(R.id.card_about).setOnClickListener {
            findNavController().navigate(R.id.action_settings_to_about)
        }

        // ✅ Logout logic — clears data and navigates to SignIn page
        view.findViewById<View>(R.id.card_logout).setOnClickListener {
            sharedPrefManager.logoutUser()
            Toast.makeText(requireContext(), "You have logged out", Toast.LENGTH_SHORT).show()

            // Navigate safely to login (SignInFragment)
            findNavController().navigate(R.id.signInFragment)
        }
    }
}
