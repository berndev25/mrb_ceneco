package com.gte.meterreadingceneco.main_feature.domain.repositories

import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.data.local.entity.PolicyEntity
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.presentation.data_model.SeniorPolicy
import kotlinx.coroutines.flow.Flow

interface ISeniorPolicyRepository {

    suspend fun fetchSeniorPolicy(token:String,pageNo:Int,pageSize:Int,accClassification: String,requestTag:String): Flow<ApiResponse<Results>>
    suspend fun savePolicy(policy: PolicyEntity)
    suspend fun deletePolicy()
    suspend fun clearKeysPolicy()
    suspend fun getSeniorPolicy(subClassification:String):List<SeniorPolicy>
    suspend fun getPolicyAccClass(accClassification:String):List<SeniorPolicy>

}