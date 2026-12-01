package com.gte.meterreadingceneco.main_feature.data

import com.gte.meterreadingceneco.main_feature.data.remote.dto.ReaderDetailDto
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface AdminApi {
    @GET("/service-admin/devices/reader?")
    suspend fun fetchReader(
        @Query("UserId") userId:String,
        @Query("page_no") pageNo: Int,
        @Query("page_size") page_size: Int,
        @Query("IsActive") isActive:String,
        @Header("Authorization") token: String
    ): ReaderDetailDto
}

