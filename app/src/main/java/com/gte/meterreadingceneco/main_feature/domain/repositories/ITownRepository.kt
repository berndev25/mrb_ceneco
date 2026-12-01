package com.gte.meterreadingceneco.main_feature.domain.repositories

import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Town
import kotlinx.coroutines.flow.Flow

interface ITownRepository {
    suspend fun fetchTown(token:String,pageNo:Int,pageSize:Int,townCode:String,requestTag:String): Flow<ApiResponse<Results>>
    suspend fun getTowns(townCode:String):List<Town>
    suspend fun deleteTowns()
    suspend fun clearKeysTowns()
}