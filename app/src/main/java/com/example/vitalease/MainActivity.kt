package com.example.vitalease

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.vitalease.utils.SharedPrefManager
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var navController: NavController
    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize SharedPreferences
        sharedPrefManager = SharedPrefManager(this)

        // Apply user's selected theme
        if (sharedPrefManager.isDarkTheme()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        // Inflate layout (includes top & bottom nav bars)
        setContentView(R.layout.activity_main)

        // Setup NavController
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // Setup bottom navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.setupWithNavController(navController)

        // Setup top navigation bar
        val topNavBar = findViewById<View>(R.id.top_nav_bar)
        val userNameText = topNavBar.findViewById<TextView>(R.id.tv_user_name)
        val backButton = topNavBar.findViewById<ImageView>(R.id.btn_back)
        val bellIcon = topNavBar.findViewById<ImageView>(R.id.btn_bell)
        val settingIcon = topNavBar.findViewById<ImageView>(R.id.btn_setting)

        // Load logged-in user name dynamically
        val userName = sharedPrefManager.getUserName() ?: "Guest"
        userNameText.text = userName

        // 🔙 Back button functionality
        backButton.setOnClickListener {
            if (!navController.navigateUp()) {
                onBackPressedDispatcher.onBackPressed()
            }
        }

        // 🔔 Bell button (future: notifications)
        bellIcon.setOnClickListener {
            // Example: navController.navigate(R.id.notificationsFragment)
        }

        // ⚙️ Settings button → navigate to Settings screen
        settingIcon.setOnClickListener {
            navController.navigate(R.id.settingsFragment)
        }

        // Control visibility of nav bars dynamically
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                // Fullscreen pages (no top/bottom bar)
                R.id.signInFragment,
                R.id.signUpFragment,
                R.id.landingPage1Fragment,
                R.id.landingPage2Fragment,
                R.id.landingPage3Fragment -> {
                    topNavBar.visibility = View.GONE
                    bottomNav.visibility = View.GONE
                }

                // Show bars on main pages
                else -> {
                    topNavBar.visibility = View.VISIBLE
                    bottomNav.visibility = View.VISIBLE
                    userNameText.text = sharedPrefManager.getUserName() ?: "Guest"
                }
            }
        }

        // Handle navigation from Splash screen
        if (intent.getStringExtra("start_destination") == "landingPage1") {
            navController.navigate(R.id.landingPage1Fragment)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}
