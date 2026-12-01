package com.gte.meterreadingceneco.main_feature.data

import com.gte.meterreadingceneco.change_password.domain.model.UpdatePasswordModel
import com.gte.meterreadingceneco.main_feature.data.remote.dto.LogoutDTO
import com.gte.meterreadingceneco.main_feature.data.remote.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface AccountApi {
    @POST("/service-accounts/accounts/login")
    suspend fun loginUser(
        @Header("Authorization") credentials: String
    ): UserDto
    @GET("/service-accounts/accounts/logout")
    suspend fun logoutUser(
        @Header("Authorization") credentials: String
    ): LogoutDTO
    @PUT("/service-accounts/accounts/update-password/{targetUserId}")
    suspend fun updatePassword(
        @Path("targetUserId") targetUserId: String,
        @Header("Authorization") token: String,
        @Body passwordData: UpdatePasswordModel
    ): LogoutDTO
}