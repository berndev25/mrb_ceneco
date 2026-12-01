package com.gte.meterreadingceneco.main_feature.presentation.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.data.local.entity.RemarksEntity
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRemarksRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.FieldRemarks
import com.gte.meterreadingceneco.main_feature.presentation.data_model.ResponseState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FieldRemarksViewModel @Inject constructor(
    private val repository: IRemarksRepository
) : ViewModel() {

    var apiStateProgress = MutableLiveData<ResponseState>()

    fun clearTable() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteRemarks()
            repository.clearKeysRemarks()
        }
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

    fun remarksListLive(): LiveData<List<RemarksEntity>> = repository.remarksListLive()
    fun fieldRemarks(list:  List<FieldRemarks>) : ArrayList<String> = repository.remarks(list)

    //region fetchRemarks
    fun fetchRemarks(token: String) {
        viewModelScope.launch {
            repository.fetchRemarks(
                token,
                1,
                200,
                "fetchRemarks"
            ).map { result ->
                when (result) {
                    is ApiResponse.Success -> {
                        apiStateProgress.postValue(
                            ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                statusCode = ConstantData.SUCESS_CODE,
                                isFinish = true,
                                action = "fetchRemarks"
                            )
                        )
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
                                action = "fetchRemarks"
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