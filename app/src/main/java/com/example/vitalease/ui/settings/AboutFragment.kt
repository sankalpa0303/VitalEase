package com.example.vitalease.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.vitalease.R

class AboutFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_about, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ Make sure this ID exists in XML
        val versionText = view.findViewById<TextView>(R.id.tv_version)
        val appNameText = view.findViewById<TextView>(R.id.tv_app_name)

        versionText.text = "Version 1.0.0"
        appNameText.text = "VitalEase"


    }
}
