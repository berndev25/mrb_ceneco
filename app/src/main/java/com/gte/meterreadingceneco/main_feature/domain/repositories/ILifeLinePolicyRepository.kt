package com.gte.meterreadingceneco.main_feature.domain.repositories

import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.presentation.data_model.LifeLineModel
import kotlinx.coroutines.flow.Flow

interface ILifeLinePolicyRepository {
    suspend fun fetchLifeLinePolicy(token:String,pageNo:Int,pageSize:Int,accountClassification:String,requestTag:String): Flow<ApiResponse<Results>>
    suspend fun deleteLifeLinePolicy()
    suspend fun clearKeysLifeLinePolicy()
    suspend fun getLifeLinePolicy(classification: String,kwh:Double): LifeLineModel?
}