package com.gte.meterreadingceneco.main_feature.presentation.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.ConstantData
import com.gte.meterreadingceneco.core.util.EnumClass
import com.gte.meterreadingceneco.main_feature.domain.repositories.ITownRepository
import com.gte.meterreadingceneco.main_feature.presentation.data_model.ResponseState
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Town
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TownsViewModel @Inject constructor(
    private val repository: ITownRepository
): ViewModel() {

    var apiStateProgress = MutableLiveData<ResponseState>()

    var townCountCompleted:Int = 0
    var pageCounter:Int = 0
    var routesByTownCodeSize: Int = 0
    var towns:List<Town> = emptyList()
    fun clearTable() {
       resetCount()
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTowns()
            repository.clearKeysTowns()
        }
    }

    suspend fun getTowns(townCode:String):List<Town> = repository.getTowns(townCode)

    private fun resetCount() {
        townCountCompleted = 0
        pageCounter = 0
        routesByTownCodeSize = 0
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

    //region fetch town
    fun fetchTown(token:String,pageNo:Int,townCode:String){
        viewModelScope.launch {
            repository.fetchTown(
                token = token,
                pageNo = pageNo,
                pageSize = 10,
                townCode = townCode,
                "fetchTown").map {
                    result ->
                when(result) {
                    is ApiResponse.Success -> {
                        val dataSize = result.data?.dataCount ?: 0
                        pageCounter += dataSize
                        if(dataSize > 0) {
                            apiStateProgress.postValue(
                                ResponseState(
                                    statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                    message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                    statusCode = ConstantData.SUCESS_CODE,
                                    isFinish = false,
                                    action = "fetchTown"
                                )
                            )
                            fetchTown(token, pageNo+1, townCode)
                        }else{
                            townCountCompleted += 1
                            apiStateProgress.postValue(
                                ResponseState(
                                    statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
                                    message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
                                    statusCode = ConstantData.SUCESS_CODE,
                                    isFinish = true,
                                    action = "fetchTown"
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
                                action = "fetchTown"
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
//                    ){
//
//                        if (responseCode == ConstantData.API_SUCCESS_CODE.toString()) {
//                            val baseResponse = Gson().fromJson(data, BasicResponseModel::class.java)
//                            if(baseResponse.result_code ==  ConstantData.API_SUCCESS_CODE) {
//                                val json = JSONObject(data)
//                                val jsonArr = json.getJSONArray("records")
//                                val itemType = object : TypeToken<ArrayList<TownEntity>>() {}.type
//                                val dataList = Gson().fromJson<ArrayList<TownEntity>>(
//                                    jsonArr.toString(), itemType
//                                )
//
//                                for(town in dataList) {
//                                    viewModelScope.launch(Dispatchers.IO){
//                                        repository.insertTown(town)
//                                        pageCounter += 1
//                                    }
//
//                                    apiStateProgress.postValue(
//                                        ResponseState(
//                                            statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
//                                            message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
//                                            statusCode = responseCode,
//                                            isFinish = false,
//                                            action = "fetchTown"
//                                        )
//                                    )
//                                }
//
//                                if(dataList.isEmpty()) {
//                                    townCountCompleted += 1
//                                    apiStateProgress.postValue(
//                                        ResponseState(
//                                            statusState = EnumClass.RESPONSE_STATUS.SUCCESS,
//                                            message = ConstantData.RESPONSE_SUCCESS_MESSAGE,
//                                            statusCode = responseCode,
//                                            isFinish = true,
//                                            action = "fetchTown"
//                                        )
//                                    )
//                                }else{
//                                    fetchTown(token, pageNo+1, townCode)
//                                }
//                            }else{
//                                apiStateProgress.postValue(
//                                    ResponseState(
//                                        statusState = EnumClass.RESPONSE_STATUS.ERROR,
//                                        message = baseResponse.result_msg,
//                                        statusCode = responseCode,
//                                        isFinish = true,
//                                        action = "fetchTown"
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
//                                    action = "fetchTown"
//                                )
//                            )
//                        }
//                    }
//                }
//            )
        }
    }
    //endregion

}