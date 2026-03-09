package com.example.iwash.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.iwash.data.local.dao.*
import com.example.iwash.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        User::class,
        Employee::class,
        CarType::class,
        Car::class,
        Service::class,
        Booking::class,
        BookingService::class,
        Payment::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun carTypeDao(): CarTypeDao
    abstract fun carDao(): CarDao
    abstract fun serviceDao(): ServiceDao
    abstract fun bookingDao(): BookingDao
    abstract fun bookingServiceDao(): BookingServiceDao
    abstract fun paymentDao(): PaymentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "iwash_database"
                )
                    .addCallback(DatabaseCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(database)
                    }
                }
            }
        }

        private suspend fun populateDatabase(database: AppDatabase) {
            val userDao = database.userDao()
            val employeeDao = database.employeeDao()
            val carTypeDao = database.carTypeDao()
            val serviceDao = database.serviceDao()
            val carDao = database.carDao()

            // Insert Users
            val user1Id = userDao.insert(
                User(
                    username = "user1",
                    password = "1234",
                    fullName = "ทดสอบ นามสมมติ ต้น",
                    phone = "081-555-1234",
                    email = "user1@example.com",
                    userType = "User"
                )
            )

            userDao.insert(
                User(
                    username = "manager",
                    password = "1234",
                    fullName = "ผู้จัดการ ทดสอบ",
                    phone = "081-555-9999",
                    email = "manager@iwash.com",
                    userType = "Manager"
                )
            )

            // Insert Employees
            employeeDao.insert(
                Employee(
                    fullName = "พนักงาน A",
                    position = "ล้างรถ",
                    phone = "081-555-0001",
                    status = "Active"
                )
            )

            employeeDao.insert(
                Employee(
                    fullName = "พนักงาน B",
                    position = "ล้างรถ",
                    phone = "081-555-0002",
                    status = "Active"
                )
            )

            // Insert Car Types
            val carType1Id = carTypeDao.insert(
                CarType(
                    cartypeName = "รถเล็ก",
                    description = "Sedan, City Car"
                )
            )

            val carType2Id = carTypeDao.insert(
                CarType(
                    cartypeName = "รถกลาง",
                    description = "SUV, Crossover"
                )
            )

            carTypeDao.insert(
                CarType(
                    cartypeName = "รถใหญ่",
                    description = "Pickup, Van"
                )
            )

            // Insert Services
            serviceDao.insert(
                Service(
                    serviceName = "ล้างภายนอก",
                    description = "ล้างตัวถังภายนอก ล้างล้อ",
                    price = 100.0,
                    durationMinutes = 30
                )
            )

            serviceDao.insert(
                Service(
                    serviceName = "ล้างภายใน",
                    description = "ดูดฝุ่น เช็ดภายใน",
                    price = 150.0,
                    durationMinutes = 45
                )
            )

            serviceDao.insert(
                Service(
                    serviceName = "ล้างทั้งคัน",
                    description = "ล้างภายนอก + ภายใน",
                    price = 200.0,
                    durationMinutes = 60
                )
            )

            serviceDao.insert(
                Service(
                    serviceName = "ขัดเคลือบ",
                    description = "ขัดเคลือบสี เคลือบแว็กซ์",
                    price = 300.0,
                    durationMinutes = 90
                )
            )

            // Insert sample cars for user1
            carDao.insert(
                Car(
                    licensePlate = "กท 1234",
                    color = "ขาว",
                    brand = "Honda",
                    model = "Civic",
                    cartypeId = carType1Id.toInt(),
                    userId = user1Id.toInt()
                )
            )

            carDao.insert(
                Car(
                    licensePlate = "นม 1212",
                    color = "ดำ",
                    brand = "BMW",
                    model = "X1",
                    cartypeId = carType2Id.toInt(),
                    userId = user1Id.toInt()
                )
            )
        }
    }
}