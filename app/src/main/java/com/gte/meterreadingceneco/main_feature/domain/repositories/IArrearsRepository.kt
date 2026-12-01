package com.gte.meterreadingceneco.main_feature.domain.repositories

import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.data.local.entity.ArrearsEntity
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import kotlinx.coroutines.flow.Flow

interface IArrearsRepository {

    suspend fun fetchArrears(token:String,accountId:String,pageNo:Int, pageSize:Int,
                             txnStatus:String,requestTag:String): Flow<ApiResponse<Results>>
    suspend fun insertArrears(data: ArrearsEntity)
    suspend fun getArrears(accountId:String):List<ArrearsEntity>
    suspend fun deleteAllArrears()
    suspend fun clearKeysArrears()
}