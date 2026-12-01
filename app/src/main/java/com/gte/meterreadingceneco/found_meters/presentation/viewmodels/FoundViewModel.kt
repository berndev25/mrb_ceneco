package com.gte.meterreadingceneco.found_meters.presentation.viewmodels

import androidx.lifecycle.*
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.main_feature.data.local.entity.FoundMetersEntity
import com.gte.meterreadingceneco.main_feature.data.remote.data_model.UploadFoundModel
import com.gte.meterreadingceneco.main_feature.domain.repositories.IFoundRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.FoundMeter
import com.gte.meterreadingceneco.main_feature.presentation.data_model.ResponseState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FoundViewModel @Inject constructor(
    private val repository: IFoundRepository
    ) : ViewModel() {

    //UPLOAD OBSERVER
    var uploadCount:Int = 0
    var foundMeters:List<FoundMeter> = emptyList()
    var apiStateProgress = MutableLiveData<ResponseState>()


    suspend fun insertReading(reading: FoundMetersEntity) = repository.insertReading(reading)
    fun getReading(): LiveData<List<FoundMetersEntity>> = repository.getFoundMeters()
    suspend fun getFoundMetersCount(): Int = repository.getFoundMetersCount()
    fun deleteFoundMeter() = viewModelScope.launch(Dispatchers.IO) { repository.deleteFoundMeter() }
    fun clearKeys() = viewModelScope.launch(Dispatchers.IO) { repository.clearKeys() }


    fun uploadFoundMeters(
        foundMeter: UploadFoundModel,
        token:String
    ) {
        viewModelScope.launch{
            repository.uploadFoundMeters(
                data = foundMeter,
                token = token
            ).map { result ->
                when(result) {
                    is ApiResponse.Success -> {
                        uploadCount = result.data?.dataCount ?: 1
                        viewModelScope.launch(Dispatchers.Main) {
                            apiStateProgress.value = ResponseState(
                                statusCode = result.data?.responseCode ?: ConstantData.SUCESS_CODE,
                                message = result.data?.message ?: ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                isFinish = true,
                                action = "uploadFoundMeters",
                                statusState = EnumClass.RESPONSE_STATUS.SUCCESS
                            )
                        }
                    }
                    is ApiResponse.Error -> {
                        uploadCount = result.data?.dataCount ?: 0
                        viewModelScope.launch(Dispatchers.Main) {
                            apiStateProgress.value = ResponseState(
                                statusCode = result.data?.responseCode ?: ConstantData.INTERNAL_ERROR_CODE,
                                message = result.data?.message ?: ConstantData.RESPONSE_ERROR_MESSAGE,
                                isFinish = true,
                                action = "uploadFoundMeters",
                                statusState = EnumClass.RESPONSE_STATUS.ERROR
                            )
                        }
                    }
                    else -> {

                    }
                }
            }.launchIn(this)
        }
    }
}
