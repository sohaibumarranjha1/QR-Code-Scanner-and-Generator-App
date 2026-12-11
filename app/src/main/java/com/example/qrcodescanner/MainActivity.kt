package com.example.qrcodescanner

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.qrcodescanner.data.local.preferences.UserPreferencesRepository
import com.example.qrcodescanner.ui.home.DashboardFragment
import com.example.qrcodescanner.ui.generator.CreateFragment
import com.example.qrcodescanner.ui.history.LibraryFragment
import com.example.qrcodescanner.ui.scanner.ScannerFragment
import com.example.qrcodescanner.ui.settings.SettingsFragment
import com.example.qrcodescanner.ui.splash.SplashFragment
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavContainer: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val prefs = UserPreferencesRepository(this)
        runBlocking {
            val theme = prefs.themeFlow.first()
            when (theme) {
                "LIGHT" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                "SYSTEM" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
                else -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        bottomNavContainer = findViewById(R.id.bottom_nav_container)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_container)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupBottomNavigation()

        if (savedInstanceState == null) {
            val dest = intent?.getStringExtra("action_destination")
            if (dest != null) {
                setBottomNavVisible(true)
                if (dest == "scan") {
                    switchFragment(ScannerFragment(), "scan")
                    updateNavSelection(2)
                } else if (dest == "create") {
                    switchFragment(CreateFragment(), "create")
                    updateNavSelection(1)
                }
            } else {
                setBottomNavVisible(false)
                supportFragmentManager.beginTransaction()
                    .replace(R.id.nav_host_fragment, SplashFragment())
                    .commit()
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val dest = intent.getStringExtra("action_destination") ?: return
        setBottomNavVisible(true)
        if (dest == "scan") {
            switchFragment(ScannerFragment(), "scan")
            updateNavSelection(2)
        } else if (dest == "create") {
            switchFragment(CreateFragment(), "create")
            updateNavSelection(1)
        }
    }

    private fun setupBottomNavigation() {
        val btnHome = findViewById<LinearLayout>(R.id.btn_nav_home)
        val btnCreate = findViewById<LinearLayout>(R.id.btn_nav_create)
        val btnScan = findViewById<LinearLayout>(R.id.btn_nav_scan)
        val btnHistory = findViewById<LinearLayout>(R.id.btn_nav_history)
        val btnSettings = findViewById<LinearLayout>(R.id.btn_nav_settings)

        btnHome.setOnClickListener {
            switchFragment(DashboardFragment(), "home")
            updateNavSelection(0)
        }

        btnCreate.setOnClickListener {
            switchFragment(CreateFragment(), "create")
            updateNavSelection(1)
        }

        btnScan.setOnClickListener {
            switchFragment(ScannerFragment(), "scan")
            updateNavSelection(2)
        }

        btnHistory.setOnClickListener {
            switchFragment(LibraryFragment(), "history")
            updateNavSelection(3)
        }

        btnSettings.setOnClickListener {
            switchFragment(SettingsFragment(), "settings")
            updateNavSelection(4)
        }
    }

    fun switchFragment(fragment: Fragment, tag: String) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.nav_host_fragment, fragment, tag)
            .commit()
    }

    fun setBottomNavVisible(visible: Boolean) {
        bottomNavContainer.visibility = if (visible) View.VISIBLE else View.GONE
    }

    fun updateNavSelection(selectedIndex: Int) {
        val goldColor = ContextCompat.getColor(this, R.color.gold_primary)
        val secondaryColor = ContextCompat.getColor(this, R.color.text_secondary)

        val homeImg = findViewById<ImageView>(R.id.ic_nav_home_img)
        val homeTv = findViewById<TextView>(R.id.tv_nav_home_label)
        val createImg = findViewById<ImageView>(R.id.ic_nav_create_img)
        val createTv = findViewById<TextView>(R.id.tv_nav_create_label)
        val historyImg = findViewById<ImageView>(R.id.ic_nav_history_img)
        val historyTv = findViewById<TextView>(R.id.tv_nav_history_label)
        val settingsImg = findViewById<ImageView>(R.id.ic_nav_settings_img)
        val settingsTv = findViewById<TextView>(R.id.tv_nav_settings_label)

        homeImg.setColorFilter(if (selectedIndex == 0) goldColor else secondaryColor)
        homeTv.setTextColor(if (selectedIndex == 0) goldColor else secondaryColor)

        createImg.setColorFilter(if (selectedIndex == 1) goldColor else secondaryColor)
        createTv.setTextColor(if (selectedIndex == 1) goldColor else secondaryColor)

        historyImg.setColorFilter(if (selectedIndex == 3) goldColor else secondaryColor)
        historyTv.setTextColor(if (selectedIndex == 3) goldColor else secondaryColor)

        settingsImg.setColorFilter(if (selectedIndex == 4) goldColor else secondaryColor)
        settingsTv.setTextColor(if (selectedIndex == 4) goldColor else secondaryColor)
    }
}
