package com.example.vitalease.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.vitalease.R
import com.example.vitalease.utils.SharedPrefManager

class ThemeFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_theme, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPrefManager = SharedPrefManager(requireContext())

        val btnLightMode = view.findViewById<Button>(R.id.btn_light_mode)
        val btnDarkMode = view.findViewById<Button>(R.id.btn_dark_mode)

        btnLightMode.setOnClickListener {
            sharedPrefManager.setTheme(false)
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            Toast.makeText(requireContext(), "Light mode enabled", Toast.LENGTH_SHORT).show()
            // Return to Settings screen to keep user on settings after theme change
            findNavController().popBackStack()
        }

        btnDarkMode.setOnClickListener {
            sharedPrefManager.setTheme(true)
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            Toast.makeText(requireContext(), "Dark mode enabled", Toast.LENGTH_SHORT).show()
            // Return to Settings screen to keep user on settings after theme change
            findNavController().popBackStack()
        }
    }
}
