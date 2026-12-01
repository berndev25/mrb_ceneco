package com.gte.meterreadingceneco.tax_2306_2307.domain.repository

import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import kotlinx.coroutines.flow.Flow


interface IRemoteTaxComponentRepository {
    suspend fun fetchTaxComponent(token: String, pageNo:Int,pageSize: Int) : Flow<ApiResponse<Results>>
}