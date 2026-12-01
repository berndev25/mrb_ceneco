package com.gte.meterreadingceneco.main_feature.presentation.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.domain.models.AverageConsumtionResult
import com.gte.meterreadingceneco.main_feature.domain.repositories.IAveragingRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.ResponseState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AveragingViewModel @Inject constructor(
    private val repository: IAveragingRepository
):ViewModel(){

    var apiStateProgress = MutableLiveData<ResponseState>()
    var pageSizeAverageConsumption:Int = 0
    var averagingPerAccountDownloaded:Int = 0

    fun clearTable() {
        resetCount()
        viewModelScope.launch(Dispatchers.IO){
            repository.deleteAllAveraging()
            repository.clearKeysAveraging()
        }
    }

    suspend fun averageConsumption(accountId:String): AverageConsumtionResult? {
        val consumptionList = repository.averageConsumption(accountId)
        return repository.averageChecker(consumptionList)
    }
    private fun resetCount() {
        pageSizeAverageConsumption = 0
        averagingPerAccountDownloaded = 0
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

    //region fetch averaging
    fun fetchAveraging(token: String, reference: String, pageNo: Int) {
        viewModelScope.launch {
            repository.fetchAveraging(
                token = token,
                reference = reference,
                pageNo = pageNo,
                pageSize = 3,
                requestTag = "fetchAveraging").map {
                    result ->
                when(result) {
                    is ApiResponse.Success -> {
                        val dataSize = result.data?.dataCount ?: 0
                        pageSizeAverageConsumption += dataSize
                        averagingPerAccountDownloaded += 1
                        viewModelScope.launch(Dispatchers.Main) {
                            apiStateProgress.value = ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                statusCode = ConstantData.SUCESS_CODE,
                                isFinish = true,
                                action = "fetchAveraging"
                            )
                        }
                    }

                    is ApiResponse.Error -> {
                        viewModelScope.launch(Dispatchers.Main) {
                            apiStateProgress.value = ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.ERROR,
                                message = result.data?.message ?: ConstantData.RESPONSE_ERROR_MESSAGE,
                                statusCode = result.data?.responseCode ?: ConstantData.INTERNAL_ERROR_CODE,
                                isFinish = false,
                                action = "fetchAveraging"
                            )
                        }
                    }

                    else -> {

                    }
                }
            }.launchIn(this)
        }
    }
    //endregion
}