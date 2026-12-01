package com.gte.meterreadingceneco.main_feature.domain.repositories

import androidx.lifecycle.LiveData
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.data.local.entity.FoundMetersEntity
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadFoundModel
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import kotlinx.coroutines.flow.Flow

interface IFoundRepository {

    suspend fun insertReading(reading: FoundMetersEntity)
    fun getFoundMeters(): LiveData<List<FoundMetersEntity>>
    suspend fun getFoundMetersCount(): Int
    suspend fun updateUploadStatus(meterSerial:String)
    fun deleteFoundMeter()
    fun clearKeys()

    suspend fun uploadFoundMeters(data: UploadFoundModel, token:String) : Flow<ApiResponse<Results>>
}