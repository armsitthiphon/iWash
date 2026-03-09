package com.example.iwash.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.example.iwash.databinding.ActivityLoginBinding
import com.example.iwash.ui.user.UserMainActivity
import com.example.iwash.ui.manager.ManagerMainActivity
import com.example.iwash.ui.employee.EmployeeMainActivity
import com.example.iwash.util.Constants
import com.example.iwash.util.SessionManager
import com.example.iwash.viewmodel.AuthViewModel
import kotlin.jvm.java

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels()
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.loginResult.observe(this) { result ->
            result.onSuccess { data ->
                // Save session
                sessionManager.saveSession(
                    userId = data["user_id"] as Int,
                    username = data["username"] as String,
                    fullName = data["full_name"] as String,
                    userType = data["user_type"] as String
                )

                // Navigate based on user type
                when (data["user_type"] as String) {
                    Constants.USER_TYPE_USER -> {
                        startActivity(Intent(this, UserMainActivity::class.java))
                    }
                    Constants.USER_TYPE_MANAGER -> {
                        startActivity(Intent(this, ManagerMainActivity::class.java))
                    }
                    Constants.USER_TYPE_EMPLOYEE -> {
                        startActivity(Intent(this, EmployeeMainActivity::class.java))
                    }
                }
                finish()
            }.onFailure { error ->
                Toast.makeText(this, error.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.login(username, password)
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}