package com.example.pocketflagshipstore.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pocketflagshipstore.R
import com.example.pocketflagshipstore.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var isSignUpMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text?.toString()?.trim() ?: ""
            val password = binding.etPassword.text?.toString()?.trim() ?: ""

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "請輸入電子郵件與密碼", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val userName = email.substringBefore("@")
            Toast.makeText(this, "登入成功！歡迎回到口袋旗艦店", Toast.LENGTH_SHORT).show()
            navigateToMain(userName)
        }

        binding.btnGuestLogin.setOnClickListener {
            Toast.makeText(this, "以訪客身份進入口袋旗艦店", Toast.LENGTH_SHORT).show()
            navigateToMain("訪客 (Guest)")
        }

        binding.tvToggleMode.setOnClickListener {
            isSignUpMode = !isSignUpMode
            if (isSignUpMode) {
                binding.tvLoginTitle.text = "建立口袋帳號"
                binding.btnLogin.text = getString(R.string.btn_signup)
                binding.tvToggleMode.text = getString(R.string.toggle_login)
            } else {
                binding.tvLoginTitle.text = getString(R.string.welcome_back)
                binding.btnLogin.text = getString(R.string.btn_login)
                binding.tvToggleMode.text = getString(R.string.toggle_signup)
            }
        }
    }

    private fun navigateToMain(username: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("EXTRA_USER_NAME", username)
        }
        startActivity(intent)
        finish()
    }
}
