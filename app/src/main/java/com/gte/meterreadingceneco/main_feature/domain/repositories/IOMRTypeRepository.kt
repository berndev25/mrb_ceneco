package com.gte.meterreadingceneco.main_feature.domain.repositories
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.presentation.data_model.OmrTypeModel
import kotlinx.coroutines.flow.Flow

interface IOMRTypeRepository {
    suspend fun fetchOMRType(token:String,requestTag:String) : Flow<ApiResponse<Results>>
    fun getOMRRequestType():List<OmrTypeModel>
    suspend fun deleteOMRType()
    suspend fun clearKeysOMRType()
}