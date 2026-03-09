package com.example.iwash.ui.user

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.iwash.data.remote.ApiClient
import com.example.iwash.data.remote.model.UpdateProfileRequest
import com.example.iwash.databinding.FragmentProfileBinding
import com.example.iwash.ui.auth.LoginActivity
import com.example.iwash.util.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileFragment : Fragment() {

    companion object {
        private const val TAG = "ProfileFragment"
    }

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager
    private var isEditMode = false
    private var isSaving = false

    // Store original values for cancel
    private var originalName = ""
    private var originalEmail = ""
    private var originalPhone = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())

        loadUserData()
        loadProfileFromApi()
        setupListeners()
    }

    private fun loadUserData() {
        val fullName = sessionManager.getFullName() ?: "-"
        binding.tvDisplayName.text = fullName
        binding.etFullName.setText(fullName)

        if (fullName.isNotEmpty() && fullName != "-") {
            binding.tvAvatarInitial.text = fullName.first().toString()
        }

        val userType = sessionManager.getUserType()
        binding.tvRole.text = when (userType) {
            "Manager" -> "ผู้จัดการ"
            "Employee" -> "พนักงาน"
            else -> "ลูกค้า"
        }
    }

    private fun loadProfileFromApi() {
        val userId = sessionManager.getUserId()

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.getProfile(userId)
                }

                if (_binding == null) return@launch

                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!.data
                    if (data != null) {
                        val fullName = data["full_name"]?.toString() ?: sessionManager.getFullName() ?: "-"
                        val email = data["email"]?.toString() ?: ""
                        val phone = data["phone"]?.toString() ?: ""

                        binding.tvDisplayName.text = fullName
                        binding.etFullName.setText(fullName)
                        binding.etEmail.setText(email)
                        binding.etPhone.setText(phone)

                        if (fullName.isNotEmpty() && fullName != "-") {
                            binding.tvAvatarInitial.text = fullName.first().toString()
                        }
                    }
                } else {
                    Log.e(TAG, "Profile API error: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load profile: ${e.message}", e)
            }
        }
    }

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }

        binding.btnEdit.setOnClickListener {
            enterEditMode()
        }

        binding.btnCancel.setOnClickListener {
            exitEditMode(save = false)
        }

        binding.btnSave.setOnClickListener {
            exitEditMode(save = true)
        }
    }

    private fun enterEditMode() {
        isEditMode = true

        originalName = binding.etFullName.text.toString()
        originalEmail = binding.etEmail.text.toString()
        originalPhone = binding.etPhone.text.toString()

        binding.etFullName.isEnabled = true
        binding.etEmail.isEnabled = true
        binding.etPhone.isEnabled = true

        binding.layoutEditButtons.visibility = View.VISIBLE
        binding.btnLogout.visibility = View.GONE
        binding.btnEdit.visibility = View.GONE
    }

    private fun exitEditMode(save: Boolean) {
        isEditMode = false

        if (!save) {
            binding.etFullName.setText(originalName)
            binding.etEmail.setText(originalEmail)
            binding.etPhone.setText(originalPhone)
        } else {
            val newName = binding.etFullName.text.toString().trim()
            val newEmail = binding.etEmail.text.toString().trim()
            val newPhone = binding.etPhone.text.toString().trim()

            binding.tvDisplayName.text = newName
            if (newName.isNotEmpty()) {
                binding.tvAvatarInitial.text = newName.first().toString()
            }

            saveProfileToApi(newName, newEmail, newPhone)
        }

        binding.etFullName.isEnabled = false
        binding.etEmail.isEnabled = false
        binding.etPhone.isEnabled = false

        binding.layoutEditButtons.visibility = View.GONE
        binding.btnLogout.visibility = View.VISIBLE
        binding.btnEdit.visibility = View.VISIBLE
    }

    private fun saveProfileToApi(name: String, email: String, phone: String) {
        if (isSaving) return
        isSaving = true

        val userId = sessionManager.getUserId()

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val request = UpdateProfileRequest(
                    full_name = name,
                    email = email,
                    phone = phone
                )

                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.updateProfile(userId, request)
                }

                isSaving = false
                if (response.isSuccessful && response.body()?.error != true) {
                    sessionManager.saveSession(
                        userId = userId,
                        username = sessionManager.getUsername() ?: "",
                        fullName = name,
                        userType = sessionManager.getUserType() ?: "User"
                    )
                    Toast.makeText(requireContext(), "บันทึกข้อมูลสำเร็จ", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "บันทึกไม่สำเร็จ", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                isSaving = false
                Log.e(TAG, "Failed to save profile: ${e.message}", e)
                sessionManager.saveSession(
                    userId = sessionManager.getUserId(),
                    username = sessionManager.getUsername() ?: "",
                    fullName = name,
                    userType = sessionManager.getUserType() ?: "User"
                )
                Toast.makeText(requireContext(), "บันทึกในเครื่องสำเร็จ", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showLogoutConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("ออกจากระบบ")
            .setMessage("คุณต้องการออกจากระบบหรือไม่?")
            .setPositiveButton("ออกจากระบบ") { _, _ ->
                logout()
            }
            .setNegativeButton("ยกเลิก", null)
            .show()
    }

    private fun logout() {
        sessionManager.clearSession()

        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
