package com.example.vitalease.ui.landing

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.vitalease.R
import com.google.android.material.button.MaterialButton

class LandingPage2Fragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate layout for Landing Page 2
        return inflater.inflate(R.layout.fragment_landing_page2, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val nextButton = view.findViewById<MaterialButton>(R.id.btn_next_2)

        // ✅ On click → smooth transition to Landing Page 3
        nextButton.setOnClickListener {
            val navController = findNavController()
            val navOptions = NavOptions.Builder()
                .setEnterAnim(R.anim.slide_in_right)   // New page slides in from right
                .setExitAnim(R.anim.slide_out_left)    // Current slides out to left
                .setPopEnterAnim(R.anim.slide_in_left) // Back nav animation
                .setPopExitAnim(R.anim.slide_out_right)
                .build()

            navController.navigate(
                R.id.action_landingPage2Fragment_to_landingPage3Fragment,
                null,
                navOptions
            )
        }
    }
}
