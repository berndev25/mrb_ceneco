package com.gte.meterreadingceneco.change_password.domain.repository

import com.gte.meterreadingceneco.change_password.domain.model.UpdatePasswordModel
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import kotlinx.coroutines.flow.Flow

interface IUpdatePassword {
    suspend fun updatePassword(token:String,userId:String,data: UpdatePasswordModel): Flow<ApiResponse<Results>>
}