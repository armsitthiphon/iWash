package com.example.iwash.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.iwash.data.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AuthRepository = AuthRepository()

    private val _loginResult = MutableLiveData<Result<Map<String, Any>>>()
    val loginResult: LiveData<Result<Map<String, Any>>> = _loginResult

    private val _registerResult = MutableLiveData<Result<Int>>()
    val registerResult: LiveData<Result<Int>> = _registerResult

    fun login(username: String, password: String) {
        viewModelScope.launch {
            try {
                val result = repository.login(username, password)
                _loginResult.value = result
            } catch (e: Exception) {
                _loginResult.value = Result.failure(e)
            }
        }
    }

    fun register(
        username: String,
        password: String,
        fullName: String,
        phone: String,
        email: String,
        userType: String = "User"
    ) {
        viewModelScope.launch {
            try {
                val result = repository.register(username, password, fullName, phone, email, userType)
                _registerResult.value = result
            } catch (e: Exception) {
                _registerResult.value = Result.failure(e)
            }
        }
    }
}