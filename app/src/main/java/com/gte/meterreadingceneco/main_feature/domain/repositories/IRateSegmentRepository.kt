package com.gte.meterreadingceneco.main_feature.domain.repositories

import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSegmentModel
import kotlinx.coroutines.flow.Flow

interface IRateSegmentRepository {
    suspend fun fetchRateSegment(token:String,requestTag:String) : Flow<ApiResponse<Results>>
    suspend fun getSegment():List<RateSegmentModel>
    suspend fun deleteSegment()
    suspend fun clearKeysSegment()
}