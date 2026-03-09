package com.example.iwash.ui.user

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.iwash.R
import com.example.iwash.databinding.ActivityUserMainBinding

class UserMainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "UserMainActivity"
    }

    private lateinit var binding: ActivityUserMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ปิด edge-to-edge เพื่อให้ content ไม่ทับ status bar / nav bar
        WindowCompat.setDecorFitsSystemWindows(window, true)

        binding = ActivityUserMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // จัดการ WindowInsets ให้ fragment_container ไม่ทับ system bars
        ViewCompat.setOnApplyWindowInsetsListener(binding.fragmentContainer) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, insets.top, 0, 0)
            windowInsets
        }

        // Set default fragment to Home
        loadFragment(HomeFragment())
        binding.bottomNavigation.selectedItemId = R.id.nav_home

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.nav_booking -> {
                    loadFragment(BookingFragment())
                    true
                }
                R.id.nav_my_car -> {
                    loadFragment(MyCarFragment())
                    true
                }
                R.id.nav_history -> {
                    loadFragment(HistoryFragment())
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    fun navigateToBooking() {
        binding.bottomNavigation.selectedItemId = R.id.nav_booking
    }

    private fun loadFragment(fragment: Fragment) {
        try {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commitAllowingStateLoss()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load fragment: ${fragment.javaClass.simpleName}", e)
            Toast.makeText(this, "เกิดข้อผิดพลาด: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
