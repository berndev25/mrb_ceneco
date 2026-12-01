package com.gte.meterreadingceneco.main_feature.presentation.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.domain.repositories.IArrearsRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.ResponseState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ArrearsViewModel @Inject constructor(
    private val repository: IArrearsRepository
) : ViewModel() {

    var apiStateProgress = MutableLiveData<ResponseState>()
    var pageSizeArrears: Int = 0
    var arrearsPerAccountDownloaded: Int = 0

    fun clearTable() {
        resetCount()
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteAllArrears()
            repository.clearKeysArrears()
        }
    }

    private fun resetCount() {
        pageSizeArrears = 0
        arrearsPerAccountDownloaded = 0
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

    //region fetch arrears
    fun fetchArrears(token: String, accountId: String, pageNo: Int) {
        viewModelScope.launch {
            repository.fetchArrears(
                token = token,
                accountId = accountId,
                pageNo = pageNo,
                txnStatus = "UNPAID",
                pageSize = 10,
                requestTag = "fetchArrears"
            ).map { results ->
                when (results) {
                    is ApiResponse.Success -> {
                        pageSizeArrears += results.data?.dataCount ?: 0
                        arrearsPerAccountDownloaded += 1
                        viewModelScope.launch(Dispatchers.Main) {
                            apiStateProgress.value = ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                message = results.data?.message ?: "Success",
                                statusCode = results.data?.responseCode ?: ConstantData.SUCESS_CODE,
                                isFinish = true,
                                action = "fetchArrears"
                            )
                        }
                    }
                    is ApiResponse.Error -> {
                        viewModelScope.launch(Dispatchers.Main) {
                            apiStateProgress.value = ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.ERROR,
                                message = ConstantData.RESPONSE_ERROR_MESSAGE,
                                statusCode = results.data?.responseCode
                                    ?: ConstantData.INTERNAL_ERROR_CODE,
                                isFinish = false,
                                action = "fetchArrears"
                            )
                        }
                    }
                    else -> {}
                }
            }.launchIn(this)
        }
    }
    //endregion
}