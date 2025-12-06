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

class SignUpFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_sign_up, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedPrefManager = SharedPrefManager(requireContext())

        val name = view.findViewById<EditText>(R.id.et_name)
        val email = view.findViewById<EditText>(R.id.et_email)
        val password = view.findViewById<EditText>(R.id.et_password)
        val btnSignUp = view.findViewById<MaterialButton>(R.id.btn_sign_up)
        val tvSignIn = view.findViewById<TextView>(R.id.tv_sign_in)

        // ✅ Handle Sign Up Button Click
        btnSignUp.setOnClickListener {
            val userName = name.text.toString().trim()
            val userEmail = email.text.toString().trim()
            val userPassword = password.text.toString().trim()

            if (userName.isEmpty() || userEmail.isEmpty() || userPassword.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                sharedPrefManager.saveUser(userName, userEmail, userPassword)
                Toast.makeText(requireContext(), "Account created successfully!", Toast.LENGTH_SHORT).show()

                // ✅ Smooth animation transition to Sign In
                val navOptions = NavOptions.Builder()
                    .setEnterAnim(R.anim.slide_in_right)
                    .setExitAnim(R.anim.slide_out_left)
                    .setPopEnterAnim(R.anim.slide_in_left)
                    .setPopExitAnim(R.anim.slide_out_right)
                    .build()

                findNavController().navigate(
                    R.id.action_signUpFragment_to_signInFragment,
                    null,
                    navOptions
                )
            }
        }

        // ✅ Navigate to Sign In (already have account)
        tvSignIn.setOnClickListener {
            val navOptions = NavOptions.Builder()
                .setEnterAnim(R.anim.slide_in_left)
                .setExitAnim(R.anim.slide_out_right)
                .setPopEnterAnim(R.anim.slide_in_right)
                .setPopExitAnim(R.anim.slide_out_left)
                .build()

            findNavController().navigate(
                R.id.action_signUpFragment_to_signInFragment,
                null,
                navOptions
            )
        }
    }
}
