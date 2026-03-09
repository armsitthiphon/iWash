package com.example.iwash.ui.auth

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.example.iwash.databinding.ActivityRegisterBinding
import com.example.iwash.util.Constants
import com.example.iwash.viewmodel.AuthViewModel

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.registerResult.observe(this) { result ->
            result.onSuccess {
                Toast.makeText(this, "ลงทะเบียนสำเร็จ", Toast.LENGTH_SHORT).show()
                finish()
            }.onFailure { error ->
                Toast.makeText(this, error.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()
            val fullName = binding.etFullName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()

            // Validation
            if (username.isEmpty()) {
                binding.etUsername.error = "กรุณากรอกชื่อผู้ใช้"
                binding.etUsername.requestFocus()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                binding.etPassword.error = "กรุณากรอกรหัสผ่าน"
                binding.etPassword.requestFocus()
                return@setOnClickListener
            }

            if (password.length < 4) {
                binding.etPassword.error = "รหัสผ่านต้องมีอย่างน้อย 4 ตัวอักษร"
                binding.etPassword.requestFocus()
                return@setOnClickListener
            }

            if (confirmPassword.isEmpty()) {
                binding.etConfirmPassword.error = "กรุณายืนยันรหัสผ่าน"
                binding.etConfirmPassword.requestFocus()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                binding.etConfirmPassword.error = "รหัสผ่านไม่ตรงกัน"
                binding.etConfirmPassword.requestFocus()
                Toast.makeText(this, "รหัสผ่านไม่ตรงกัน", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (fullName.isEmpty()) {
                binding.etFullName.error = "กรุณากรอกชื่อ-นามสกุล"
                binding.etFullName.requestFocus()
                return@setOnClickListener
            }

            if (phone.isEmpty()) {
                binding.etPhone.error = "กรุณากรอกเบอร์โทรศัพท์"
                binding.etPhone.requestFocus()
                return@setOnClickListener
            }

            if (email.isEmpty()) {
                binding.etEmail.error = "กรุณากรอกอีเมล"
                binding.etEmail.requestFocus()
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.etEmail.error = "รูปแบบอีเมลไม่ถูกต้อง"
                binding.etEmail.requestFocus()
                return@setOnClickListener
            }

            // ทุกอย่างผ่าน → เรียก API
            viewModel.register(username, password, fullName, phone, email, Constants.USER_TYPE_USER)
        }

        binding.tvBackToLogin.setOnClickListener {
            finish()
        }
    }
}