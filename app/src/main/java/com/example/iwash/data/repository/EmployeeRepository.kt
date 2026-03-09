package com.example.iwash.data.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.iwash.data.local.entity.Employee
import com.example.iwash.data.local.entity.Service
import com.example.iwash.data.remote.ApiClient
import com.example.iwash.data.remote.model.EmployeeRequest
import com.example.iwash.data.remote.model.ServiceRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class EmployeeRepository {

    private val apiService = ApiClient.apiService

    fun getAllEmployees(): LiveData<List<Employee>> {
        val liveData = MutableLiveData<List<Employee>>()

        GlobalScope.launch(Dispatchers.IO) {
            try {
                val response = apiService.getEmployees()
                if (response.isSuccessful && response.body() != null) {
                    val apiEmployees = response.body()!!.data ?: emptyList()

                    val employees = apiEmployees.map { apiEmployee ->
                        Employee(
                            employeeId = apiEmployee.employee_id,
                            fullName = apiEmployee.full_name,
                            position = apiEmployee.position,
                            phone = apiEmployee.phone,
                            status = apiEmployee.status
                        )
                    }

                    liveData.postValue(employees)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                liveData.postValue(emptyList())
            }
        }

        return liveData
    }

    fun getActiveEmployees(): LiveData<List<Employee>> {
        return getAllEmployees() // API already filters by Active status
    }

    fun getAllServices(): LiveData<List<Service>> {
        val liveData = MutableLiveData<List<Service>>()

        GlobalScope.launch(Dispatchers.IO) {
            try {
                val response = apiService.getServices()
                if (response.isSuccessful && response.body() != null) {
                    val apiServices = response.body()!!.data ?: emptyList()

                    val services = apiServices.map { apiService ->
                        Service(
                            serviceId = apiService.service_id,
                            serviceName = apiService.service_name,
                            description = apiService.description ?: "",
                            price = apiService.price,
                            durationMinutes = apiService.duration_minutes
                        )
                    }

                    liveData.postValue(services)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                liveData.postValue(emptyList())
            }
        }

        return liveData
    }

    suspend fun insertEmployee(employee: Employee): Long {
        return try {
            val request = EmployeeRequest(
                full_name = employee.fullName,
                position = employee.position,
                phone = employee.phone,
                status = employee.status
            )

            val response = ApiClient.apiService.addEmployee(request)

            if (response.isSuccessful && response.body() != null) {
                1L // Success
            } else {
                throw Exception("เพิ่มพนักงานล้มเหลว")
            }
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun updateEmployee(employee: Employee) {
        try {
            val request = EmployeeRequest(
                full_name = employee.fullName,
                position = employee.position,
                phone = employee.phone,
                status = employee.status
            )

            val response = ApiClient.apiService.updateEmployee(employee.employeeId, request)

            if (!response.isSuccessful || response.body()?.error == true) {
                throw Exception("แก้ไขพนักงานล้มเหลว")
            }
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun deleteEmployee(employeeId: Int) {
        try {
            val response = ApiClient.apiService.deleteEmployee(employeeId)

            if (!response.isSuccessful || response.body()?.error == true) {
                throw Exception("ลบพนักงานล้มเหลว")
            }
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun insertService(service: Service): Long {
        return try {
            val request = ServiceRequest(
                service_name = service.serviceName,
                description = service.description,
                price = service.price,
                duration_minutes = service.durationMinutes
            )

            val response = ApiClient.apiService.addService(request)

            if (response.isSuccessful && response.body() != null) {
                1L // Success
            } else {
                throw Exception("เพิ่มบริการล้มเหลว")
            }
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun updateService(service: Service) {
        try {
            val request = ServiceRequest(
                service_name = service.serviceName,
                description = service.description,
                price = service.price,
                duration_minutes = service.durationMinutes
            )

            val response = ApiClient.apiService.updateService(service.serviceId, request)

            if (!response.isSuccessful || response.body()?.error == true) {
                throw Exception("แก้ไขบริการล้มเหลว")
            }
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun deleteService(serviceId: Int) {
        try {
            val response = ApiClient.apiService.deleteService(serviceId)

            if (!response.isSuccessful || response.body()?.error == true) {
                throw Exception("ลบบริการล้มเหลว")
            }
        } catch (e: Exception) {
            throw e
        }
    }
}