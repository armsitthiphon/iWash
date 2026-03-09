package com.example.iwash.ui.user

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.iwash.data.remote.ApiClient
import com.example.iwash.databinding.FragmentHistoryBinding
import com.example.iwash.ui.user.adapter.BookingHistoryAdapter
import com.example.iwash.util.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryFragment : Fragment() {

    companion object {
        private const val TAG = "HistoryFragment"
    }

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager
    private lateinit var historyAdapter: BookingHistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())

        setupRecyclerView()
        loadBookings()
    }

    private fun setupRecyclerView() {
        historyAdapter = BookingHistoryAdapter()
        binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHistory.adapter = historyAdapter
    }

    private fun loadBookings() {
        val userId = sessionManager.getUserId()
        Log.d(TAG, "Loading bookings for userId: $userId")

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.getBookingsByUserId(userId)
                }

                if (_binding == null) return@launch

                if (response.isSuccessful && response.body() != null) {
                    val bookings = response.body()!!.data ?: emptyList()
                    Log.d(TAG, "Loaded ${bookings.size} bookings")
                    bookings.forEach { b ->
                        Log.d(TAG, "Booking #${b.booking_id}: total_price=${b.total_price}, services=${b.services?.map { "${it.service_name}:${it.price}/${it.sub_total}" }}")
                    }

                    historyAdapter.submitList(bookings)
                    updateEmptyState(bookings.isEmpty())
                } else {
                    Log.e(TAG, "API error: ${response.code()}")
                    updateEmptyState(true)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load bookings: ${e.message}", e)
                if (_binding != null) {
                    updateEmptyState(true)
                }
            }
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        if (_binding == null) return
        binding.rvHistory.visibility = if (isEmpty) View.GONE else View.VISIBLE
        binding.layoutEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
