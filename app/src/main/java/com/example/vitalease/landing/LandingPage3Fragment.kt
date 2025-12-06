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

class LandingPage3Fragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate layout for Landing Page 3
        return inflater.inflate(R.layout.fragment_landing_page3, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val getStartedButton = view.findViewById<MaterialButton>(R.id.btn_get_started)

        // ✅ On click → smooth animation to Sign In screen
        getStartedButton.setOnClickListener {
            val navOptions = NavOptions.Builder()
                .setEnterAnim(R.anim.slide_in_right)   // New screen slides in
                .setExitAnim(R.anim.slide_out_left)    // Current slides out
                .setPopEnterAnim(R.anim.slide_in_left) // Back animation
                .setPopExitAnim(R.anim.slide_out_right)
                .build()

            findNavController().navigate(
                R.id.action_landingPage3Fragment_to_signInFragment,
                null,
                navOptions
            )
        }
    }
}
