package com.gte.meterreadingceneco.main_feature.domain.repositories
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.domain.models.AverageConsumtionResult
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.presentation.data_model.AverageConsumption
import kotlinx.coroutines.flow.Flow

interface IAveragingRepository {
    suspend fun fetchAveraging(token:String,reference:String,pageNo:Int,pageSize:Int,requestTag:String):Flow<ApiResponse<Results>>
    suspend fun deleteAllAveraging()
    suspend fun clearKeysAveraging()
    suspend fun getAveraging(accountId:String):List<AverageConsumption>
    suspend fun averageConsumption(accountId:String): List<AverageConsumption>
    suspend fun averageChecker(consumptionList: List<AverageConsumption>): AverageConsumtionResult
}