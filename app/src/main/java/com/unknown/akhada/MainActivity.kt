package com.unknown.akhada

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        refreshProfileIcon()

        val mainView = findViewById<View>(R.id.main)
        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        
        ViewCompat.setOnApplyWindowInsetsListener(mainView) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            
            // Map top inset to header layout margins for premium status bar clearance
            val headerTopMargin = systemBars.top + (16 * resources.displayMetrics.density).toInt()
            findViewById<View>(R.id.tvAppName).updateLayoutParams<ConstraintLayout.LayoutParams> {
                topMargin = headerTopMargin
            }
            findViewById<View>(R.id.ivProfileIcon).updateLayoutParams<ConstraintLayout.LayoutParams> {
                topMargin = headerTopMargin
            }

            // Map bottom inset to navigation footer to float above system nav zone
            bottomNavigation.setPadding(0, 0, 0, systemBars.bottom)
            
            insets
        }

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    replaceFragment(HomeFragment())
                    true
                }
                R.id.nav_workout -> {
                    replaceFragment(WorkoutFragment())
                    true
                }
                R.id.nav_map -> {
                    replaceFragment(MapFragment())
                    true
                }
                R.id.nav_point_store -> {
                    replaceFragment(PointStoreFragment())
                    true
                }
                R.id.nav_settings -> {
                    replaceFragment(SettingsFragment())
                    true
                }
                else -> false
            }
        }

        findViewById<View>(R.id.ivProfileIcon).setOnClickListener {
            replaceFragment(ProfileFragment())
        }

        // Set default fragment
        if (savedInstanceState == null) {
            bottomNavigation.selectedItemId = R.id.nav_home
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    fun setProfileIconVisible(visible: Boolean) {
        findViewById<View>(R.id.ivProfileIcon).visibility = if (visible) View.VISIBLE else View.GONE
    }

    fun refreshProfileIcon() {
        val sessionManager = com.unknown.akhada.data.SessionManager(this)
        sessionManager.getImageUri()?.let {
            findViewById<com.google.android.material.imageview.ShapeableImageView>(R.id.ivProfileIcon)
                .setImageURI(it.toUri())
        }
    }
}
