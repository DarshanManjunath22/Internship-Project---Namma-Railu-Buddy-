package com.nammarailu.buddy.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.nammarailu.buddy.databinding.ActivityLoginBinding
import com.nammarailu.buddy.ui.onboarding.OnboardingActivity

/**
 * Simplified login: accepts a phone number and creates an anonymous Firebase session.
 * A real build would wire up Phone OTP / Google Sign-In here. UI is ready for that upgrade.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnContinue.setOnClickListener {
            val phone = binding.etPhone.text?.toString()?.trim().orEmpty()
            if (phone.length < 10) {
                Toast.makeText(this, "Enter a valid phone number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // If Firebase is configured, sign in anonymously. Otherwise just proceed.
            val proceed = {
                startActivity(Intent(this, OnboardingActivity::class.java))
                finish()
            }
            runCatching {
                FirebaseAuth.getInstance().signInAnonymously()
                    .addOnCompleteListener { proceed() }
            }.onFailure { proceed() }
        }
    }
}
