package com.gte.meterreadingceneco.main_feature.presentation.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.domain.repositories.ISeniorPolicyRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.ResponseState
import com.gte.meterreadingceneco.main_feature.presentation.data_model.SeniorPolicy
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SeniorPolicyViewModel @Inject constructor(
    private var repository: ISeniorPolicyRepository
) : ViewModel() {
    var apiStateProgress = MutableLiveData<ResponseState>()

    var policyDownloadComplete: Int = 0
    var policyPageNoDownloaded: Int = 0

    var assignRoutesSize: Int = 0
    var listSeniorPolicy: List<SeniorPolicy> = emptyList()

    fun clearTable() {
        resetCount()
        viewModelScope.launch(Dispatchers.IO) {
            repository.deletePolicy()
            repository.clearKeysPolicy()
        }
    }

    suspend fun getSeniorPolicy(subClassification:String):List<SeniorPolicy> = repository.getSeniorPolicy(subClassification)
    private fun resetCount() {
        policyPageNoDownloaded = 0
        policyDownloadComplete = 0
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

    fun fetchSeniorPolicy(token: String, pageNo: Int, accClassification: String) {
        viewModelScope.launch {
            repository.fetchSeniorPolicy(
                token = token,
                pageNo = pageNo,
                pageSize = 10,
                accClassification = accClassification,
                requestTag = "fetchSeniorPolicy"
            ).map { result ->
                when (result) {
                    is ApiResponse.Success -> {
                        val dataSize = result.data?.dataCount ?: 0
                        policyPageNoDownloaded += dataSize
                        if (dataSize > 0) {

                            apiStateProgress.postValue(
                                ResponseState(
                                    statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                    message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                    statusCode = ConstantData.SUCESS_CODE,
                                    isFinish = false,
                                    action = "fetchSeniorPolicy"
                                )
                            )

                            fetchSeniorPolicy(
                                token, pageNo + 1, accClassification
                            )
                        } else {
                            policyDownloadComplete += 1
                            apiStateProgress.postValue(
                                ResponseState(
                                    statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                    message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                    statusCode = ConstantData.SUCESS_CODE,
                                    isFinish = true,
                                    action = "fetchSeniorPolicy"
                                )
                            )
                        }
                    }

                    is ApiResponse.Error -> {
                        apiStateProgress.postValue(
                            ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.ERROR,
                                message = result.data?.message
                                    ?: ConstantData.RESPONSE_ERROR_MESSAGE,
                                statusCode = result.data?.responseCode
                                    ?: ConstantData.INTERNAL_ERROR_CODE,
                                isFinish = true,
                                action = "fetchSeniorPolicy"
                            )
                        )
                    }

                    else -> {

                    }
                }
            }.launchIn(this)
        }
    }

}