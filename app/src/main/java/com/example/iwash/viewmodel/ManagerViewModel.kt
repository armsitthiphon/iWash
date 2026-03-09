package com.example.iwash.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.iwash.data.local.AppDatabase
import com.example.iwash.data.local.entity.Employee
import com.example.iwash.data.local.entity.Service
import com.example.iwash.data.repository.EmployeeRepository
import kotlinx.coroutines.launch

class ManagerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: EmployeeRepository
    private val _operationResult = MutableLiveData<Result<Boolean>>()
    val operationResult: LiveData<Result<Boolean>> = _operationResult

    init {
        repository = EmployeeRepository()
    }

    // Employee Management
    fun getAllEmployees(): LiveData<List<Employee>> {
        return repository.getAllEmployees()
    }

    fun getActiveEmployees(): LiveData<List<Employee>> {
        return repository.getActiveEmployees()
    }

    fun addEmployee(employee: Employee) {
        viewModelScope.launch {
            try {
                repository.insertEmployee(employee)
                _operationResult.value = Result.success(true)
            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            }
        }
    }

    fun updateEmployee(employee: Employee) {
        viewModelScope.launch {
            try {
                repository.updateEmployee(employee)
                _operationResult.value = Result.success(true)
            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            }
        }
    }

    fun deleteEmployee(employeeId: Int) {
        viewModelScope.launch {
            try {
                repository.deleteEmployee(employeeId)
                _operationResult.value = Result.success(true)
            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            }
        }
    }

    // Service Management
    fun getAllServices(): LiveData<List<Service>> {
        return repository.getAllServices()
    }

    fun addService(service: Service) {
        viewModelScope.launch {
            try {
                repository.insertService(service)
                _operationResult.value = Result.success(true)
            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            }
        }
    }

    fun updateService(service: Service) {
        viewModelScope.launch {
            try {
                repository.updateService(service)
                _operationResult.value = Result.success(true)
            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            }
        }
    }

    fun deleteService(serviceId: Int) {
        viewModelScope.launch {
            try {
                repository.deleteService(serviceId)
                _operationResult.value = Result.success(true)
            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            }
        }
    }
}