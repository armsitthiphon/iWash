package com.example.iwash.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.iwash.data.local.AppDatabase
import com.example.iwash.data.local.entity.Car
import com.example.iwash.data.local.entity.CarType
import com.example.iwash.data.repository.CarRepository
import kotlinx.coroutines.launch

class CarViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CarRepository
    private val _addCarResult = MutableLiveData<Result<Long>>()
    val addCarResult: LiveData<Result<Long>> = _addCarResult

    init {
        val database = AppDatabase.getDatabase(application)
        repository = CarRepository(database.carDao(), database.carTypeDao())
    }

    fun getCarsByUserId(userId: Int): LiveData<List<Car>> {
        return repository.getCarsByUserId(userId)
    }

    fun getAllCarTypes(): LiveData<List<CarType>> {
        return repository.getAllCarTypes()
    }

    fun addCar(car: Car) {
        viewModelScope.launch {
            try {
                val carId = repository.insertCar(car)
                _addCarResult.value = Result.success(carId)
            } catch (e: Exception) {
                _addCarResult.value = Result.failure(e)
            }
        }
    }

    fun deleteCar(carId: Int) {
        viewModelScope.launch {
            try {
                repository.deleteCar(carId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}