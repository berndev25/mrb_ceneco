package com.gte.meterreadingceneco.main_feature.presentation.viewmodels

import androidx.lifecycle.*
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesChargeEntity
import com.gte.meterreadingceneco.main_feature.data.local.entity.RatesSchedulesEntity
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRateScheduleRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSchedules
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSegment
import com.gte.meterreadingceneco.main_feature.presentation.data_model.ResponseState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RateScheduleViewModel @Inject constructor(
    private val repository: IRateScheduleRepository
    ):ViewModel() {
    // number of route assignment
    // set from download fragment
    //var assignmentCount: Int = 0
    var downloadCompleteCountPerAssignement: Int = 0
    var pageSizeDownloaded:Int = 0
    var listRateScheduleGroupByAccClassification:List<RateSchedules> = emptyList()

    var rateSchedule:List<RateSchedules> = emptyList()
    var rateCharges = MutableLiveData<List<RatesChargeEntity>>()


    // version dagger
    var apiStateProgress = MutableLiveData<ResponseState>()
    var totalAssignRoutes: Int = 0

    fun clearTable() {
        resetCount()
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteRateSchedule()
            repository.clearKeysRateSchedule()
        }
    }
    fun getRateScheduleSegment(
    rateCode: String,
    accountClassification: String
    ): List<RateSegment> = repository.getRateScheduleSegment(rateCode,accountClassification)
    suspend fun getRateSchedule(rateCode:String,accountClassification:String):List<RateSchedules> = repository.getRateSchedule(rateCode,accountClassification)
    fun getRateScheduleLiveData():LiveData<List<RatesSchedulesEntity>> = repository.getRateScheduleLiveData()
    suspend fun getRateScheduleGroupByAccClassification() = repository.getRateScheduleGroupByAccClassification()
    private fun resetCount() {
        pageSizeDownloaded = 0
        downloadCompleteCountPerAssignement = 0
        totalAssignRoutes = 0
        try {
            apiStateProgress.value = ResponseState(
                statusState = EnumClass.RESPONSE_STATUS.RESET,
                message = "",
                statusCode = "",
                isFinish = false,
                action = ""
            )
        }catch (e:IllegalStateException){
            e.printStackTrace()
        }
    }

    //region fetchRateSchedule
    fun fetchRateSchedule(token:String,pageNo:Int,accountClassification:String,billMonth:String){
        viewModelScope.launch(Dispatchers.IO) {

            repository.fetchRateSchedule(
                token = token,
                pageNo = pageNo,
                pageSize = 100,
                accountClassification = accountClassification,
                billMonth = billMonth,
                "fetchRateSchedule").map {
                    result ->

                when(result) {
                    is ApiResponse.Success -> {
                        val dataSize = result.data?.dataCount ?: 0
                        pageSizeDownloaded += dataSize
                        if(dataSize > 0) {
                            apiStateProgress.postValue(
                                ResponseState(
                                    statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                    message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                    statusCode = result.data?.responseCode ?: ConstantData.API_SUCCESS_CODE.toString(),
                                    isFinish = false,
                                    action = "fetchRateSchedule"
                                )
                            )
                            fetchRateSchedule(token, pageNo+1, accountClassification, billMonth)
                        }else{
                            downloadCompleteCountPerAssignement += 1
                            apiStateProgress.postValue(
                                ResponseState(
                                    statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                    message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                    statusCode = result.data?.responseCode ?: ConstantData.API_SUCCESS_CODE.toString(),
                                    isFinish = true,
                                    action = "fetchRateSchedule"
                                )
                            )
                        }
                    }
                    is ApiResponse.Error -> {
                        apiStateProgress.postValue(
                                    ResponseState(
                                        statusState = EnumClass.RESPONSE_STATUS.ERROR,
                                        message = ConstantData.RESPONSE_ERROR_MESSAGE,
                                        statusCode = result.data?.responseCode ?: ConstantData.INTERNAL_ERROR_CODE,
                                        isFinish = true,
                                        action = "fetchRateSchedule"
                                    )
                                )
                    }
                     else -> {}
                }
            }.launchIn(this)
        }
    }
    //endregion
}