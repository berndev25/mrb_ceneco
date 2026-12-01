package com.gte.meterreadingceneco.main_feature.domain.repositories

import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import kotlinx.coroutines.flow.Flow


interface IRemoteThresholdRepository {
    suspend fun fetchThreshold(token:String): Flow<ApiResponse<Results>>
}