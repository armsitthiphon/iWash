package com.example.iwash.ui.user

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.iwash.databinding.FragmentHomeBinding
import com.example.iwash.util.SessionManager

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())

        loadUserData()
        setupListeners()
    }

    private fun loadUserData() {
        val fullName = sessionManager.getFullName() ?: "ผู้ใช้งาน"
        binding.tvUserName.text = fullName

        // Show first character of name as avatar initial
        val initial = fullName.firstOrNull()?.uppercaseChar()?.toString() ?: "U"
        binding.tvAvatar.text = initial
    }

    private fun setupListeners() {
        binding.btnBookNow.setOnClickListener {
            (requireActivity() as UserMainActivity).navigateToBooking()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
