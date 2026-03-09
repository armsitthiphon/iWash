package com.example.iwash.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.iwash.data.local.entity.User

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: User): Long

    @Update
    suspend fun update(user: User)

    @Delete
    suspend fun delete(user: User)

    @Query("SELECT * FROM user WHERE user_id = :userId AND delete_at IS NULL")
    suspend fun getUserById(userId: Int): User?

    @Query("SELECT * FROM user WHERE username = :username AND delete_at IS NULL")
    suspend fun getUserByUsername(username: String): User?

    @Query("SELECT * FROM user WHERE username = :username AND password = :password AND delete_at IS NULL")
    suspend fun login(username: String, password: String): User?

    @Query("SELECT * FROM user WHERE delete_at IS NULL ORDER BY created_at DESC")
    fun getAllUsers(): LiveData<List<User>>

    @Query("SELECT * FROM user WHERE user_type = :userType AND delete_at IS NULL ORDER BY created_at DESC")
    fun getUsersByType(userType: String): LiveData<List<User>>

    @Query("UPDATE user SET delete_at = :deleteAt WHERE user_id = :userId")
    suspend fun softDelete(userId: Int, deleteAt: Long = System.currentTimeMillis())
}