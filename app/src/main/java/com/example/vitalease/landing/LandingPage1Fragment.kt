package com.example.vitalease.ui.landing

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.NavOptions
import com.example.vitalease.R
import com.google.android.material.button.MaterialButton

class LandingPage1Fragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate layout for Landing Page 1
        return inflater.inflate(R.layout.fragment_landing_page1, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ Find the “Next” button
        val nextButton = view.findViewById<MaterialButton>(R.id.btn_next_1)

        // ✅ On click → smooth transition to Landing Page 2
        nextButton.setOnClickListener {
            val navController = findNavController()
            val navOptions = NavOptions.Builder()
                .setEnterAnim(R.anim.slide_in_right)   // Page enters from right
                .setExitAnim(R.anim.slide_out_left)    // Current page exits left
                .setPopEnterAnim(R.anim.slide_in_left) // (optional) for back navigation
                .setPopExitAnim(R.anim.slide_out_right)
                .build()

            navController.navigate(
                R.id.action_landingPage1Fragment_to_landingPage2Fragment,
                null,
                navOptions
            )
        }
    }
}
