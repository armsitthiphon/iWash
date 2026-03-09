package com.example.iwash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.iwash.ui.auth.LoginActivity
import com.example.iwash.ui.user.UserMainActivity
import com.example.iwash.ui.manager.ManagerMainActivity
import com.example.iwash.ui.employee.EmployeeMainActivity
import com.example.iwash.util.Constants
import com.example.iwash.util.SessionManager


class MainActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sessionManager = SessionManager(this)

        // Delay 2 seconds then check session
        Handler(Looper.getMainLooper()).postDelayed({
            checkSession()
        }, 2000)
    }

    private fun checkSession() {
        if (sessionManager.isLoggedIn()) {
            // Navigate based on user type
            when (sessionManager.getUserType()) {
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
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
        }
        finish()
    }
}