package com.gte.meterreadingceneco.main_feature.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.gte.meterreadingceneco.main_feature.data.local.entity.ReaderDeviceEntity
import com.gte.meterreadingceneco.main_feature.data.local.entity.UserEntity

@Dao
interface UserDao {
    //USER
    @Query("SELECT * FROM user")
    fun getUser(): UserEntity?

    @Insert
    suspend fun saveUser(userEntity: UserEntity)

    @Update
    fun updateUser(userEntity: UserEntity)

    @Query("DELETE FROM user")
    suspend fun deleteUser()
    @Query("DELETE FROM sqlite_sequence WHERE name = 'user' ")
    suspend fun clearKeysUser()

    //DEVICE READER
    @Query("SELECT * FROM reader_device")
    fun getReader(): ReaderDeviceEntity?

    @Insert
    suspend fun saveReader(data: ReaderDeviceEntity)

    @Update
    fun updateReader(userModel: ReaderDeviceEntity)

    @Query("DELETE FROM reader_device")
    suspend fun deleteReader()

    @Query("DELETE FROM sqlite_sequence WHERE name = 'reader_device' ")
    suspend fun clearKeysReader()
}