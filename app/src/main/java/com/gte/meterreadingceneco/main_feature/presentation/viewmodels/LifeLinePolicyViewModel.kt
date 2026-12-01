package com.gte.meterreadingceneco.main_feature.presentation.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.domain.repositories.ILifeLinePolicyRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.LifeLineModel
import com.gte.meterreadingceneco.main_feature.presentation.data_model.ResponseState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LifeLinePolicyViewModel @Inject constructor(
    private val repository: ILifeLinePolicyRepository
) : ViewModel() {

    var apiStateProgress = MutableLiveData<ResponseState>()
    var lifeLinePageNoDownloaded:Int = 0
    var lifeLineDownloadComplete:Int = 0
    var assignRoutesSize:Int = 0

    fun clearTable() {
        resetCount()
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteLifeLinePolicy()
            repository.clearKeysLifeLinePolicy()
        }
    }
    private fun resetCount() {
        lifeLinePageNoDownloaded = 0
        lifeLineDownloadComplete = 0
        assignRoutesSize = 0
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

    suspend fun getLifeLinePolicy(classification: String,kwh:Double): LifeLineModel? = repository.getLifeLinePolicy(classification, kwh)

    //region fetch policy
    fun fetchPolicy(
        token: String,
        pageNo: Int,
        accountClassification: String
    ) {
        viewModelScope.launch {
            repository.fetchLifeLinePolicy(
                token = token,
                pageNo = pageNo,
                pageSize = 10,
                accountClassification = accountClassification,
                requestTag = "fetchLifeLinePolicy").map {
                    result ->
                when(result) {
                    is ApiResponse.Success -> {
                        val dataSize = result.data?.dataCount ?: 0
                        lifeLinePageNoDownloaded += dataSize
                        if(dataSize > 0) {
                            apiStateProgress.postValue(
                                ResponseState(
                                    statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                    message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                    statusCode = ConstantData.SUCESS_CODE,
                                    isFinish = false,
                                    action = "fetchLifeLinePolicy"
                                )
                            )
                            fetchPolicy(
                                token = token,
                                pageNo = pageNo + 1,
                                accountClassification = accountClassification
                            )
                        }else{
                            lifeLineDownloadComplete += 1
                            apiStateProgress.postValue(
                                ResponseState(
                                    statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                    message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                    statusCode = ConstantData.SUCESS_CODE,
                                    isFinish = true,
                                    action = "fetchLifeLinePolicy"
                                )
                            )
                        }
                    }

                    is ApiResponse.Error -> {
                        apiStateProgress.postValue(
                            ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.ERROR,
                                message = result.data?.message ?: ConstantData.RESPONSE_ERROR_MESSAGE,
                                statusCode = result.data?.responseCode ?: ConstantData.INTERNAL_ERROR_CODE,
                                isFinish = true,
                                action = "fetchLifeLinePolicy"
                            )
                        )
                    }

                    else -> {

                    }
                }
            }.launchIn(this)
        }
    }
    //endregion

}