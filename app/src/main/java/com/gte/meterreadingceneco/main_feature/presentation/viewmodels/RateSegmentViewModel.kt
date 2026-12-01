package com.gte.meterreadingceneco.main_feature.presentation.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.domain.repositories.IRateSegmentRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.RateSegmentModel
import com.gte.meterreadingceneco.main_feature.presentation.data_model.ResponseState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RateSegmentViewModel @Inject constructor(
    private val repository: IRateSegmentRepository
): ViewModel() {

    var apiStateProgress = MutableLiveData<ResponseState>()

    var rateSegment :List<RateSegmentModel> = emptyList()


    fun clearTable() {

        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSegment()
            repository.clearKeysSegment()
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

    suspend fun getSegment():List<RateSegmentModel> = repository.getSegment()

    //region fetchRateSegment
    fun fetchRateSegment(token:String){
        viewModelScope.launch {
            repository.fetchRateSegment(
                token = token,
                requestTag = "fetchRateSegment").map {
                    result ->
                when(result) {
                    is ApiResponse.Success -> {
                        apiStateProgress.postValue(
                            ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                statusCode = ConstantData.SUCESS_CODE,
                                isFinish = true,
                                action = "fetchRateSegment"
                            )
                        )
                    }

                    is ApiResponse.Error -> {
                        apiStateProgress.postValue(
                            ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.ERROR,
                                message = result.data?.message ?: ConstantData.RESPONSE_ERROR_MESSAGE,
                                statusCode = result.data?.responseCode ?: ConstantData.INTERNAL_ERROR_CODE,
                                isFinish = true,
                                action = "fetchRateSegment"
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