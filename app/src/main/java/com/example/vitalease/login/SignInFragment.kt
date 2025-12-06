package com.example.vitalease.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.vitalease.R
import com.example.vitalease.utils.SharedPrefManager
import com.google.android.material.button.MaterialButton

class SignInFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_sign_in, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedPrefManager = SharedPrefManager(requireContext())

        val email = view.findViewById<EditText>(R.id.et_email)
        val password = view.findViewById<EditText>(R.id.et_password)
        val btnSignIn = view.findViewById<MaterialButton>(R.id.btn_sign_in)
        val tvSignUp = view.findViewById<TextView>(R.id.tv_sign_up)

        // ✅ Sign In Button Click
        btnSignIn.setOnClickListener {
            val userEmail = email.text.toString().trim()
            val userPassword = password.text.toString().trim()

            if (sharedPrefManager.validateUser(userEmail, userPassword)) {
                Toast.makeText(requireContext(), "Welcome back!", Toast.LENGTH_SHORT).show()

                // Smooth animation to Dashboard
                val navOptions = NavOptions.Builder()
                    .setEnterAnim(R.anim.slide_in_right)
                    .setExitAnim(R.anim.slide_out_left)
                    .setPopEnterAnim(R.anim.slide_in_left)
                    .setPopExitAnim(R.anim.slide_out_right)
                    .build()

                findNavController().navigate(
                    R.id.action_signInFragment_to_dashboardFragment,
                    null,
                    navOptions
                )
            } else {
                Toast.makeText(requireContext(), "Invalid credentials", Toast.LENGTH_SHORT).show()
            }
        }

        // ✅ Navigate to Sign Up with animation
        tvSignUp.setOnClickListener {
            val navOptions = NavOptions.Builder()
                .setEnterAnim(R.anim.slide_in_right)
                .setExitAnim(R.anim.slide_out_left)
                .setPopEnterAnim(R.anim.slide_in_left)
                .setPopExitAnim(R.anim.slide_out_right)
                .build()

            findNavController().navigate(
                R.id.action_signInFragment_to_signUpFragment,
                null,
                navOptions
            )
        }
    }
}
