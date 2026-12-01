package com.gte.meterreadingceneco.main_feature.domain.repositories

import androidx.lifecycle.LiveData
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.data.local.entity.RemarksEntity
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.presentation.data_model.FieldRemarks
import kotlinx.coroutines.flow.Flow

interface IRemarksRepository {
    suspend fun fetchRemarks(token:String,pageNo:Int,pageSize:Int,requestTag:String): Flow<ApiResponse<Results>>
    suspend fun insertRemarks(remarksModel: RemarksEntity)
    suspend fun deleteRemarks()
    suspend fun clearKeysRemarks()
    fun remarksListLive(): LiveData<List<RemarksEntity>>
    fun remarks(list: List<FieldRemarks>): ArrayList<String>
}