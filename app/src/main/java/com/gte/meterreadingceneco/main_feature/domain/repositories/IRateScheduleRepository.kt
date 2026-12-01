package com.gte.meterreadingceneco.main_feature.domain.repositories

import androidx.lifecycle.LiveData
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesSchedulesEntity
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSchedules
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSegment
import kotlinx.coroutines.flow.Flow

interface IRateScheduleRepository {
    suspend fun fetchRateSchedule(token:String,pageNo:Int,pageSize:Int,accountClassification:String,billMonth:String,requestTag:String):Flow<ApiResponse<Results>>
    suspend fun insertRateSchedule(model: RatesSchedulesEntity)
    fun deleteRateSchedule()
    fun clearKeysRateSchedule()
    fun getRateScheduleLiveData(): LiveData<List<RatesSchedulesEntity>>
    suspend fun getRateSchedule(rateCode:String,accountClassification:String):List<RateSchedules>
    fun getRateScheduleSegment(rateCode:String,accountClassification:String):List<RateSegment>
    suspend fun rateComponentSubjectToExport(rateCode:String,accountClassification:String):List<RateSchedules>
    suspend fun getRateScheduleGroupByAccClassification(): List<RateSchedules>
}