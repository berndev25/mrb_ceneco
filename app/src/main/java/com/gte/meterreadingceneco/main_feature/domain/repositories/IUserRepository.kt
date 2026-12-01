package com.gte.meterreadingceneco.main_feature.domain.repositories
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.data.local.entity.UserEntity
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.presentation.data_model.ReaderDevice
import com.gte.meterreadingceneco.main_feature.presentation.data_model.UserModel
import kotlinx.coroutines.flow.Flow


interface IUserRepository {
    suspend fun fetchUser(userName:String, password:String, requestTag: String) : Flow<ApiResponse<Results>>
    suspend fun fetchReaderDevice(token:String,userId:String,requestTag:String) : Flow<ApiResponse<Results>>
    suspend fun logoutUser(token:String) : Flow<ApiResponse<Results>>
    suspend fun getUser(): UserModel?
    suspend fun updateUser(userEntity: UserEntity)
    suspend fun getReader(): ReaderDevice?
}