package com.nammarailu.buddy.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.nammarailu.buddy.NammaRailuApp
import com.nammarailu.buddy.ui.login.LoginActivity
import com.nammarailu.buddy.ui.onboarding.OnboardingActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Single-splash entry point.
 *
 * SplashActivity does NOT call setContentView and has no UI of its own. The
 * AndroidX SplashScreen compat library (Theme.SplashScreen + installSplashScreen)
 * draws the branded splash (railway red + white train icon) for the entire
 * lifetime of this Activity, then hands off directly to Login / Onboarding /
 * Main. The user sees a single, continuous splash from launch to navigation
 * — no second screen, no visible transition.
 */
class SplashActivity : AppCompatActivity() {

    @Volatile private var keepSplashOnScreen = true

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must be called BEFORE super.onCreate() so the compat library can hook
        // the window before any content is drawn.
        val splashScreen = installSplashScreen()
        // Hold the splash visible until we have decided where to navigate.
        splashScreen.setKeepOnScreenCondition { keepSplashOnScreen }
        // Skip the splash exit animation — we are starting another Activity
        // immediately, so a separate fade-out would look like a second screen.
        splashScreen.setOnExitAnimationListener { provider -> provider.remove() }

        super.onCreate(savedInstanceState)
        // Intentionally no setContentView: this Activity is invisible.

        lifecycleScope.launch {
            delay(600) // brief, branded splash dwell time (preserved)
            val prefs = NammaRailuApp.instance.userPrefs.snapshot.first()
            val user = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
            val next = when {
                user == null -> LoginActivity::class.java
                !prefs.onboarded -> OnboardingActivity::class.java
                else -> MainActivity::class.java
            }
            keepSplashOnScreen = false
            startActivity(Intent(this@SplashActivity, next))
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }
    }
}
