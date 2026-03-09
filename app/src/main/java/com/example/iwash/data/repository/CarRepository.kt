package com.example.iwash.data.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.iwash.data.local.dao.CarDao
import com.example.iwash.data.local.dao.CarTypeDao
import com.example.iwash.data.local.entity.Car
import com.example.iwash.data.local.entity.CarType
import com.example.iwash.data.remote.ApiClient
import com.example.iwash.data.remote.model.CarRequest
import kotlinx.coroutines.launch

class CarRepository(carDao: CarDao, carTypeDao: CarTypeDao) {

    private val apiService = ApiClient.apiService

    fun getCarsByUserId(userId: Int): LiveData<List<Car>> {
        val liveData = MutableLiveData<List<Car>>()

        // Call API in background
        kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val response = apiService.getCarsByUserId(userId)
                if (response.isSuccessful && response.body() != null) {
                    val apiCars = response.body()!!.data ?: emptyList()

                    // Convert API response to Car entities
                    val cars = apiCars.map { apiCar ->
                        Car(
                            carId = apiCar.car_id,
                            licensePlate = apiCar.license_plate,
                            color = apiCar.color,
                            brand = apiCar.brand,
                            model = apiCar.model,
                            cartypeId = apiCar.cartype_id,
                            userId = apiCar.user_id
                        )
                    }

                    liveData.postValue(cars)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                liveData.postValue(emptyList())
            }
        }

        return liveData
    }

    suspend fun insertCar(car: Car): Long {
        return try {
            val request = CarRequest(
                license_plate = car.licensePlate,
                color = car.color,
                brand = car.brand,
                model = car.model,
                cartype_id = car.cartypeId,
                user_id = car.userId
            )

            val response = apiService.addCar(request)

            if (response.isSuccessful && response.body() != null) {
                1L // Success
            } else {
                throw Exception("เพิ่มรถล้มเหลว")
            }
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun deleteCar(carId: Int) {
        try {
            val response = apiService.deleteCar(carId)

            if (!response.isSuccessful || response.body()?.error == true) {
                throw Exception("ลบรถล้มเหลว")
            }
        } catch (e: Exception) {
            throw e
        }
    }

    fun getAllCarTypes(): LiveData<List<CarType>> {
        val liveData = MutableLiveData<List<CarType>>()

        kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val response = apiService.getCarTypes()
                if (response.isSuccessful && response.body() != null) {
                    val apiCarTypes = response.body()!!.data ?: emptyList()

                    val carTypes = apiCarTypes.map { apiCarType ->
                        CarType(
                            cartypeId = apiCarType.cartype_id,
                            cartypeName = apiCarType.cartype_name,
                            description = apiCarType.description ?: ""
                        )
                    }

                    liveData.postValue(carTypes)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                liveData.postValue(emptyList())
            }
        }

        return liveData
    }

    suspend fun getAllCarTypesSync(): List<CarType> {
        return try {
            val response = apiService.getCarTypes()
            if (response.isSuccessful && response.body() != null) {
                val apiCarTypes = response.body()!!.data ?: emptyList()

                apiCarTypes.map { apiCarType ->
                    CarType(
                        cartypeId = apiCarType.cartype_id,
                        cartypeName = apiCarType.cartype_name,
                        description = apiCarType.description ?: ""
                    )
                }
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}