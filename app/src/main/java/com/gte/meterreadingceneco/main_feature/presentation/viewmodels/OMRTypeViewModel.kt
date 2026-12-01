package com.gte.meterreadingceneco.main_feature.presentation.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.domain.repositories.IOMRTypeRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.OmrTypeModel
import com.gte.meterreadingceneco.main_feature.presentation.data_model.ResponseState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OMRTypeViewModel @Inject constructor(
    private val repository: IOMRTypeRepository
): ViewModel(){

    var apiStateProgress = MutableLiveData<ResponseState>()
    var omrTypePagesCompleted:Int = 0
    var omrTypeDownloadObserver = MutableLiveData<Boolean>()
    var omrRequestType:List<OmrTypeModel> = emptyList()

    //region fetch omr type
    fun fetchOMRType(token:String){
        viewModelScope.launch {
            repository.fetchOMRType(
                token = token,
                "fetchOMRType").map {
                    result ->
                when(result) {
                    is ApiResponse.Success -> {
                        val dataSize = result.data?.dataCount ?: 0
                        omrTypePagesCompleted += dataSize
                        apiStateProgress.postValue(
                            ResponseState(
                                statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                statusCode = ConstantData.SUCESS_CODE,
                                isFinish = true,
                                action = "fetchOMRType"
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
                                action = "fetchOMRType"
                            )
                        )
                    }

                    else -> {

                    }
                }
            }.launchIn(this)
//                object : APICallback {
//                    override fun onApiResponse(
//                        data: String,
//                        responseCode: String,
//                        responseMessage: String,
//                        isFinish: Boolean,
//                        downloadCount: Int
//                    )  {
//
//                        if (responseCode == ConstantData.API_SUCCESS_CODE.toString()) {
//                            val baseResponse = Gson().fromJson(data, BasicResponseModel::class.java)
//                            if(baseResponse.result_code ==  ConstantData.API_SUCCESS_CODE) {
//                                val json = JSONObject(data)
//                                val jsonArr = json.getJSONArray("records")
//                                val itemType = object : TypeToken<ArrayList<OmrRequestTypeEntity>>() {}.type
//                                val dataList = Gson().fromJson<ArrayList<OmrRequestTypeEntity>>(
//                                    jsonArr.toString(), itemType
//                                )
//
//                                for(omr in dataList) {
//                                    viewModelScope.launch(Dispatchers.IO) {
//                                        repository.insertOMRRequestType(omr)
//                                        omrTypePagesCompleted+=1
//                                    }
//                                }
//                                android.os.Handler(Looper.getMainLooper()).postDelayed({
//                                    apiStateProgress.postValue(
//                                        ResponseState(
//                                            statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
//                                            message = baseResponse.result_msg,
//                                            statusCode = responseCode,
//                                            isFinish = true,
//                                            action = "fetchOMRType"
//                                        )
//                                    )
//                                },1000)
//                            }else{
//                                apiStateProgress.postValue(
//                                    ResponseState(
//                                        statusState = EnumClass.RESPONSE_STATUS.ERROR,
//                                        message = baseResponse.result_msg,
//                                        statusCode = responseCode,
//                                        isFinish = true,
//                                        action = "fetchOMRType"
//                                    )
//                                )
//                            }
//                        }else{
//                            apiStateProgress.postValue(
//                                ResponseState(
//                                    statusState = EnumClass.RESPONSE_STATUS.ERROR,
//                                    message = ConstantData.RESPONSE_ERROR_MESSAGE,
//                                    statusCode = responseCode,
//                                    isFinish = true,
//                                    action = "fetchOMRType"
//                                )
//                            )
//                        }
//                    }
//                }
//            )
        }
    }
    //endregion

    fun getOmrType():List<OmrTypeModel> {
        return repository.getOMRRequestType()
    }

    fun clearTable() {
        resetCount()
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteOMRType()
            repository.clearKeysOMRType()
        }
    }

    private fun resetCount() {
        omrTypePagesCompleted = 0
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

}