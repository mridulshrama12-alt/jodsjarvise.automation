package com.jarvislite.assistant.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.jarvislite.assistant.databinding.ActivityLoginBinding

/**
 * A basic local login screen gating access to the app.
 *
 * IMPORTANT — be clear-eyed about what this is: it's a UI lock for your own
 * device, not real security. The credentials are stored in plain text in the
 * app's source code, so anyone with the source (or a decompiler) can read
 * them. That's fine for "stop my little brother from poking the app," but
 * don't rely on this to protect anything actually sensitive.
 */
class LoginActivity : AppCompatActivity() {

    // Change these to whatever you like before building.
    private val validUsername = "mridul"
    private val validPassword = "1212rr"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.loginButton.setOnClickListener {
            val user = binding.usernameInput.text.toString().trim()
            val pass = binding.passwordInput.text.toString()

            if (user == validUsername && pass == validPassword) {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                binding.loginError.text = "Invalid username or password."
            }
        }
    }
}
